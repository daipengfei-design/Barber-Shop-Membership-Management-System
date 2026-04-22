USE barbershop_system;

-- 1. 添加id字段
ALTER TABLE sys_permission ADD COLUMN id BIGINT AUTO_INCREMENT PRIMARY KEY FIRST;

-- 2. 如果需要，可以保留原有的permission_id字段，或者删除它
-- 这里我们保留它，以防有其他地方依赖
ALTER TABLE sys_permission CHANGE permission_id permission_id_old BIGINT;

-- 3. 更新角色权限关联表
ALTER TABLE sys_role_permission DROP FOREIGN KEY sys_role_permission_ibfk_2;
ALTER TABLE sys_role_permission ADD CONSTRAINT fk_role_permission_permission_id FOREIGN KEY (permission_id) REFERENCES sys_permission(id) ON DELETE CASCADE;