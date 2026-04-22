-- 修复服务项目表结构
-- 添加缺失的字段

-- 1. 添加主键ID（如果不存在）
ALTER TABLE service_item ADD COLUMN IF NOT EXISTS service_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '服务ID' FIRST;

-- 2. 添加分类ID字段
ALTER TABLE service_item ADD COLUMN IF NOT EXISTS category_id BIGINT COMMENT '服务分类ID' AFTER service_name;

-- 3. 添加排序字段
ALTER TABLE service_item ADD COLUMN IF NOT EXISTS sort INT DEFAULT 0 COMMENT '排序' AFTER duration;

-- 4. 添加图片URL字段
ALTER TABLE service_item ADD COLUMN IF NOT EXISTS image_url VARCHAR(255) COMMENT '服务图片URL' AFTER description;

-- 5. 添加评分字段
ALTER TABLE service_item ADD COLUMN IF NOT EXISTS rating DECIMAL(2,1) DEFAULT 5.0 COMMENT '服务评分(0-5)' AFTER status;

-- 6. 添加预约量字段
ALTER TABLE service_item ADD COLUMN IF NOT EXISTS bookings INT DEFAULT 0 COMMENT '预约量' AFTER rating;

-- 7. 添加适用性别字段
ALTER TABLE service_item ADD COLUMN IF NOT EXISTS apply_gender TINYINT DEFAULT 0 COMMENT '适用性别：0-通用，1-男，2-女' AFTER bookings;

-- 10. 添加时间字段（如果不存在）
ALTER TABLE service_item ADD COLUMN IF NOT EXISTS create_time DATETIME COMMENT '创建时间' AFTER apply_gender;
ALTER TABLE service_item ADD COLUMN IF NOT EXISTS update_time DATETIME COMMENT '更新时间' AFTER create_time;

-- 8. 添加外键约束
ALTER TABLE service_item ADD CONSTRAINT fk_service_category FOREIGN KEY (category_id) REFERENCES service_category(id);

-- 9. 添加索引
CREATE INDEX idx_service_category ON service_item(category_id);
CREATE INDEX idx_service_status ON service_item(status);
CREATE INDEX idx_service_sort ON service_item(sort);

-- 插入示例服务数据
INSERT INTO service_item (service_name, category_id, price, duration, description, image_url, sort, status, rating, bookings, apply_gender) VALUES
('精剪造型', 1, 88.00, 60, '专业发型师精心设计，打造适合您的发型', 'https://picsum.photos/seed/service1/400/300.jpg', 1, 1, 4.8, 256, 0),
('染发护理', 2, 188.00, 120, '进口染发剂，护发配方，色彩持久亮丽', 'https://picsum.photos/seed/service2/400/300.jpg', 2, 1, 4.9, 189, 0),
('头皮护理', 3, 128.00, 90, '深层清洁头皮，改善头皮环境，促进头发生长', 'https://picsum.photos/seed/service3/400/300.jpg', 3, 1, 4.7, 145, 0),
('烫发造型', 2, 268.00, 150, '专业烫发技术，打造时尚卷发造型', 'https://picsum.photos/seed/service4/400/300.jpg', 4, 1, 4.8, 167, 0),
('男士精剪', 4, 68.00, 45, '专业男士发型设计，修剪精致', 'https://picsum.photos/seed/service5/400/300.jpg', 5, 1, 4.6, 312, 1),
('女士剪发', 5, 98.00, 60, '时尚女士发型设计，打造个性造型', 'https://picsum.photos/seed/service6/400/300.jpg', 6, 1, 4.7, 278, 2),
('儿童剪发', 6, 58.00, 40, '专业儿童理发，耐心细致', 'https://picsum.photos/seed/service7/400/300.jpg', 7, 1, 4.8, 189, 0),
('洗吹造型', 1, 38.00, 30, '洗发吹风，简单造型', 'https://picsum.photos/seed/service8/400/300.jpg', 8, 1, 4.5, 423, 0),
('营养护理', 3, 158.00, 80, '头发营养补充，修复受损发质', 'https://picsum.photos/seed/service9/400/300.jpg', 9, 1, 4.9, 134, 0),
('局部染发', 2, 138.00, 100, '局部挑染，增添个性色彩', 'https://picsum.photos/seed/service10/400/300.jpg', 10, 1, 4.7, 98, 0);