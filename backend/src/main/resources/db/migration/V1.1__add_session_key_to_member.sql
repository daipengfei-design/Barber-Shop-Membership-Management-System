-- 添加微信session_key字段到member表
ALTER TABLE member ADD COLUMN session_key VARCHAR(255) COMMENT '微信SessionKey';