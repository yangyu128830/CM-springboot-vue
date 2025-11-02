-- 初始化用户数据脚本
USE community_environment;

-- 检查用户表是否存在
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    sex VARCHAR(10),
    avatar VARCHAR(255),
    create_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_super_admin BOOLEAN DEFAULT FALSE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 清空现有数据（可选）
-- TRUNCATE TABLE users;

-- 插入测试用户数据
INSERT INTO users (user_id, username, password, nickname, phone, email, sex, is_super_admin) VALUES
('admin-001', 'admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', '13800138003', 'admin@example.com', '男', TRUE)
ON DUPLICATE KEY UPDATE 
    nickname = VALUES(nickname),
    phone = VALUES(phone),
    email = VALUES(email),
    sex = VALUES(sex),
    is_super_admin = VALUES(is_super_admin);

INSERT INTO users (user_id, username, password, nickname, phone, email, sex, is_super_admin) VALUES
('user-001', 'testuser1', 'e10adc3949ba59abbe56e057f20f883e', '测试用户1', '13800138001', 'test1@example.com', '男', FALSE)
ON DUPLICATE KEY UPDATE 
    nickname = VALUES(nickname),
    phone = VALUES(phone),
    email = VALUES(email),
    sex = VALUES(sex),
    is_super_admin = VALUES(is_super_admin);

INSERT INTO users (user_id, username, password, nickname, phone, email, sex, is_super_admin) VALUES
('user-002', 'testuser2', 'e10adc3949ba59abbe56e057f20f883e', '测试用户2', '13800138002', 'test2@example.com', '女', FALSE)
ON DUPLICATE KEY UPDATE 
    nickname = VALUES(nickname),
    phone = VALUES(phone),
    email = VALUES(email),
    sex = VALUES(sex),
    is_super_admin = VALUES(is_super_admin);

-- 验证数据
SELECT '用户数据初始化完成' as info;
SELECT user_id, username, nickname, phone, is_super_admin FROM users;
SELECT COUNT(*) as total_users FROM users;
