-- 检查角色ID 5的权限分配情况
USE barbershop_system;

-- 首先检查角色信息
SELECT role_id, role_name, role_code FROM sys_role WHERE role_id = 5;

-- 检查角色权限关联表中是否有记录
SELECT role_id, permission_id FROM sys_role_permission WHERE role_id = 5;

-- 查看sys_permission表的实际结构
DESCRIBE sys_permission;

-- 使用正确的列名查看权限信息
SELECT * FROM sys_permission LIMIT 5;
