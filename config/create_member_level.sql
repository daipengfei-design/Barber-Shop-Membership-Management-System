-- 创建会员等级表
CREATE TABLE `member_level` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '等级ID',
  `level_key` VARCHAR(50) NOT NULL UNIQUE COMMENT '等级标识',
  `level_name` VARCHAR(50) NOT NULL COMMENT '等级名称',
  `min_points` INT DEFAULT 0 COMMENT '最低积分',
  `min_consume` DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低消费金额',
  `discount` DECIMAL(3,2) DEFAULT 1.00 COMMENT '折扣率',
  `points_multiple` DECIMAL(3,2) DEFAULT 1.00 COMMENT '积分倍数',
  `description` VARCHAR(255) COMMENT '描述',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='会员等级表';

-- 初始化会员等级数据
INSERT INTO `member_level` (`level_key`, `level_name`, `min_points`, `min_consume`, `discount`, `points_multiple`, `description`, `sort`, `status`) VALUES
('LV1', '普通会员', 0, 0.00, 1.00, 1.00, '注册即可成为普通会员', 1, 1),
('LV2', '银卡会员', 1000, 500.00, 0.95, 1.20, '累计消费500元或1000积分升级', 2, 1),
('LV3', '金卡会员', 5000, 2000.00, 0.90, 1.50, '累计消费2000元或5000积分升级', 3, 1),
('LV4', '钻石会员', 10000, 5000.00, 0.85, 2.00, '累计消费5000元或10000积分升级', 4, 1);