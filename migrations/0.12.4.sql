-- 0.12.4：演示用自定义角色 + 账号管理权限收敛到角色
-- 角色：健康编辑 / 公告发布 / 留言客服 / 科室维护（均不具备账号与角色管理能力）

INSERT INTO admin_role (role_name, role_code, perms, can_manage, builtin, sort_no) VALUES
  ('健康编辑', 'HEALTH', 'health', 0, 0, 4),
  ('公告发布', 'NOTICE', 'notice', 0, 0, 5),
  ('留言客服', 'MESSAGE', 'message', 0, 0, 6),
  ('科室维护', 'DEPT', 'dept,classList', 0, 0, 7)
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name), perms = VALUES(perms),
  can_manage = VALUES(can_manage), sort_no = VALUES(sort_no);

-- 把演示账号分到各自的角色上，账号列表里能看出不同角色
UPDATE admin_user SET role_id = (SELECT id FROM admin_role WHERE role_code = 'HEALTH') WHERE username = 'user01';
UPDATE admin_user SET role_id = (SELECT id FROM admin_role WHERE role_code = 'NOTICE') WHERE username = 'user02';
UPDATE admin_user SET role_id = (SELECT id FROM admin_role WHERE role_code = 'MESSAGE') WHERE username = 'user03';

-- 管理能力不再按账号单独开关，统一由角色决定
UPDATE admin_user SET manage_override = NULL;

-- admin 昵称与超级管理员重名时改回演示用昵称，避免列表里两个「艾诺希雅」
UPDATE admin_user SET nickname = '陈志远' WHERE username = 'admin' AND nickname = '艾诺希雅';
