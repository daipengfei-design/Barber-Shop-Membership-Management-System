-- 添加微信OpenID字段到会员表
USE barbershop_system;

ALTER TABLE `member` ADD COLUMN `open_id` VARCHAR(100) COMMENT '微信OpenID' AFTER `phone`;

-- 为open_id字段添加索引，提高查询性能
CREATE INDEX idx_member_open_id ON `member`(`open_id`);