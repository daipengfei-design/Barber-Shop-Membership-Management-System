USE barbershop_system;

-- 创建临时表保存数据
CREATE TABLE temp_role_permission AS SELECT * FROM sys_role_permission;

-- 删除原表
DROP TABLE sys_role_permission;

-- 重新创建表结构，与实体类匹配
CREATE TABLE sys_role_permission (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_role_id (role_id),
  INDEX idx_permission_id (permission_id)
);

-- 从临时表恢复数据
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT role_id, permission_id FROM temp_role_permission;

-- 添加外键约束
ALTER TABLE sys_role_permission 
ADD CONSTRAINT fk_role_permission_role_id FOREIGN KEY (role_id) REFERENCES sys_role(role_id) ON DELETE CASCADE,
ADD CONSTRAINT fk_role_permission_permission_id FOREIGN KEY (permission_id) REFERENCES sys_permission(permission_id) ON DELETE CASCADE;

-- 删除临时表
DROP TABLE temp_role_permission;