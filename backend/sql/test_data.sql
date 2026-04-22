-- 创建测试数据库
CREATE DATABASE IF NOT EXISTS barbershop_test DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE barbershop_test;

-- 创建测试表结构（与生产环境一致）

-- 会员表
CREATE TABLE IF NOT EXISTS member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    openid VARCHAR(100) UNIQUE NOT NULL COMMENT '微信openid',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    phone VARCHAR(20) COMMENT '手机号',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    birthday DATE COMMENT '生日',
    points INT DEFAULT 0 COMMENT '积分',
    level_id BIGINT COMMENT '会员等级ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_openid (openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    product_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    category_id BIGINT COMMENT '分类ID',
    brand_id BIGINT COMMENT '品牌ID',
    cost_price DECIMAL(10,2) COMMENT '成本价',
    price DECIMAL(10,2) NOT NULL COMMENT '售价',
    description TEXT COMMENT '商品描述',
    image_url VARCHAR(255) COMMENT '商品图片URL',
    product_no VARCHAR(50) COMMENT '商品编号',
    stock INT DEFAULT 0 COMMENT '库存数量',
    min_stock INT DEFAULT 0 COMMENT '最低库存预警',
    unit VARCHAR(20) COMMENT '单位',
    barcode VARCHAR(50) COMMENT '条形码',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_name (product_name),
    INDEX idx_category (category_id),
    INDEX idx_brand (brand_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 购物车表
CREATE TABLE IF NOT EXISTS cart (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL DEFAULT 1 COMMENT '商品数量',
    selected TINYINT(1) DEFAULT 1 COMMENT '是否选中：0-未选中，1-选中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_member_id (member_id),
    INDEX idx_product_id (product_id),
    UNIQUE KEY uk_member_product (member_id, product_id),
    FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES product(product_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 插入测试数据
INSERT INTO member (id, openid, nickname, phone) VALUES 
(1, 'test_openid_1', '测试用户1', '13800138001'),
(2, 'test_openid_2', '测试用户2', '13800138002')
ON DUPLICATE KEY UPDATE nickname=VALUES(nickname);

INSERT INTO product (product_id, product_name, price, stock, status) VALUES 
(1, '测试商品1', 10.00, 100, 1),
(2, '测试商品2', 20.00, 50, 1),
(3, '测试商品3', 30.00, 0, 0)  -- 下架商品
ON DUPLICATE KEY UPDATE product_name=VALUES(product_name);

-- 清空购物车表
TRUNCATE TABLE cart;