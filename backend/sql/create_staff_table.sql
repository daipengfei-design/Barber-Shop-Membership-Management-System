-- 员工表
CREATE TABLE IF NOT EXISTS staff (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '员工ID',
    employee_id VARCHAR(50) NOT NULL UNIQUE COMMENT '员工工号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    position VARCHAR(100) COMMENT '职位',
    hire_date DATE COMMENT '入职日期',
    salary DECIMAL(10, 2) DEFAULT 0.00 COMMENT '基本工资',
    commission DECIMAL(5, 2) DEFAULT 0.00 COMMENT '提成比例(%)',
    status TINYINT DEFAULT 1 COMMENT '状态：1-在职，0-离职',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- 添加索引
CREATE INDEX idx_staff_employee_id ON staff(employee_id);
CREATE INDEX idx_staff_phone ON staff(phone);
CREATE INDEX idx_staff_position ON staff(position);
CREATE INDEX idx_staff_status ON staff(status);

-- 插入示例数据
INSERT INTO staff (employee_id, name, phone, position, hire_date, salary, commission, status, remark) VALUES
('S001', '张三', '13800138001', '发型师', '2023-01-15', 8000.00, 15.00, 1, '高级发型师，擅长剪发和染发'),
('S002', '李四', '13800138002', '助理', '2023-02-20', 4000.00, 5.00, 1, '助理发型师，学习能力强'),
('S003', '王五', '13800138003', '前台', '2023-03-10', 3500.00, 2.00, 1, '前台接待，负责客户服务和预约管理'),
('S004', '赵六', '13800138004', '发型师', '2023-04-05', 7500.00, 12.00, 1, '中级发型师，擅长烫发'),
('S005', '钱七', '13800138005', '店长', '2022-12-01', 12000.00, 5.00, 1, '店长，负责店铺整体运营管理');