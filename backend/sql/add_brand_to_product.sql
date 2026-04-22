-- 为产品表添加品牌字段
ALTER TABLE `product` ADD COLUMN `brand_id` bigint(20) DEFAULT NULL COMMENT '品牌ID' AFTER `category_id`;

-- 添加外键约束（可选）
-- ALTER TABLE `product` ADD CONSTRAINT `fk_product_brand` FOREIGN KEY (`brand_id`) REFERENCES `brand` (`brand_id`);