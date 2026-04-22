-- 向管理员用户表添加性别字段
ALTER TABLE `sys_user` 
ADD COLUMN `gender` tinyint(1) DEFAULT NULL COMMENT '性别：0-女，1-男，2-保密' AFTER `email`;