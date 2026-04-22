-- 创建服务类别表
CREATE TABLE IF NOT EXISTS `service_category` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '类别ID',
  `name` VARCHAR(50) NOT NULL COMMENT '类别名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父类别ID',
  `icon` VARCHAR(255) COMMENT '图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='服务类别表';

-- 插入一些示例数据
INSERT INTO `service_category` (`name`, `parent_id`, `sort`) VALUES 
('剪发服务', 0, 1),
('烫发服务', 0, 2),
('染发服务', 0, 3),
('男士剪发', 1, 1),
('女士剪发', 1, 2),
('儿童剪发', 1, 3);