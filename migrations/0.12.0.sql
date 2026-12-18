-- 0.12.0
-- 1) 新增角色表 admin_role（角色名称、代码、内容模块权限、能否管理账号、是否内置）
-- 2) admin_user 增加 role_id，账号改为按角色授权
-- 3) 站点信息与轮播图仍存 site_config，仅新增键，无需改表结构

CREATE TABLE IF NOT EXISTS `admin_role` (
  `id`         INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_name`  VARCHAR(30) NOT NULL COMMENT '角色名称（可自定义）',
  `role_code`  VARCHAR(20) NOT NULL COMMENT '角色代码：ADMIN/EDITOR/STAFF 为内置',
  `perms`      VARCHAR(500) NOT NULL DEFAULT '' COMMENT '内容模块权限，逗号分隔',
  `can_manage` TINYINT NOT NULL DEFAULT 0 COMMENT '是否可管理账号与角色：1 是',
  `builtin`    TINYINT NOT NULL DEFAULT 0 COMMENT '是否内置角色：1 是（不可删除）',
  `sort_no`    INT NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '后台角色与内容权限';

-- 内置三个角色：超级管理员 / 普通管理员 / 其他用户
INSERT IGNORE INTO `admin_role` (`role_name`, `role_code`, `perms`, `can_manage`, `builtin`, `sort_no`) VALUES
('超级管理员', 'ADMIN',  'fixedPage,dept,classList,navOrder,health,notice,message,user,role', 1, 1, 1),
('普通管理员', 'EDITOR', 'fixedPage,dept,classList,navOrder,health,notice,message,user,role', 1, 1, 2),
('其他用户',   'STAFF',  'health,notice,message', 0, 1, 3);

-- admin_user 增加 role_id（MySQL 8 的 ADD COLUMN 不支持 IF NOT EXISTS，这里查一次元数据再决定是否执行）
SET @has_role_id = (SELECT COUNT(*) FROM information_schema.COLUMNS
                    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'admin_user' AND COLUMN_NAME = 'role_id');
SET @ddl = IF(@has_role_id = 0,
              'ALTER TABLE `admin_user` ADD COLUMN `role_id` INT NULL DEFAULT NULL COMMENT ''所属角色'' AFTER `role`',
              'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 历史账号按原 role 字段挂到对应角色上：admin → 超级管理员，其余 → 其他用户
UPDATE `admin_user` SET `role_id` = (SELECT `id` FROM `admin_role` WHERE `role_code` = 'ADMIN' LIMIT 1)
WHERE `role_id` IS NULL AND `role` = 'ADMIN';
UPDATE `admin_user` SET `role_id` = (SELECT `id` FROM `admin_role` WHERE `role_code` = 'STAFF' LIMIT 1)
WHERE `role_id` IS NULL;

-- 演示账号 doctor2 / 123456（普通管理员）：PBKDF2-HmacSHA256，120000 次迭代
INSERT IGNORE INTO `admin_user` (`username`, `password`, `role`, `role_id`)
SELECT 'doctor2',
       'pbkdf2$120000$uJxWH5gZrKR2JR5K1bnxJw==$Wrs/cG6qlzd4bEjjIApDZpU3dlYq2E114dGifyOkmC8=',
       'STAFF',
       (SELECT `id` FROM `admin_role` WHERE `role_code` = 'EDITOR' LIMIT 1);

-- 演示账号 doctor1 调整为「其他用户」角色：仅健康资讯 / 公告 / 留言
UPDATE `admin_user`
SET `role_id` = (SELECT `id` FROM `admin_role` WHERE `role_code` = 'STAFF' LIMIT 1)
WHERE `username` = 'doctor1';
