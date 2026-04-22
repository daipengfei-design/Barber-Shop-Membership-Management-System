-- 理发店会员管理系统简单测试数据
USE barbershop_system;

-- 插入服务项目测试数据
INSERT INTO `service_item` (`service_name`, `price`, `duration`, `description`, `status`) VALUES
('精剪', 58.00, 30, '专业精剪', 1),
('烫发', 188.00, 120, '时尚烫发', 1),
('染发', 168.00, 100, '植物染发', 1),
('护理', 88.00, 45, '深层护理', 1),
('儿童剪发', 38.00, 20, '儿童发型', 1);

-- 插入产品测试数据
INSERT INTO `product` (`product_name`, `category_id`, `cost_price`, `sell_price`, `description`, `status`) VALUES
('控油洗发水', 1, 25.00, 58.00, '控油', 1),
('滋养洗发水', 1, 28.00, 68.00, '滋养', 1),
('顺滑护发素', 2, 22.00, 48.00, '顺滑', 1),
('造型发蜡', 3, 18.00, 38.00, '定型', 1);

-- 插入会员测试数据
INSERT INTO `member` (`member_no`, `phone`, `password`, `nickname`, `real_name`, `gender`, `member_level`, `balance`, `points`, `status`) VALUES
('M20230001', '13800138001', '123456', '张先生', '张三', 1, 1, 100.00, 500, 1),
('M20230002', '13800138002', '123456', '李女士', '李四', 2, 2, 200.00, 1200, 1),
('M20230003', '13800138003', '123456', '王先生', '王五', 1, 3, 500.00, 2500, 1),
('M20230004', '13800138004', '123456', '赵女士', '赵六', 2, 1, 50.00, 200, 1),
('M20230005', '13800138005', '123456', '钱先生', '钱七', 1, 2, 150.00, 800, 1);

-- 插入订单测试数据
INSERT INTO `order_main` (`order_no`, `member_id`, `employee_id`, `total_amount`, `actual_amount`, `discount_amount`, `payment_method`, `status`) VALUES
('ORD20230001', 1, 1, 58.00, 58.00, 0.00, 2, 3),
('ORD20230002', 2, 1, 188.00, 170.00, 18.00, 3, 3),
('ORD20230003', 3, 1, 256.00, 230.00, 26.00, 2, 3);