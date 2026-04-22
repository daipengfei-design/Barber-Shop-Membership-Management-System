-- 更新管理员密码为MD5加密后的123456
UPDATE sys_user SET password = 'e10adc3949ba59abbe56e057f20f883e' WHERE username = 'admin';