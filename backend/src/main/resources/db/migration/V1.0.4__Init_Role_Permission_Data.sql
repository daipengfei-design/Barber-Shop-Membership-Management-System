USE barbershop_system;

-- 初始化角色权限关联数据
-- 分配管理员角色权限（管理员拥有所有权限）
INSERT INTO sys_role_permission (role_id, permission_id) VALUES 
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19), (1, 20),
(1, 21), (1, 22), (1, 23), (1, 24), (1, 25), (1, 26), (1, 27), (1, 28);

-- 分配发型师角色权限（基础业务权限）
INSERT INTO sys_role_permission (role_id, permission_id) VALUES 
(2, 5), (2, 6), (2, 7), (2, 8);

-- 分配前台角色权限（接待相关权限）
INSERT INTO sys_role_permission (role_id, permission_id) VALUES 
(3, 5), (3, 7), (3, 8);

-- 显示插入结果
SELECT '角色权限关联数据初始化完成！' as message;
SELECT COUNT(*) as total_role_permissions FROM sys_role_permission;