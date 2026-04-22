-- 理发店会员管理系统数据库更新脚本
-- 只包含新增的表结构和初始化数据

USE barbershop_system;

-- 检查并创建权限表（如果不存在）
CREATE TABLE IF NOT EXISTS `sys_permission` (
  `permission_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '权限ID',
  `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
  `permission_code` VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码',
  `permission_type` TINYINT NOT NULL COMMENT '权限类型 1:菜单权限 2:按钮权限 3:接口权限',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
  `menu_path` VARCHAR(255) COMMENT '菜单路径',
  `api_path` VARCHAR(255) COMMENT '接口路径',
  `icon` VARCHAR(100) COMMENT '图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `description` VARCHAR(255) COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='权限表';

-- 检查并创建角色权限关联表（如果不存在）
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`role_id`, `permission_id`),
  FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`),
  FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`permission_id`)
) COMMENT='角色权限关联表';

-- 检查并创建反馈表（如果不存在）
CREATE TABLE IF NOT EXISTS `feedback` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `content` text COMMENT '反馈内容',
  `status` int DEFAULT '0' COMMENT '处理状态：0-未处理，1-已处理',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 检查并创建促销活动表（如果不存在）
CREATE TABLE IF NOT EXISTS `promotion` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) NOT NULL COMMENT '活动名称',
  `type` int NOT NULL COMMENT '活动类型：1-限时折扣，2-满减活动，3-买赠活动，4-会员专享',
  `description` varchar(500) DEFAULT NULL COMMENT '活动描述',
  `discount` decimal(5,2) DEFAULT NULL COMMENT '折扣比例（用于限时折扣）',
  `min_spend` decimal(10,2) DEFAULT NULL COMMENT '满减金额（满X元减Y元）',
  `discount_amount` decimal(10,2) DEFAULT NULL COMMENT '满减优惠金额',
  `apply_scope` int NOT NULL COMMENT '适用范围：1-全场通用，2-指定服务，3-指定产品',
  `start_time` datetime NOT NULL COMMENT '活动开始时间',
  `end_time` datetime NOT NULL COMMENT '活动结束时间',
  `status` int DEFAULT '0' COMMENT '活动状态：0-未开始，1-进行中，2-已结束',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 检查并创建促销活动关联产品表（如果不存在）
CREATE TABLE IF NOT EXISTS `promotion_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `promotion_id` bigint NOT NULL COMMENT '促销活动ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_promotion_product` (`promotion_id`, `product_id`),
  FOREIGN KEY (`promotion_id`) REFERENCES `promotion` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='促销活动关联产品表';

-- 检查并创建促销活动关联服务表（如果不存在）
CREATE TABLE IF NOT EXISTS `promotion_service` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `promotion_id` bigint NOT NULL COMMENT '促销活动ID',
  `service_id` bigint NOT NULL COMMENT '服务ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_promotion_service` (`promotion_id`, `service_id`),
  FOREIGN KEY (`promotion_id`) REFERENCES `promotion` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`service_id`) REFERENCES `service_item` (`service_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='促销活动关联服务表';

-- 初始化权限数据（如果表中没有数据）
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `permission_type`, `parent_id`, `sort`, `menu_path`, `icon`, `description`) VALUES 
('系统管理', 'system:manage', 1, 0, 1, '/system', 'el-icon-s-tools', '系统管理模块'),
('用户管理', 'user:manage', 1, 1, 1, '/system/user', 'el-icon-user', '用户管理'),
('角色管理', 'role:manage', 1, 1, 2, '/system/role', 'el-icon-s-custom', '角色管理'),
('权限管理', 'permission:manage', 1, 1, 3, '/system/permission', 'el-icon-lock', '权限管理'),
('会员管理', 'member:manage', 1, 0, 2, '/member', 'el-icon-user-solid', '会员管理模块'),
('服务管理', 'service:manage', 1, 0, 3, '/service', 'el-icon-scissors', '服务管理模块'),
('预约管理', 'appointment:manage', 1, 0, 4, '/appointment', 'el-icon-date', '预约管理模块'),
('订单管理', 'order:manage', 1, 0, 5, '/order', 'el-icon-s-order', '订单管理模块'),
('库存管理', 'inventory:manage', 1, 0, 6, '/inventory', 'el-icon-box', '库存管理模块'),
('报表统计', 'report:manage', 1, 0, 7, '/report', 'el-icon-data-analysis', '报表统计模块');

-- 初始化按钮权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `permission_type`, `parent_id`, `sort`, `description`) VALUES 
('用户查询', 'user:query', 2, 2, 1, '查询用户列表'),
('用户新增', 'user:add', 2, 2, 2, '新增用户'),
('用户编辑', 'user:edit', 2, 2, 3, '编辑用户'),
('用户删除', 'user:delete', 2, 2, 4, '删除用户'),
('角色查询', 'role:query', 2, 3, 1, '查询角色列表'),
('角色新增', 'role:add', 2, 3, 2, '新增角色'),
('角色编辑', 'role:edit', 2, 3, 3, '编辑角色'),
('角色删除', 'role:delete', 2, 3, 4, '删除角色'),
('权限查询', 'permission:query', 2, 4, 1, '查询权限列表'),
('权限分配', 'permission:assign', 2, 4, 2, '分配权限');

-- 初始化接口权限
INSERT IGNORE INTO `sys_permission` (`permission_name`, `permission_code`, `permission_type`, `parent_id`, `sort`, `description`) VALUES 
('用户列表接口', 'api:user:list', 3, 2, 1, '获取用户列表接口'),
('用户新增接口', 'api:user:add', 3, 2, 2, '新增用户接口'),
('用户编辑接口', 'api:user:edit', 3, 2, 3, '编辑用户接口'),
('用户删除接口', 'api:user:delete', 3, 2, 4, '删除用户接口'),
('角色列表接口', 'api:role:list', 3, 3, 1, '获取角色列表接口'),
('角色新增接口', 'api:role:add', 3, 3, 2, '新增角色接口'),
('角色编辑接口', 'api:role:edit', 3, 3, 3, '编辑角色接口'),
('角色删除接口', 'api:role:delete', 3, 3, 4, '删除角色接口');

-- 分配管理员角色权限（如果还没有分配）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19), (1, 20),
(1, 21), (1, 22), (1, 23), (1, 24), (1, 25), (1, 26), (1, 27), (1, 28);

-- 分配发型师角色权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(2, 5), (2, 6), (2, 7), (2, 8);

-- 分配前台角色权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(3, 5), (3, 7), (3, 8);

-- 显示创建的表
SELECT '数据库更新完成！' as message;