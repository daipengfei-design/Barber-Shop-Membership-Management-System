-- 理发店会员管理系统测试数据
USE barbershop_system;

-- 插入服务项目测试数据
INSERT INTO `service_item` (`service_name`, `price`, `duration`, `description`, `status`) VALUES
('精剪', 58.00, 30, '专业发型师精剪', 1),
('烫发', 188.00, 120, '时尚烫发造型', 1),
('染发', 168.00, 100, '植物染发护理', 1),
('护理', 88.00, 45, '头发深层护理', 1),
('儿童剪发', 38.00, 20, '专业儿童发型设计', 1);

-- 插入产品分类测试数据
INSERT INTO `product_category` (`category_name`, `parent_id`, `sort_order`) VALUES
('洗发水', 0, 1),
('护发素', 0, 2),
('发蜡', 0, 3),
('定型喷雾', 0, 4);

-- 插入产品测试数据
INSERT INTO `product` (`product_name`, `category_id`, `cost_price`, `sell_price`, `description`, `status`) VALUES
('控油洗发水', 1, 25.00, 58.00, '深层清洁，持久控油', 1),
('滋养洗发水', 1, 28.00, 68.00, '滋养修护，改善毛躁', 1),
('顺滑护发素', 2, 22.00, 48.00, '深层滋养，柔顺亮泽', 1),
('造型发蜡', 3, 18.00, 38.00, '强力定型，自然蓬松', 1);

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
('ORD20230003', 3, 1, 256.00, 230.00, 26.00, 2, 3),
('ORD20230004', 4, 1, 38.00, 38.00, 0.00, 4, 3),
('ORD20230005', 5, 1, 126.00, 115.00, 11.00, 2, 3);

-- 插入订单明细测试数据
INSERT INTO `order_detail` (`order_id`, `item_type`, `item_id`, `item_name`, `quantity`, `price`, `subtotal`) VALUES
(1, 1, 1, '精剪', 1, 58.00, 58.00),
(2, 1, 2, '烫发', 1, 188.00, 188.00),
(3, 1, 1, '精剪', 1, 58.00, 58.00),
(3, 1, 4, '护理', 1, 88.00, 88.00),
(3, 2, 1, '控油洗发水', 1, 58.00, 58.00),
(3, 2, 3, '顺滑护发素', 1, 48.00, 48.00),
(4, 1, 5, '儿童剪发', 1, 38.00, 38.00),
(5, 1, 3, '染发', 1, 168.00, 168.00),
(5, 2, 4, '造型发蜡', 1, 38.00, 38.00);

-- 插入预约测试数据
INSERT INTO `appointment` (`member_id`, `employee_id`, `service_id`, `appointment_time`, `status`, `remark`) VALUES
(1, 1, 1, '2023-12-01 10:00:00', 2, '预约精剪'),
(2, 1, 2, '2023-12-01 14:00:00', 2, '预约烫发'),
(3, 1, 3, '2023-12-02 09:30:00', 1, '预约染发'),
(4, 1, 5, '2023-12-02 11:00:00', 1, '儿童剪发预约'),
(5, 1, 4, '2023-12-02 15:30:00', 0, '护理预约');

-- 插入库存测试数据
INSERT INTO `inventory` (`product_id`, `quantity`, `alert_threshold`) VALUES
(1, 50, 10),
(2, 30, 10),
(3, 40, 10),
(4, 60, 10);

-- 插入服务类别测试数据
INSERT INTO `service_category` (`name`, `parent_id`, `icon`, `sort`, `status`) VALUES
('剪发服务', 0, 'el-icon-scissors', 1, 1),
('烫发服务', 0, 'el-icon-hot-water', 2, 1),
('染发服务', 0, 'el-icon-color', 3, 1),
('护理服务', 0, 'el-icon-brush', 4, 1),
('儿童服务', 0, 'el-icon-user', 5, 1);

-- 插入员工测试数据
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `email`, `status`) VALUES
('stylist1', '123456', '王发型师', '13900139001', 'stylist1@barbershop.com', 1),
('receptionist1', '123456', '李前台', '13900139002', 'receptionist1@barbershop.com', 1);

-- 分配角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES 
(2, 2),
(3, 3);

-- 插入标签测试数据
INSERT INTO `member_tag` (`tag_name`, `description`) VALUES
('VIP会员', '重要客户'),
('新会员', '新注册会员'),
('高消费', '消费金额较高'),
('常客', '经常光顾');

-- 插入会员标签关联
INSERT INTO `member_tag_relation` (`member_id`, `tag_id`) VALUES
(1, 3),
(1, 4),
(2, 1),
(2, 3),
(3, 1),
(3, 3),
(3, 4),
(4, 2),
(5, 2),
(5, 4);