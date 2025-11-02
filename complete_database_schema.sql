-- ===========================================
-- 社区管理系统完整数据库结构
-- 根据前端页面功能自动生成
-- ===========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS community_environment
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE community_environment;

-- ===========================================
-- 用户表 (users)
-- ===========================================
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(100) COMMENT '昵称',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    sex VARCHAR(10) COMMENT '性别',
    avatar VARCHAR(255) COMMENT '头像',
    create_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    is_super_admin BOOLEAN DEFAULT FALSE COMMENT '是否超级管理员',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ===========================================
-- 费用表 (payments)
-- ===========================================
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_id VARCHAR(64) UNIQUE NOT NULL COMMENT '费用编号',
    user_id VARCHAR(64) NOT NULL COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    -- 地址字段（结构化存储）
    address_unit VARCHAR(10) COMMENT '单元',
    address_building VARCHAR(10) COMMENT '栋',
    address_floor VARCHAR(10) COMMENT '楼',
    address_room VARCHAR(10) COMMENT '房间号',
    -- 费用信息
    category VARCHAR(50) NOT NULL COMMENT '费用类别：water(水费), electricity(电费), gas(燃气费), property(物业费), parking(停车费), other(其他)',
    amount DECIMAL(10,2) NOT NULL COMMENT '费用金额',
    status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态：pending(待缴费), paid(已缴费), overdue(逾期), cancelled(已取消)',
    -- 时间信息
    due_date DATE COMMENT '应缴日期',
    payment_date TIMESTAMP NULL COMMENT '实际缴费日期',
    -- 支付信息
    payment_method VARCHAR(50) COMMENT '支付方式：cash(现金), bank(银行卡), wechat(微信), alipay(支付宝), other(其他)',
    invoice_number VARCHAR(100) COMMENT '发票号码',
    -- 描述信息
    description TEXT COMMENT '费用说明',
    -- 时间戳
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    -- 索引
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_category (category),
    INDEX idx_due_date (due_date),
    INDEX idx_payment_date (payment_date),
    INDEX idx_created_at (created_at),
    INDEX idx_payment_id (payment_id),
    -- 复合索引
    INDEX idx_user_status (user_id, status),
    INDEX idx_category_status (category, status),
    INDEX idx_due_status (due_date, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ===========================================
-- 审计日志表 (audit_log)
-- ===========================================
CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    operator_id VARCHAR(64) COMMENT '操作者ID',
    action VARCHAR(64) NOT NULL COMMENT '操作类型',
    target_type VARCHAR(64) NOT NULL COMMENT '目标类型',
    target_id VARCHAR(64) NOT NULL COMMENT '目标ID',
    detail TEXT COMMENT '操作详情',
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_operator (operator_id),
    INDEX idx_action (action),
    INDEX idx_target (target_type, target_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ===========================================
-- 活动表 (community_activity)
-- ===========================================
CREATE TABLE IF NOT EXISTS community_activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    activity_id VARCHAR(64) UNIQUE NOT NULL COMMENT '活动编号',
    title VARCHAR(200) NOT NULL COMMENT '活动标题',
    description TEXT COMMENT '活动描述',
    category VARCHAR(50) COMMENT '活动类别',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    start_time TIME COMMENT '开始时间',
    end_time TIME COMMENT '结束时间',
    location VARCHAR(200) COMMENT '活动地点',
    max_participants INT COMMENT '最大参与人数',
    current_participants INT DEFAULT 0 COMMENT '当前参与人数',
    organizer_id VARCHAR(64) COMMENT '组织者ID',
    organizer_name VARCHAR(100) COMMENT '组织者姓名',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    status VARCHAR(20) DEFAULT 'draft' COMMENT '状态：draft(草稿), published(已发布), ongoing(进行中), completed(已完成), cancelled(已取消)',
    is_featured BOOLEAN DEFAULT FALSE COMMENT '是否精选',
    tags VARCHAR(500) COMMENT '标签（JSON格式）',
    images TEXT COMMENT '图片URLs（JSON格式）',
    requirements TEXT COMMENT '参与要求',
    notes TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_activity_id (activity_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_start_date (start_date),
    INDEX idx_organizer (organizer_id),
    INDEX idx_featured (is_featured)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ===========================================
-- 活动参与者表 (activity_participants)
-- ===========================================
CREATE TABLE IF NOT EXISTS activity_participants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    activity_id VARCHAR(64) NOT NULL COMMENT '活动ID',
    user_id VARCHAR(64) NOT NULL COMMENT '用户ID',
    username VARCHAR(100) COMMENT '用户名',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    registration_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    status VARCHAR(20) DEFAULT 'registered' COMMENT '状态：registered(已报名), confirmed(已确认), attended(已参加), cancelled(已取消)',
    notes TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    INDEX idx_activity (activity_id),
    INDEX idx_user (user_id),
    INDEX idx_status (status),
    INDEX idx_registration_time (registration_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ===========================================
-- 问题反馈表 (problem_feedback)
-- ===========================================
CREATE TABLE IF NOT EXISTS problem_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    feedback_id VARCHAR(64) UNIQUE NOT NULL COMMENT '反馈编号',
    user_id VARCHAR(64) NOT NULL COMMENT '用户ID',
    username VARCHAR(100) COMMENT '用户名',
    title VARCHAR(200) NOT NULL COMMENT '问题标题',
    description TEXT NOT NULL COMMENT '问题描述',
    category VARCHAR(50) COMMENT '问题类别',
    priority VARCHAR(20) DEFAULT 'normal' COMMENT '优先级：low(低), normal(普通), high(高), urgent(紧急)',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending(待处理), processing(处理中), resolved(已解决), closed(已关闭)',
    location VARCHAR(200) COMMENT '问题地点',
    images TEXT COMMENT '图片URLs（JSON格式）',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    assigned_to VARCHAR(64) COMMENT '分配给',
    assigned_name VARCHAR(100) COMMENT '分配人姓名',
    solution TEXT COMMENT '解决方案',
    resolved_at TIMESTAMP NULL COMMENT '解决时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_feedback_id (feedback_id),
    INDEX idx_user (user_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    INDEX idx_assigned_to (assigned_to),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ===========================================
-- 维修反馈表 (repair_feedback)
-- ===========================================
CREATE TABLE IF NOT EXISTS repair_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    feedback_id VARCHAR(64) UNIQUE NOT NULL COMMENT '反馈编号',
    user_id VARCHAR(64) NOT NULL COMMENT '用户ID',
    username VARCHAR(100) COMMENT '用户名',
    title VARCHAR(200) NOT NULL COMMENT '维修标题',
    description TEXT NOT NULL COMMENT '维修描述',
    category VARCHAR(50) COMMENT '维修类别',
    priority VARCHAR(20) DEFAULT 'normal' COMMENT '优先级：low(低), normal(普通), high(高), urgent(紧急)',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending(待处理), processing(处理中), completed(已完成), cancelled(已取消)',
    location VARCHAR(200) COMMENT '维修地点',
    images TEXT COMMENT '图片URLs（JSON格式）',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    assigned_to VARCHAR(64) COMMENT '分配给',
    assigned_name VARCHAR(100) COMMENT '分配人姓名',
    repair_details TEXT COMMENT '维修详情',
    estimated_cost DECIMAL(10,2) COMMENT '预估费用',
    actual_cost DECIMAL(10,2) COMMENT '实际费用',
    completed_at TIMESTAMP NULL COMMENT '完成时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_feedback_id (feedback_id),
    INDEX idx_user (user_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    INDEX idx_assigned_to (assigned_to),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ===========================================
-- 初始化数据
-- ===========================================

-- 插入管理员用户
INSERT INTO users (user_id, username, password, nickname, phone, email, sex, is_super_admin) VALUES
('admin-001', 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800138000', 'admin@community.com', '男', TRUE)
ON DUPLICATE KEY UPDATE
    nickname = VALUES(nickname),
    phone = VALUES(phone),
    email = VALUES(email),
    sex = VALUES(sex),
    is_super_admin = VALUES(is_super_admin);

-- 插入测试用户
INSERT INTO users (user_id, username, password, nickname, phone, email, sex, is_super_admin) VALUES
('user-001', 'zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', '13800138001', 'zhangsan@example.com', '男', FALSE),
('user-002', 'lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', '13800138002', 'lisi@example.com', '女', FALSE),
('user-003', 'wangwu', 'e10adc3949ba59abbe56e057f20f883e', '王五', '13800138003', 'wangwu@example.com', '男', FALSE),
('user-004', 'zhaoliu', 'e10adc3949ba59abbe56e057f20f883e', '赵六', '13800138004', 'zhaoliu@example.com', '女', FALSE),
('user-005', 'sunqi', 'e10adc3949ba59abbe56e057f20f883e', '孙七', '13800138005', 'sunqi@example.com', '男', FALSE)
ON DUPLICATE KEY UPDATE
    nickname = VALUES(nickname),
    phone = VALUES(phone),
    email = VALUES(email),
    sex = VALUES(sex),
    is_super_admin = VALUES(is_super_admin);

-- 插入测试费用数据
INSERT INTO payments (
    payment_id, user_id, username,
    address_unit, address_building, address_floor, address_room,
    category, amount, status, due_date, description, payment_method, created_at
) VALUES
-- 原始数据
('PAY202409071001', 'user-001', '张三', '1', 'A', '10', '101', 'water', 85.50, 'pending', '2024-09-15', '9月份水费', NULL, NOW()),
('PAY202409071002', 'user-002', '李四', '2', 'B', '20', '202', 'electricity', 156.80, 'paid', '2024-09-10', '9月份电费', 'wechat', NOW()),
('PAY202409071003', 'user-003', '王五', '3', 'C', '15', '1501', 'property', 1200.00, 'pending', '2024-09-20', '9月份物业费', NULL, NOW()),
('PAY202409071004', 'user-001', '张三', '1', 'A', '10', '101', 'gas', 98.60, 'overdue', '2024-08-25', '8月份燃气费', NULL, NOW()),
('PAY202409071005', 'user-004', '赵六', '4', 'D', '8', '801', 'parking', 300.00, 'paid', '2024-09-05', '9月份停车费', 'cash', NOW()),
('PAY202409071006', 'user-002', '李四', '2', 'B', '20', '202', 'water', 92.30, 'pending', '2024-09-18', '9月份水费', NULL, NOW()),
('PAY202409071007', 'user-005', '孙七', '5', 'E', '12', '1202', 'electricity', 145.20, 'pending', '2024-09-12', '9月份电费', NULL, NOW()),
('PAY202409071008', 'user-003', '王五', '3', 'C', '15', '1501', 'other', 50.00, 'paid', '2024-09-08', '小区卫生费', 'alipay', NOW()),

-- 新增更多样化测试数据
-- 张三的更多费用记录
('PAY202409071009', 'user-001', '张三', '1', 'A', '10', '101', 'electricity', 134.20, 'pending', '2024-09-25', '9月份电费', NULL, NOW()),
('PAY202409071010', 'user-001', '张三', '1', 'A', '10', '101', 'property', 1200.00, 'paid', '2024-08-20', '8月份物业费', 'bank', NOW()),
('PAY202409071011', 'user-001', '张三', '1', 'A', '10', '101', 'parking', 300.00, 'overdue', '2024-08-15', '8月份停车费', NULL, NOW()),

-- 李四的更多费用记录
('PAY202409071012', 'user-002', '李四', '2', 'B', '20', '202', 'gas', 125.80, 'paid', '2024-09-08', '9月份燃气费', 'alipay', NOW()),
('PAY202409071013', 'user-002', '李四', '2', 'B', '20', '202', 'property', 1200.00, 'pending', '2024-09-20', '9月份物业费', NULL, NOW()),
('PAY202409071014', 'user-002', '李四', '2', 'B', '20', '202', 'other', 75.00, 'paid', '2024-09-01', '小区垃圾处理费', 'wechat', NOW()),

-- 王五的更多费用记录
('PAY202409071015', 'user-003', '王五', '3', 'C', '15', '1501', 'water', 78.90, 'paid', '2024-09-10', '9月份水费', 'cash', NOW()),
('PAY202409071016', 'user-003', '王五', '3', 'C', '15', '1501', 'electricity', 168.50, 'pending', '2024-09-22', '9月份电费', NULL, NOW()),
('PAY202409071017', 'user-003', '王五', '3', 'C', '15', '1501', 'gas', 142.30, 'overdue', '2024-08-30', '8月份燃气费', NULL, NOW()),

-- 赵六的更多费用记录
('PAY202409071018', 'user-004', '赵六', '4', 'D', '8', '801', 'water', 91.20, 'paid', '2024-09-12', '9月份水费', 'wechat', NOW()),
('PAY202409071019', 'user-004', '赵六', '4', 'D', '8', '801', 'electricity', 158.70, 'pending', '2024-09-18', '9月份电费', NULL, NOW()),
('PAY202409071020', 'user-004', '赵六', '4', 'D', '8', '801', 'property', 1200.00, 'paid', '2024-09-15', '9月份物业费', 'bank', NOW()),

-- 孙七的更多费用记录
('PAY202409071021', 'user-005', '孙七', '5', 'E', '12', '1202', 'water', 86.40, 'pending', '2024-09-20', '9月份水费', NULL, NOW()),
('PAY202409071022', 'user-005', '孙七', '5', 'E', '12', '1202', 'gas', 116.90, 'paid', '2024-09-05', '9月份燃气费', 'alipay', NOW()),
('PAY202409071023', 'user-005', '孙七', '5', 'E', '12', '1202', 'property', 1200.00, 'overdue', '2024-08-20', '8月份物业费', NULL, NOW()),

-- 新增其他用户的费用记录
('PAY202409071024', 'user-001', '张三', '1', 'A', '10', '101', 'other', 120.00, 'pending', '2024-09-25', '小区电梯维护费', NULL, NOW()),
('PAY202409071025', 'user-002', '李四', '2', 'B', '20', '202', 'parking', 300.00, 'paid', '2024-09-10', '9月份停车费', 'cash', NOW()),
('PAY202409071026', 'user-003', '王五', '3', 'C', '15', '1501', 'parking', 300.00, 'pending', '2024-09-20', '9月份停车费', NULL, NOW()),
('PAY202409071027', 'user-004', '赵六', '4', 'D', '8', '801', 'other', 85.00, 'paid', '2024-09-08', '小区保安费', 'wechat', NOW()),
('PAY202409071028', 'user-005', '孙七', '5', 'E', '12', '1202', 'other', 95.00, 'overdue', '2024-08-25', '小区绿化费', NULL, NOW()),

-- 添加不同栋数的更多数据
('PAY202409071029', 'user-001', '张三', '1', 'A', '5', '501', 'water', 82.60, 'paid', '2024-09-10', '9月份水费', 'alipay', NOW()),
('PAY202409071030', 'user-002', '李四', '2', 'B', '8', '801', 'electricity', 149.30, 'pending', '2024-09-22', '9月份电费', NULL, NOW()),
('PAY202409071031', 'user-003', '王五', '3', 'C', '12', '1201', 'gas', 138.70, 'paid', '2024-09-08', '9月份燃气费', 'wechat', NOW()),
('PAY202409071032', 'user-004', '赵六', '4', 'D', '18', '1802', 'property', 1200.00, 'pending', '2024-09-25', '9月份物业费', NULL, NOW()),
('PAY202409071033', 'user-005', '孙七', '5', 'E', '25', '2503', 'parking', 300.00, 'paid', '2024-09-12', '9月份停车费', 'bank', NOW()),

-- 历史数据（过去几个月）
('PAY202408071034', 'user-001', '张三', '1', 'A', '10', '101', 'water', 88.90, 'paid', '2024-08-15', '8月份水费', 'cash', '2024-08-01 10:00:00'),
('PAY202408071035', 'user-002', '李四', '2', 'B', '20', '202', 'electricity', 162.40, 'paid', '2024-08-10', '8月份电费', 'wechat', '2024-08-02 14:30:00'),
('PAY202407071036', 'user-003', '王五', '3', 'C', '15', '1501', 'property', 1200.00, 'paid', '2024-07-20', '7月份物业费', 'bank', '2024-07-05 09:15:00'),
('PAY202407071037', 'user-001', '张三', '1', 'A', '10', '101', 'gas', 105.20, 'paid', '2024-07-25', '7月份燃气费', 'alipay', '2024-07-08 16:45:00'),
('PAY202406071038', 'user-004', '赵六', '4', 'D', '8', '801', 'parking', 300.00, 'paid', '2024-06-15', '6月份停车费', 'cash', '2024-06-10 11:20:00'),

-- 即将到期的费用
('PAY202409071039', 'user-001', '张三', '1', 'A', '10', '101', 'electricity', 145.80, 'pending', '2024-09-28', '9月份电费', NULL, NOW()),
('PAY202409071040', 'user-002', '李四', '2', 'B', '20', '202', 'water', 89.70, 'pending', '2024-09-30', '9月份水费', NULL, NOW()),
('PAY202409071041', 'user-003', '王五', '3', 'C', '15', '1501', 'gas', 132.40, 'pending', '2024-09-29', '9月份燃气费', NULL, NOW()),

-- 逾期费用（需要特别关注）
('PAY202408071042', 'user-001', '张三', '1', 'A', '10', '101', 'property', 1200.00, 'overdue', '2024-08-20', '8月份物业费（逾期）', NULL, '2024-08-15 08:00:00'),
('PAY202408071043', 'user-004', '赵六', '4', 'D', '8', '801', 'water', 94.50, 'overdue', '2024-08-25', '8月份水费（逾期）', NULL, '2024-08-20 12:30:00'),
('PAY202407071044', 'user-005', '孙七', '5', 'E', '12', '1202', 'electricity', 158.90, 'overdue', '2024-07-30', '7月份电费（逾期）', NULL, '2024-07-25 15:45:00'),

-- 已取消的费用记录
('PAY202409071045', 'user-002', '李四', '2', 'B', '20', '202', 'other', 60.00, 'cancelled', '2024-09-05', '小区活动费（已取消）', NULL, NOW()),
('PAY202408071046', 'user-003', '王五', '3', 'C', '15', '1501', 'parking', 300.00, 'cancelled', '2024-08-10', '8月份停车费（已取消）', NULL, '2024-08-08 10:20:00'),

-- 大额费用记录
('PAY202409071047', 'user-001', '张三', '1', 'A', '10', '101', 'property', 2400.00, 'paid', '2024-09-01', '上半年物业费', 'bank', NOW()),
('PAY202409071048', 'user-003', '王五', '3', 'C', '15', '1501', 'other', 500.00, 'pending', '2024-09-25', '小区装修押金', NULL, NOW()),
('PAY202409071049', 'user-005', '孙七', '5', 'E', '12', '1202', 'other', 800.00, 'paid', '2024-09-10', '小区设施维修费', 'cash', NOW())
ON DUPLICATE KEY UPDATE
    username = VALUES(username),
    address_unit = VALUES(address_unit),
    address_building = VALUES(address_building),
    address_floor = VALUES(address_floor),
    address_room = VALUES(address_room),
    category = VALUES(category),
    amount = VALUES(amount),
    status = VALUES(status),
    due_date = VALUES(due_date),
    description = VALUES(description),
    payment_method = VALUES(payment_method);

-- 插入测试活动数据
INSERT INTO community_activity (
    activity_id, title, description, category, start_date, end_date,
    start_time, end_time, location, max_participants, organizer_id, organizer_name,
    contact_phone, status, created_at
) VALUES
('ACT20240907001', '社区秋季运动会', '社区居民秋季健身活动，包含羽毛球、乒乓球、跑步等项目', 'sports', '2024-10-01', '2024-10-01', '09:00:00', '17:00:00', '社区体育馆', 200, 'admin-001', '社区管理中心', '13800138000', 'published', NOW()),
('ACT20240907002', '环保志愿活动', '社区垃圾分类宣传和清理活动', 'volunteer', '2024-09-15', '2024-09-15', '14:00:00', '16:00:00', '社区广场', 50, 'admin-001', '环保小组', '13800138000', 'published', NOW()),
('ACT20240907003', '老年健康讲座', '邀请专家为社区老人讲解健康养生知识', 'health', '2024-09-20', '2024-09-20', '10:00:00', '11:30:00', '社区活动中心', 100, 'admin-001', '社区服务中心', '13800138000', 'draft', NOW())
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    description = VALUES(description),
    category = VALUES(category),
    start_date = VALUES(start_date),
    end_date = VALUES(end_date),
    start_time = VALUES(start_time),
    end_time = VALUES(end_time),
    location = VALUES(location),
    max_participants = VALUES(max_participants),
    organizer_name = VALUES(organizer_name),
    contact_phone = VALUES(contact_phone),
    status = VALUES(status);

-- ===========================================
-- 视图定义
-- ===========================================

-- 费用统计视图
CREATE OR REPLACE VIEW payment_statistics AS
SELECT
    COUNT(*) as total_payments,
    SUM(CASE WHEN status = 'paid' THEN 1 ELSE 0 END) as paid_count,
    SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending_count,
    SUM(CASE WHEN status = 'overdue' THEN 1 ELSE 0 END) as overdue_count,
    SUM(CASE WHEN status = 'cancelled' THEN 1 ELSE 0 END) as cancelled_count,
    SUM(amount) as total_amount,
    SUM(CASE WHEN status = 'paid' THEN amount ELSE 0 END) as paid_amount,
    SUM(CASE WHEN status = 'pending' THEN amount ELSE 0 END) as pending_amount,
    SUM(CASE WHEN status = 'overdue' THEN amount ELSE 0 END) as overdue_amount,
    category,
    COUNT(*) as category_count
FROM payments
GROUP BY category;

-- 用户费用汇总视图
CREATE OR REPLACE VIEW user_payment_summary AS
SELECT
    u.user_id,
    u.username,
    u.nickname,
    u.phone,
    COUNT(p.id) as total_payments,
    SUM(CASE WHEN p.status = 'paid' THEN p.amount ELSE 0 END) as total_paid_amount,
    SUM(CASE WHEN p.status = 'pending' THEN p.amount ELSE 0 END) as total_pending_amount,
    SUM(CASE WHEN p.status = 'overdue' THEN p.amount ELSE 0 END) as total_overdue_amount,
    MAX(p.created_at) as last_payment_date,
    GROUP_CONCAT(DISTINCT p.category) as payment_categories
FROM users u
LEFT JOIN payments p ON u.user_id = p.user_id
GROUP BY u.user_id, u.username, u.nickname, u.phone;

-- ===========================================
-- 存储过程定义
-- ===========================================

-- 生成费用编号的存储过程
DELIMITER //
CREATE PROCEDURE generate_payment_id(OUT payment_id VARCHAR(64))
BEGIN
    DECLARE current_date VARCHAR(8);
    DECLARE sequence_num INT;

    SET current_date = DATE_FORMAT(NOW(), '%Y%m%d');
    SET sequence_num = (SELECT COUNT(*) + 1 FROM payments WHERE DATE(created_at) = CURDATE());

    SET payment_id = CONCAT('PAY', current_date, LPAD(sequence_num, 3, '0'));
END //
DELIMITER ;

-- 生成活动编号的存储过程
DELIMITER //
CREATE PROCEDURE generate_activity_id(OUT activity_id VARCHAR(64))
BEGIN
    DECLARE current_date VARCHAR(8);
    DECLARE sequence_num INT;

    SET current_date = DATE_FORMAT(NOW(), '%Y%m%d');
    SET sequence_num = (SELECT COUNT(*) + 1 FROM community_activity WHERE DATE(created_at) = CURDATE());

    SET activity_id = CONCAT('ACT', current_date, LPAD(sequence_num, 3, '0'));
END //
DELIMITER ;

-- 生成反馈编号的存储过程
DELIMITER //
CREATE PROCEDURE generate_feedback_id(OUT feedback_id VARCHAR(64))
BEGIN
    DECLARE current_date VARCHAR(8);
    DECLARE sequence_num INT;

    SET current_date = DATE_FORMAT(NOW(), '%Y%m%d');
    SET sequence_num = (SELECT COUNT(*) + 1 FROM problem_feedback WHERE DATE(created_at) = CURDATE())
                     + (SELECT COUNT(*) + 1 FROM repair_feedback WHERE DATE(created_at) = CURDATE());

    SET feedback_id = CONCAT('FB', current_date, LPAD(sequence_num, 3, '0'));
END //
DELIMITER ;

-- ===========================================
-- 触发器定义
-- ===========================================

-- 费用表更新时自动记录审计日志
DELIMITER //
CREATE TRIGGER payment_update_audit
AFTER UPDATE ON payments
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status THEN
        INSERT INTO audit_log (operator_id, action, target_type, target_id, detail)
        VALUES ('system', 'UPDATE_PAYMENT_STATUS', 'Payment', NEW.payment_id,
                CONCAT('状态从', OLD.status, '更新为', NEW.status));
    END IF;
END //
DELIMITER ;

-- 活动参与人数自动更新
DELIMITER //
CREATE TRIGGER activity_participant_count_update
AFTER INSERT ON activity_participants
FOR EACH ROW
BEGIN
    UPDATE community_activity
    SET current_participants = (
        SELECT COUNT(*) FROM activity_participants
        WHERE activity_id = NEW.activity_id AND status IN ('registered', 'confirmed')
    )
    WHERE activity_id = NEW.activity_id;
END //
DELIMITER ;

DELIMITER //
CREATE TRIGGER activity_participant_count_update_del
AFTER DELETE ON activity_participants
FOR EACH ROW
BEGIN
    UPDATE community_activity
    SET current_participants = (
        SELECT COUNT(*) FROM activity_participants
        WHERE activity_id = OLD.activity_id AND status IN ('registered', 'confirmed')
    )
    WHERE activity_id = OLD.activity_id;
END //
DELIMITER ;

-- ===========================================
-- 权限和安全设置
-- ===========================================

-- 创建数据库用户（根据实际需要调整）
-- CREATE USER 'community_app'@'localhost' IDENTIFIED BY 'your_secure_password';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON community_environment.* TO 'community_app'@'localhost';
-- FLUSH PRIVILEGES;

-- ===========================================
-- 数据验证和约束
-- ===========================================

-- 添加外键约束（可选，根据实际需要启用）
-- ALTER TABLE payments ADD CONSTRAINT fk_payment_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE;
-- ALTER TABLE activity_participants ADD CONSTRAINT fk_participant_activity FOREIGN KEY (activity_id) REFERENCES community_activity(activity_id) ON DELETE CASCADE;
-- ALTER TABLE activity_participants ADD CONSTRAINT fk_participant_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE;

-- ===========================================
-- 完成提示
-- ===========================================

SELECT '数据库结构创建完成！' as status;
SELECT
    (SELECT COUNT(*) FROM users) as users_count,
    (SELECT COUNT(*) FROM payments) as payments_count,
    (SELECT COUNT(*) FROM community_activity) as activities_count,
    (SELECT COUNT(*) FROM problem_feedback) as problem_feedbacks_count,
    (SELECT COUNT(*) FROM repair_feedback) as repair_feedbacks_count,
    (SELECT COUNT(*) FROM audit_log) as audit_logs_count;
