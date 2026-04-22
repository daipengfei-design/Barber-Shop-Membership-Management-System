-- 修复权限表字段名不匹配问题
-- 将数据库中的permission_id字段改为id，以匹配实体类定义

USE barbershop_system;

-- 1. 创建临时表，将permission_id改为id
CREATE TABLE `sys_permission_temp` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '权限ID',
  `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
  `permission_code` VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码',
  `permission_type` TINYINT NOT NULL COMMENT '权限类型 1:菜单权限 2:按钮权限 3:接口权限',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
  `menu_path` VARCHAR(255) COMMENT '菜单路径',
  `api_path` VARCHAR(255) COMMENT '接口路径',
  `icon` VARCHAR(100) COMMENT '图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `sort_order` INT DEFAULT 0 COMMENT '排序（用于兼容）',
  `description` VARCHAR(255) COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='权限表（临时）';

-- 2. 将数据从原表复制到临时表
INSERT INTO `sys_permission_temp` (
  id, permission_name, permission_code, permission_type, parent_id, 
  menu_path, api_path, icon, sort, sort_order, description, status, 
  create_time, update_time
)
SELECT 
  permission_id, permission_name, permission_code, permission_type, parent_id, 
  menu_path, api_path, icon, sort, sort, description, status, 
  create_time, update_time
FROM `sys_permission`;

-- 3. 删除原表
DROP TABLE `sys_permission`;

-- 4. 将临时表重命名为原表名
RENAME TABLE `sys_permission_temp` TO `sys_permission`;

-- 5. 更新角色权限关联表中的外键字段名
ALTER TABLE `sys_role_permission` 
DROP FOREIGN KEY `sys_role_permission_ibfk_2`;

-- 6. 添加新的外键约束
ALTER TABLE `sys_role_permission` 
ADD CONSTRAINT `fk_role_permission_permission_id` 
FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`) ON DELETE CASCADE;