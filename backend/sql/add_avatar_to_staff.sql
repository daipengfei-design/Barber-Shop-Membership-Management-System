-- 为staff表添加avatar字段
ALTER TABLE staff ADD COLUMN avatar VARCHAR(255) COMMENT '头像URL' AFTER position;

-- 更新示例数据，添加头像URL
UPDATE staff SET avatar = '/assets/images/staff/staff1.jpg' WHERE employee_id = 'S001';
UPDATE staff SET avatar = '/assets/images/staff/staff2.jpg' WHERE employee_id = 'S002';
UPDATE staff SET avatar = '/assets/images/staff/staff3.jpg' WHERE employee_id = 'S003';
UPDATE staff SET avatar = '/assets/images/staff/staff4.jpg' WHERE employee_id = 'S004';
UPDATE staff SET avatar = '/assets/images/staff/staff5.jpg' WHERE employee_id = 'S005';