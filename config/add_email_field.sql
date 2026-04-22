-- 为会员表添加email字段
USE barbershop_system;

ALTER TABLE `member` ADD COLUMN `email` VARCHAR(100) COMMENT '邮箱' AFTER `address`;