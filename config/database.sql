-- 理发店会员管理系统数据库设计
-- 创建数据库
CREATE DATABASE IF NOT EXISTS barbershop_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE barbershop_system;

-- 1. 用户表（员工表）
CREATE TABLE `sys_user` (
  `user_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
  `email` VARCHAR(100) COMMENT '邮箱',
  `avatar` VARCHAR(255) COMMENT '头像',
  `gender` TINYINT DEFAULT 0 COMMENT '性别 0:未知 1:男 2:女',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='系统用户表（员工）';

-- 2. 角色表
CREATE TABLE `sys_role` (
  `role_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(255) COMMENT '描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='角色表';

-- 3. 用户角色关联表
CREATE TABLE `sys_user_role` (
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`, `role_id`),
  FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`),
  FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`)
) COMMENT='用户角色关联表';

-- 4. 权限表
CREATE TABLE `sys_permission` (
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

-- 5. 角色权限关联表
CREATE TABLE `sys_role_permission` (
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`role_id`, `permission_id`),
  FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`),
  FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`permission_id`)
) COMMENT='角色权限关联表';

-- 6. 会员表
 CREATE TABLE `member` (
  `member_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会员ID',
  `member_no` VARCHAR(30) NOT NULL UNIQUE COMMENT '会员卡号',
  `phone` VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号',
  `password` VARCHAR(100) COMMENT '密码（可选）',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `real_name` VARCHAR(50) COMMENT '真实姓名',
  `gender` TINYINT DEFAULT 0 COMMENT '性别 0:未知 1:男 2:女',
  `birthday` DATE COMMENT '生日',
  `avatar` VARCHAR(255) COMMENT '头像',
  `address` VARCHAR(255) COMMENT '地址',
  `balance` DECIMAL(10,2) DEFAULT 0.00 COMMENT '余额',
  `points` INT DEFAULT 0 COMMENT '积分',
  `member_level` TINYINT DEFAULT 1 COMMENT '会员等级',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:正常',
  `register_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `last_consume_time` DATETIME COMMENT '最后消费时间',
  `last_login_time` DATETIME COMMENT '最后登录时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='会员表';

-- 7. 会员标签表
CREATE TABLE `member_tag` (
  `tag_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '标签ID',
  `tag_name` VARCHAR(50) NOT NULL COMMENT '标签名称',
  `description` VARCHAR(255) COMMENT '描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='会员标签表';

-- 8. 会员-标签关联表
CREATE TABLE `member_tag_relation` (
  `member_id` BIGINT NOT NULL COMMENT '会员ID',
  `tag_id` BIGINT NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`member_id`, `tag_id`),
  FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`),
  FOREIGN KEY (`tag_id`) REFERENCES `member_tag` (`tag_id`)
) COMMENT='会员标签关联表';

-- 9. 服务类别表
CREATE TABLE `service_category` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '类别ID',
  `name` VARCHAR(50) NOT NULL COMMENT '类别名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父类别ID',
  `icon` VARCHAR(255) COMMENT '图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='服务类别表';

-- 10. 服务项目表
CREATE TABLE `service_item` (
  `service_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '服务ID',
  `service_name` VARCHAR(100) NOT NULL COMMENT '服务名称',
  `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
  `duration` INT NOT NULL COMMENT '时长（分钟）',
  `description` VARCHAR(500) COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:下架 1:上架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='服务项目表';

-- 11. 员工服务项目关联表
CREATE TABLE `employee_service` (
  `employee_id` BIGINT NOT NULL COMMENT '员工ID',
  `service_id` BIGINT NOT NULL COMMENT '服务ID',
  PRIMARY KEY (`employee_id`, `service_id`),
  FOREIGN KEY (`employee_id`) REFERENCES `sys_user` (`user_id`),
  FOREIGN KEY (`service_id`) REFERENCES `service_item` (`service_id`)
) COMMENT='员工服务项目关联表';

-- 12. 排班表
CREATE TABLE `schedule` (
  `schedule_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '排班ID',
  `employee_id` BIGINT NOT NULL COMMENT '员工ID',
  `work_date` DATE NOT NULL COMMENT '工作日期',
  `start_time` TIME NOT NULL COMMENT '开始时间',
  `end_time` TIME NOT NULL COMMENT '结束时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:休息 1:工作',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (`employee_id`) REFERENCES `sys_user` (`user_id`)
) COMMENT='排班表';

-- 13. 预约表
CREATE TABLE `appointment` (
  `appointment_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
  `member_id` BIGINT NOT NULL COMMENT '会员ID',
  `employee_id` BIGINT NOT NULL COMMENT '员工ID',
  `service_id` BIGINT NOT NULL COMMENT '服务ID',
  `appointment_time` DATETIME NOT NULL COMMENT '预约时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态 1:待确认 2:已确认 3:已完成 4:已取消',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`),
  FOREIGN KEY (`employee_id`) REFERENCES `sys_user` (`user_id`),
  FOREIGN KEY (`service_id`) REFERENCES `service_item` (`service_id`)
) COMMENT='预约表';

-- 14. 产品表
CREATE TABLE `product` (
  `product_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '产品ID',
  `product_name` VARCHAR(100) NOT NULL COMMENT '产品名称',
  `category_id` BIGINT COMMENT '分类ID',
  `cost_price` DECIMAL(10,2) NOT NULL COMMENT '成本价',
  `sell_price` DECIMAL(10,2) NOT NULL COMMENT '售价',
  `description` VARCHAR(500) COMMENT '描述',
  `image_url` VARCHAR(255) COMMENT '图片URL',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:下架 1:上架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='产品表';

-- 15. 产品分类表
CREATE TABLE `product_category` (
  `category_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='产品分类表';

-- 16. 库存表
CREATE TABLE `inventory` (
  `inventory_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '库存ID',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `quantity` INT NOT NULL DEFAULT 0 COMMENT '库存量',
  `alert_threshold` INT DEFAULT 10 COMMENT '预警阈值',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`)
) COMMENT='库存表';

-- 17. 订单表
CREATE TABLE `order_main` (
  `order_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
  `order_no` VARCHAR(30) NOT NULL UNIQUE COMMENT '订单编号',
  `member_id` BIGINT NOT NULL COMMENT '会员ID',
  `employee_id` BIGINT NOT NULL COMMENT '员工ID',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
  `actual_amount` DECIMAL(10,2) NOT NULL COMMENT '实际支付金额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
  `payment_method` TINYINT NOT NULL COMMENT '支付方式 1:现金 2:微信 3:支付宝 4:余额',
  `status` TINYINT DEFAULT 1 COMMENT '订单状态 1:待支付 2:已支付 3:已完成 4:已取消',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`),
  FOREIGN KEY (`employee_id`) REFERENCES `sys_user` (`user_id`)
) COMMENT='订单主表';

-- 18. 订单明细表
CREATE TABLE `order_detail` (
  `detail_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '详情ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `item_type` TINYINT NOT NULL COMMENT '项目类型 1:服务 2:产品',
  `item_id` BIGINT NOT NULL COMMENT '项目ID',
  `item_name` VARCHAR(100) NOT NULL COMMENT '项目名称',
  `quantity` INT DEFAULT 1 COMMENT '数量',
  `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `subtotal` DECIMAL(10,2) NOT NULL COMMENT '小计',
  FOREIGN KEY (`order_id`) REFERENCES `order_main` (`order_id`)
) COMMENT='订单明细表';

-- 19. 优惠券表
CREATE TABLE `coupon` (
  `coupon_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '优惠券ID',
  `coupon_name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
  `coupon_type` TINYINT NOT NULL COMMENT '类型 1:满减券 2:折扣券',
  `value` DECIMAL(10,2) NOT NULL COMMENT '优惠值',
  `min_spend` DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低消费',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `usage_limit` INT DEFAULT 1 COMMENT '每人限领',
  `total_limit` INT COMMENT '总量限制',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0:下架 1:上架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='优惠券表';

-- 20. 会员优惠券表
CREATE TABLE `member_coupon` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
  `member_id` BIGINT NOT NULL COMMENT '会员ID',
  `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
  `status` TINYINT DEFAULT 1 COMMENT '状态 1:未使用 2:已使用 3:已过期',
  `receive_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time` DATETIME COMMENT '使用时间',
  `order_id` BIGINT COMMENT '使用订单ID',
  FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`),
  FOREIGN KEY (`coupon_id`) REFERENCES `coupon` (`coupon_id`),
  FOREIGN KEY (`order_id`) REFERENCES `order_main` (`order_id`)
) COMMENT='会员优惠券表';

-- 21. 评价表
CREATE TABLE `review` (
  `review_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评价ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `member_id` BIGINT NOT NULL COMMENT '会员ID',
  `employee_id` BIGINT NOT NULL COMMENT '员工ID',
  `score` TINYINT NOT NULL COMMENT '评分 1-5',
  `content` VARCHAR(500) COMMENT '评价内容',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  FOREIGN KEY (`order_id`) REFERENCES `order_main` (`order_id`),
  FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`),
  FOREIGN KEY (`employee_id`) REFERENCES `sys_user` (`user_id`)
) COMMENT='评价表';

-- 22. 消费记录表
CREATE TABLE `consumption_record` (
  `record_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
  `member_id` BIGINT NOT NULL COMMENT '会员ID',
  `type` TINYINT NOT NULL COMMENT '类型 1:消费 2:充值 3:积分变动',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '金额/积分',
  `balance_after` DECIMAL(10,2) COMMENT '余额（消费/充值）',
  `points_after` INT COMMENT '积分（积分变动）',
  `related_order` VARCHAR(30) COMMENT '关联订单号',
  `remark` VARCHAR(255) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`)
) COMMENT='消费记录表';

-- 23. 反馈表
CREATE TABLE `feedback` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `content` text COMMENT '反馈内容',
  `status` int DEFAULT '0' COMMENT '处理状态：0-未处理，1-已处理',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 24. 促销活动表
CREATE TABLE `promotion` (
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

-- 25. 促销活动关联产品表
CREATE TABLE `promotion_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `promotion_id` bigint NOT NULL COMMENT '促销活动ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_promotion_product` (`promotion_id`, `product_id`),
  FOREIGN KEY (`promotion_id`) REFERENCES `promotion` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='促销活动关联产品表';

-- 26. 促销活动关联服务表
CREATE TABLE `promotion_service` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `promotion_id` bigint NOT NULL COMMENT '促销活动ID',
  `service_id` bigint NOT NULL COMMENT '服务ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_promotion_service` (`promotion_id`, `service_id`),
  FOREIGN KEY (`promotion_id`) REFERENCES `promotion` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`service_id`) REFERENCES `service_item` (`service_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='促销活动关联服务表';

-- 初始化数据
-- 初始化角色
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`) VALUES 
('管理员', 'ADMIN', '系统管理员'),
('发型师', 'STYLIST', '美发师'),
('前台', 'RECEPTIONIST', '前台接待');

-- 初始化管理员账号
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `email`, `status`) VALUES 
('admin', '123456', '系统管理员', '13800138000', 'admin@barbershop.com', 1);

-- 分配管理员角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- 初始化权限数据
-- 系统管理权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `permission_type`, `parent_id`, `sort_order`, `url`, `icon`, `description`) VALUES 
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

-- 按钮权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `permission_type`, `parent_id`, `sort_order`, `description`) VALUES 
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

-- 接口权限
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `permission_type`, `parent_id`, `sort_order`, `description`) VALUES 
('用户列表接口', 'api:user:list', 3, 2, 1, '获取用户列表接口'),
('用户新增接口', 'api:user:add', 3, 2, 2, '新增用户接口'),
('用户编辑接口', 'api:user:edit', 3, 2, 3, '编辑用户接口'),
('用户删除接口', 'api:user:delete', 3, 2, 4, '删除用户接口'),
('角色列表接口', 'api:role:list', 3, 3, 1, '获取角色列表接口'),
('角色新增接口', 'api:role:add', 3, 3, 2, '新增角色接口'),
('角色编辑接口', 'api:role:edit', 3, 3, 3, '编辑角色接口'),
('角色删除接口', 'api:role:delete', 3, 3, 4, '删除角色接口');

-- 分配管理员角色权限（管理员拥有所有权限）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19), (1, 20),
(1, 21), (1, 22), (1, 23), (1, 24), (1, 25), (1, 26), (1, 27), (1, 28);

-- 分配发型师角色权限（基础业务权限）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(2, 5), (2, 6), (2, 7), (2, 8);

-- 分配前台角色权限（接待相关权限）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(3, 5), (3, 7), (3, 8);