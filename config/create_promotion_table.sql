-- 促销活动表
CREATE TABLE `promotion` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) NOT NULL COMMENT '活动名称',
  `type` int NOT NULL COMMENT '活动类型：1-限时折扣，2-满减活动，3-买赠活动，4-会员专享',
  `description` varchar(500) DEFAULT NULL COMMENT '活动描述',
  `discount` decimal(5,2) DEFAULT NULL COMMENT '折扣比例（用于限时折扣）',
  `min_spend` decimal(10,2) DEFAULT NULL COMMENT '满减金额（满X元减Y元）',
  `discount_amount` decimal(10,2) DEFAULT NULL COMMENT '满减优惠金额',
  `apply_scope` int NOT NULL COMMENT '适用范围：1-全场通用，2-指定服务，3-指定产品',
  `start_time` datetime NOT NULL COMMENT '活动开始时间',
  `end_time` datetime NOT NULL COMMENT '活动结束时间',
  `status` int DEFAULT '0' COMMENT '活动状态：0-未开始，1-进行中，2-已结束',
  `image` varchar(255) DEFAULT NULL COMMENT '活动图片URL',
  `tag` varchar(50) DEFAULT NULL COMMENT '活动标签',
  `subtitle` varchar(255) DEFAULT NULL COMMENT '活动副标题',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;