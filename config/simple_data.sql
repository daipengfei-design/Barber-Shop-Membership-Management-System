-- 插入服务项目数据
INSERT INTO service_item (service_name, price, duration, description, status, create_time, update_time) VALUES
('精剪', 58.00, 30, '专业发型师精剪', 1, NOW(), NOW()),
('烫发', 188.00, 120, '时尚烫发造型', 1, NOW(), NOW()),
('染发', 168.00, 100, '植物染发护理', 1, NOW(), NOW()),
('护理', 88.00, 45, '头发深层护理', 1, NOW(), NOW()),
('儿童剪发', 38.00, 20, '专业儿童发型设计', 1, NOW(), NOW());

-- 插入会员数据
INSERT INTO member (member_no, phone, password, nickname, real_name, gender, member_level, balance, points, status, create_time, update_time) VALUES
('M20230001', '13800138001', '123456', '张先生', '张三', 1, 1, 100.00, 500, 1, NOW(), NOW()),
('M20230002', '13800138002', '123456', '李女士', '李四', 2, 2, 200.00, 1200, 1, NOW(), NOW()),
('M20230003', '13800138003', '123456', '王先生', '王五', 1, 3, 500.00, 2500, 1, NOW(), NOW());

-- 插入订单数据
INSERT INTO order_main (order_no, member_id, employee_id, total_amount, actual_amount, discount_amount, payment_method, status, create_time, update_time) VALUES
('ORD20230001', 1, 1, 58.00, 58.00, 0.00, 2, 3, NOW(), NOW()),
('ORD20230002', 2, 1, 188.00, 170.00, 18.00, 3, 3, NOW(), NOW());