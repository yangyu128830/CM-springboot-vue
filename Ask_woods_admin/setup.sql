
-- ===========================================
-- 创建审计日志表
-- ===========================================

CREATE TABLE IF NOT EXISTS audit_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  operator_id VARCHAR(64),
  action VARCHAR(64),
  target_type VARCHAR(64),
  target_id VARCHAR(64),
  detail TEXT,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ===========================================
-- 管理员账号设置
-- ===========================================

-- 确保有管理员账号（示例）
-- 请根据实际情况修改用户名
UPDATE users
SET is_super_admin = TRUE
WHERE username = 'admin';

-- 如果没有 admin 用户，可以先注册一个，然后执行上面的 UPDATE

-- ===========================================
-- 费用管理表
-- ===========================================

CREATE TABLE IF NOT EXISTS payments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  payment_id VARCHAR(64) UNIQUE NOT NULL COMMENT '费用编号',
  user_id VARCHAR(64) NOT NULL COMMENT '用户ID',
  username VARCHAR(50) COMMENT '用户名',
  category VARCHAR(50) NOT NULL COMMENT '费用类别：water(水费), electricity(电费), gas(燃气费), property(物业费), parking(停车费), other(其他)',
  amount DECIMAL(10,2) NOT NULL COMMENT '费用金额',
  status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态：pending(待缴费), paid(已缴费), overdue(逾期), cancelled(已取消)',
  due_date DATE COMMENT '应缴日期',
  payment_date TIMESTAMP NULL COMMENT '实际缴费日期',
  description TEXT COMMENT '费用说明',
  payment_method VARCHAR(50) COMMENT '支付方式：cash(现金), bank(银行卡), wechat(微信), alipay(支付宝), other(其他)',
  invoice_number VARCHAR(100) COMMENT '发票号码',
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_status (status),
  INDEX idx_category (category),
  INDEX idx_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ===========================================
-- 费用管理测试数据
-- ===========================================

-- 插入测试费用数据
INSERT INTO payments (payment_id, user_id, username, category, amount, status, due_date, description, payment_method, created_at) VALUES
('PAY202409071001', 'user001', '张三', 'water', 85.50, 'pending', '2024-09-15', '9月份水费', NULL, NOW()),
('PAY202409071002', 'user002', '李四', 'electricity', 156.80, 'paid', '2024-09-10', '9月份电费', 'wechat', NOW()),
('PAY202409071003', 'user003', '王五', 'property', 1200.00, 'pending', '2024-09-20', '9月份物业费', NULL, NOW()),
('PAY202409071004', 'user001', '张三', 'gas', 98.60, 'overdue', '2024-08-25', '8月份燃气费', NULL, NOW()),
('PAY202409071005', 'user004', '赵六', 'parking', 300.00, 'paid', '2024-09-05', '9月份停车费', 'cash', NOW()),
('PAY202409071006', 'user002', '李四', 'water', 92.30, 'pending', '2024-09-18', '9月份水费', NULL, NOW()),
('PAY202409071007', 'user005', '孙七', 'electricity', 145.20, 'pending', '2024-09-12', '9月份电费', NULL, NOW()),
('PAY202409071008', 'user003', '王五', 'other', 50.00, 'paid', '2024-09-08', '小区卫生费', 'alipay', NOW());