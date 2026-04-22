-- 订单明细表示例数据
-- 插入订单明细数据，使订单详情页面能够显示订单项目

-- 订单1的明细（服务订单）
INSERT INTO order_detail (order_id, item_type, item_id, item_name, quantity, price, subtotal) VALUES
(1, 0, 1, '洗剪吹', 1, 30.00, 30.00),
(1, 0, 2, '染发', 1, 80.00, 80.00);

-- 订单2的明细（服务订单）
INSERT INTO order_detail (order_id, item_type, item_id, item_name, quantity, price, subtotal) VALUES
(2, 0, 3, '烫发', 1, 120.00, 120.00),
(2, 0, 4, '头皮护理', 1, 60.00, 60.00);

-- 订单3的明细（产品订单）
INSERT INTO order_detail (order_id, item_type, item_id, item_name, quantity, price, subtotal) VALUES
(3, 1, 1, '洗发水', 2, 45.00, 90.00),
(3, 1, 2, '护发素', 1, 38.00, 38.00);

-- 订单4的明细（服务+产品混合订单）
INSERT INTO order_detail (order_id, item_type, item_id, item_name, quantity, price, subtotal) VALUES
(4, 0, 1, '洗剪吹', 1, 30.00, 30.00),
(4, 1, 3, '定型喷雾', 1, 25.00, 25.00);

-- 订单5的明细（服务订单）
INSERT INTO order_detail (order_id, item_type, item_id, item_name, quantity, price, subtotal) VALUES
(5, 0, 5, '儿童理发', 1, 25.00, 25.00);

-- 订单6的明细（产品订单）
INSERT INTO order_detail (order_id, item_type, item_id, item_name, quantity, price, subtotal) VALUES
(6, 1, 4, '发膜', 1, 68.00, 68.00),
(6, 1, 5, '梳子', 2, 15.00, 30.00);

-- 订单7的明细（服务订单）
INSERT INTO order_detail (order_id, item_type, item_id, item_name, quantity, price, subtotal) VALUES
(7, 0, 6, '造型设计', 1, 50.00, 50.00),
(7, 0, 7, '美甲', 1, 80.00, 80.00);

-- 订单9的明细（服务订单）
INSERT INTO order_detail (order_id, item_type, item_id, item_name, quantity, price, subtotal) VALUES
(9, 0, 8, '理发', 1, 20.00, 20.00);

-- 订单10的明细（产品订单）
INSERT INTO order_detail (order_id, item_type, item_id, item_name, quantity, price, subtotal) VALUES
(10, 1, 6, '吹风机', 1, 120.00, 120.00),
(10, 1, 7, '剪刀', 1, 150.00, 150.00);