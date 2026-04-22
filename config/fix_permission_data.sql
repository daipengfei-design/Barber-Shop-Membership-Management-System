USE barbershop_system;

-- 删除外键约束
SET @sql = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
    WHERE CONSTRAINT_NAME = 'sys_role_permission_ibfk_2'
    AND TABLE_SCHEMA = 'barbershop_system'
    AND TABLE_NAME = 'sys_role_permission'
  ) > 0,
  'ALTER TABLE sys_role_permission DROP FOREIGN KEY sys_role_permission_ibfk_2',
  'SELECT 1'
));
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 清空权限表
DELETE FROM sys_role_permission;
DELETE FROM sys_permission;

-- 重置自增ID
ALTER TABLE sys_permission AUTO_INCREMENT = 1;

-- 重新插入权限数据（确保使用正确的UTF-8编码）
-- 系统管理权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `permission_type`, `parent_id`, `sort`, `menu_path`, `icon`, `description`) VALUES 
('系统管理', 'system:manage', 1, 0, 1, '/system', 'el-icon-s-tools', '系统管理模块'),
('用户管理', 'user:manage', 1, 1, 1, '/system/user', 'el-icon-user', '用户管理'),
('角色管理', 'role:manage', 1, 1, 2, '/system/role', 'el-icon-s-custom', '角色管理'),
('权限管理', 'permission:manage', 1, 1, 3, '/system/permission', 'el-icon-lock', '权限管理'),
('会员管理', 'member:manage', 1, 0, 2, '/member', 'el-icon-user-solid', '会员管理模块'),
('服务管理', 'service:manage', 1, 0, 3, '/service', 'el-icon-scissors', '服务管理模块'),
('预约管理', 'appointment:manage', 1, 0, 4, '/appointment', 'el-icon-date', '预约管理模块'),
('订单管理', 'order:manage', 1, 0, 5, '/order', 'el-icon-s-order', '订单管理模块'),
('库存管理', 'inventory:manage', 1, 0, 6, '/inventory', 'el-icon-box', '库存管理模块'),
('报表统计', 'report:manage', 1, 0, 7, '/report', 'el-icon-data-analysis', '报表统计模块');

-- 按钮权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `permission_type`, `parent_id`, `sort`, `description`) VALUES 
('用户查询', 'user:query', 2, 2, 1, '查询用户列表'),
('用户新增', 'user:add', 2, 2, 2, '新增用户'),
('用户编辑', 'user:edit', 2, 2, 3, '编辑用户'),
('用户删除', 'user:delete', 2, 2, 4, '删除用户'),
('角色查询', 'role:query', 2, 3, 1, '查询角色列表'),
('角色新增', 'role:add', 2, 3, 2, '新增角色'),
('角色编辑', 'role:edit', 2, 3, 3, '编辑角色'),
('角色删除', 'role:delete', 2, 3, 4, '删除角色'),
('权限查询', 'permission:query', 2, 4, 1, '查询权限列表'),
('权限分配', 'permission:assign', 2, 4, 2, '分配权限');

-- 接口权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `permission_type`, `parent_id`, `sort`, `description`) VALUES 
('用户列表接口', 'api:user:list', 3, 2, 1, '获取用户列表接口'),
('用户新增接口', 'api:user:add', 3, 2, 2, '新增用户接口'),
('用户编辑接口', 'api:user:edit', 3, 2, 3, '编辑用户接口'),
('用户删除接口', 'api:user:delete', 3, 2, 4, '删除用户接口'),
('角色列表接口', 'api:role:list', 3, 3, 1, '获取角色列表接口'),
('角色新增接口', 'api:role:add', 3, 3, 2, '新增角色接口'),
('角色编辑接口', 'api:role:edit', 3, 3, 3, '编辑角色接口'),
('角色删除接口', 'api:role:delete', 3, 3, 4, '删除角色接口');

-- 分配管理员角色权限（管理员拥有所有权限）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19), (1, 20),
(1, 21), (1, 22), (1, 23), (1, 24), (1, 25), (1, 26), (1, 27), (1, 28);

-- 分配发型师角色权限（基础业务权限）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(2, 5), (2, 6), (2, 7), (2, 8);

-- 分配前台角色权限（接待相关权限）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(3, 5), (3, 7), (3, 8);