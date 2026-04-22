-- 向促销活动表添加新字段
ALTER TABLE `promotion` 
ADD COLUMN `image` varchar(255) DEFAULT NULL COMMENT '活动图片URL' AFTER `status`,
ADD COLUMN `tag` varchar(50) DEFAULT NULL COMMENT '活动标签' AFTER `image`,
ADD COLUMN `subtitle` varchar(255) DEFAULT NULL COMMENT '活动副标题' AFTER `tag`;