-- 创建品牌表并更新产品表
-- 执行日期: 2025-11-19

-- 1. 创建品牌表
CREATE TABLE IF NOT EXISTS `brand` (
  `brand_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '品牌ID',
  `name` varchar(100) NOT NULL COMMENT '品牌名称',
  `description` varchar(255) DEFAULT NULL COMMENT '品牌描述',
  `logo` varchar(255) DEFAULT NULL COMMENT '品牌logo',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '品牌状态：0-禁用，1-启用',
  `sort` int(11) NOT NULL DEFAULT '0' COMMENT '排序',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`brand_id`),
  UNIQUE KEY `uk_brand_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌表';

-- 2. 为产品表添加品牌字段
ALTER TABLE `product` ADD COLUMN `brand_id` bigint(20) DEFAULT NULL COMMENT '品牌ID' AFTER `category_id`;

-- 3. 插入一些默认品牌数据
INSERT INTO `brand` (`name`, `description`, `status`, `sort`) VALUES
('欧莱雅', '欧莱雅集团是全球知名的化妆品公司', 1, 1),
('施华蔻', '施华蔻是德国专业美发品牌', 1, 2),
('沙宣', '沙宣是宝洁公司旗下的专业美发品牌', 1, 3),
('潘婷', '潘婷是宝洁公司旗下的护发品牌', 1, 4),
('海飞丝', '海飞丝是宝洁公司旗下的去屑洗发品牌', 1, 5),
('资生堂', '资生堂是日本知名的化妆品公司', 1, 6);