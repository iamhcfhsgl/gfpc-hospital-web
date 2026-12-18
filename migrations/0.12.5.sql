-- 0.12.5：去掉内置的 user(STAFF) 角色，账号全部归到具体角色
-- 原 user 账号（苏敏）改名为 editor，并挂到「科室维护」角色

UPDATE admin_user
SET username = 'editor',
    role_id = (SELECT id FROM admin_role WHERE role_code = 'DEPT')
WHERE username = 'user';

-- 确认没有账号还挂在 STAFF 上再删除该内置角色
DELETE FROM admin_role
WHERE role_code = 'STAFF'
  AND id NOT IN (SELECT role_id FROM admin_user WHERE role_id IS NOT NULL);
