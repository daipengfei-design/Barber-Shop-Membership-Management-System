-- 添加订单类型字段到order_main表
ALTER TABLE order_main ADD COLUMN order_type INT DEFAULT 0 COMMENT '订单类型：0-服务订单，1-产品订单，2-充值订单';

-- 更新现有订单的订单类型（根据订单编号前缀判断）
UPDATE order_main SET order_type = 0 WHERE order_no LIKE 'S%'; -- 服务订单
UPDATE order_main SET order_type = 1 WHERE order_no LIKE 'P%'; -- 产品订单
UPDATE order_main SET order_type = 2 WHERE order_no LIKE 'R%'; -- 充值订单