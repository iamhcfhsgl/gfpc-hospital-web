-- 0.12.2：后台账号增加昵称，并给演示账号补上昵称
ALTER TABLE admin_user
  ADD COLUMN nickname VARCHAR(30) DEFAULT NULL COMMENT '昵称（后台显示名，为空时显示登录账号）' AFTER password;

UPDATE admin_user SET nickname = '艾诺希雅' WHERE username = 'root';
UPDATE admin_user SET nickname = '陈志远'   WHERE username = 'admin';
UPDATE admin_user SET nickname = '林晓雯'   WHERE username = 'admin01';
UPDATE admin_user SET nickname = '黄俊豪'   WHERE username = 'admin02';
UPDATE admin_user SET nickname = '苏敏'     WHERE username = 'user';
UPDATE admin_user SET nickname = '郑凯'     WHERE username = 'user01';
UPDATE admin_user SET nickname = '何静怡'   WHERE username = 'user02';
UPDATE admin_user SET nickname = '梁俊'     WHERE username = 'user03';
