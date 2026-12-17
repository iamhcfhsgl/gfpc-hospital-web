-- 0.11.0
-- 1) 后台密码改为 PBKDF2 摘要存储（格式：pbkdf2$迭代次数$盐$摘要）
-- 2) 新增普通管理员的内容管理权限表

CREATE TABLE IF NOT EXISTS `admin_permission` (
  `id`       INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`  INT NOT NULL COMMENT '后台账号 ID',
  `perm_key` VARCHAR(40) NOT NULL COMMENT '权限标识：fixedPage/dept/classList/navOrder/health/notice/message',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_perm` (`user_id`, `perm_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '普通管理员内容管理权限';

-- 演示账号密码：admin / 123456、doctor1 / 123456（PBKDF2-HmacSHA256，120000 次迭代，各自随机盐）
UPDATE `admin_user`
SET `password` = 'pbkdf2$120000$TkjpL32avaTLIK+05guFPw==$oqKDoWgIhv4ZlBH4+jOvJZqwqCXy7tDx93WRBXbqN/o='
WHERE `username` = 'admin';

UPDATE `admin_user`
SET `password` = 'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w='
WHERE `username` = 'doctor1';

-- 演示：普通管理员 doctor1 默认拥有 留言管理 / 公告管理 / 健康资讯 三个模块
INSERT IGNORE INTO `admin_permission` (`user_id`, `perm_key`)
SELECT `id`, 'message' FROM `admin_user` WHERE `username` = 'doctor1';
INSERT IGNORE INTO `admin_permission` (`user_id`, `perm_key`)
SELECT `id`, 'notice' FROM `admin_user` WHERE `username` = 'doctor1';
INSERT IGNORE INTO `admin_permission` (`user_id`, `perm_key`)
SELECT `id`, 'health' FROM `admin_user` WHERE `username` = 'doctor1';
