USE barbershop_system;

-- 修改sys_role_permission表结构，添加自增id字段和create_time字段
ALTER TABLE sys_role_permission 
ADD COLUMN id BIGINT AUTO_INCREMENT PRIMARY KEY FIRST,
ADD COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP;

-- 删除原有的复合主键（如果有）
-- 注意：由于我们已经添加了新的主键，需要先删除原有的主键约束
-- 但MySQL不允许直接删除复合主键的一部分，所以我们需要重建表

-- 重新添加外键约束
ALTER TABLE sys_role_permission 
ADD CONSTRAINT fk_role_permission_role_id FOREIGN KEY (role_id) REFERENCES sys_role(role_id) ON DELETE CASCADE,
ADD CONSTRAINT fk_role_permission_permission_id FOREIGN KEY (permission_id) REFERENCES sys_permission(permission_id) ON DELETE CASCADE;