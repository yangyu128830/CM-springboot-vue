-- ===========================================
-- 修复MySQL字符集排序规则不一致问题
-- ===========================================

USE community_environment;

-- 删除外键约束（如果存在）
SET FOREIGN_KEY_CHECKS = 0;

-- 删除现有表（按依赖关系倒序删除）
DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS users;

-- 启用外键约束
SET FOREIGN_KEY_CHECKS = 1;

-- 创建审计日志表
CREATE TABLE IF NOT EXISTS audit_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  operator_id VARCHAR(64),
  action VARCHAR(64),
  target_type VARCHAR(64),
  target_id VARCHAR(64),
  detail TEXT,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 创建用户表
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- ===========================================
-- 插入初始数据
-- ===========================================

-- 插入基础用户数据
INSERT INTO users (user_id, username, password, nickname, phone, email, sex, is_super_admin) VALUES
('admin-001', 'admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', '13800138003', 'admin@example.com', '男', TRUE),
('user-001', 'testuser1', 'e10adc3949ba59abbe56e057f20f883e', '测试用户1', '13800138001', 'test1@example.com', '男', FALSE),
('user-002', 'testuser2', 'e10adc3949ba59abbe56e057f20f883e', '测试用户2', '13800138002', 'test2@example.com', '女', FALSE)
ON DUPLICATE KEY UPDATE
  nickname = VALUES(nickname),
  phone = VALUES(phone),
  email = VALUES(email),
  sex = VALUES(sex),
  is_super_admin = VALUES(is_super_admin);

-- ===========================================
-- 验证修复结果
-- ===========================================

SELECT '数据库表字符集和排序规则修复完成' as status;
SHOW CREATE TABLE users;
