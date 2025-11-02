-- ===========================================
-- 费用管理板块额外测试数据
-- 用于扩展数据库中的费用记录案例
-- ===========================================

-- 切换到目标数据库
USE community_environment;

-- 插入额外的费用测试数据
INSERT INTO payments (
    payment_id, user_id, username,
    address_unit, address_building, address_floor, address_room,
    category, amount, status, due_date, description, payment_method, created_at
) VALUES
-- 商业用户费用记录
('PAY202409071050', 'user-001', '张三', '1', 'A', '1', '101', 'other', 1500.00, 'pending', '2024-09-30', '商业用电费', NULL, NOW()),
('PAY202409071051', 'user-002', '李四', '2', 'B', '1', '101', 'property', 2000.00, 'paid', '2024-09-15', '商业物业费', 'bank', NOW()),
('PAY202409071052', 'user-003', '王五', '3', 'C', '1', '101', 'parking', 600.00, 'pending', '2024-09-25', '商业停车费', NULL, NOW()),

-- 季节性费用记录
('PAY202409071053', 'user-001', '张三', '1', 'A', '10', '101', 'other', 200.00, 'paid', '2024-09-10', '秋季空调维护费', 'wechat', NOW()),
('PAY202409071054', 'user-002', '李四', '2', 'B', '20', '202', 'other', 150.00, 'pending', '2024-09-20', '冬季取暖费预缴', NULL, NOW()),
('PAY202409071055', 'user-003', '王五', '3', 'C', '15', '1501', 'other', 180.00, 'paid', '2024-09-08', '夏季空调费', 'alipay', NOW()),

-- 临时费用记录
('PAY202409071056', 'user-004', '赵六', '4', 'D', '8', '801', 'other', 25.00, 'paid', '2024-09-05', '快递代收费', 'cash', NOW()),
('PAY202409071057', 'user-005', '孙七', '5', 'E', '12', '1202', 'other', 30.00, 'pending', '2024-09-18', '临时停车费', NULL, NOW()),
('PAY202409071058', 'user-001', '张三', '1', 'A', '10', '101', 'other', 45.00, 'paid', '2024-09-12', '门禁卡补办费', 'wechat', NOW()),

-- 物业专项维修费
('PAY202409071059', 'user-001', '张三', '1', 'A', '10', '101', 'other', 300.00, 'pending', '2024-09-30', '电梯维保费', NULL, NOW()),
('PAY202409071060', 'user-002', '李四', '2', 'B', '20', '202', 'other', 250.00, 'paid', '2024-09-15', '消防设施检修费', 'bank', NOW()),
('PAY202409071061', 'user-003', '王五', '3', 'C', '15', '1501', 'other', 400.00, 'pending', '2024-09-28', '楼道照明改造费', NULL, NOW()),
('PAY202409071062', 'user-004', '赵六', '4', 'D', '8', '801', 'other', 350.00, 'paid', '2024-09-10', '地下车库防水费', 'alipay', NOW()),
('PAY202409071063', 'user-005', '孙七', '5', 'E', '12', '1202', 'other', 280.00, 'pending', '2024-09-25', '安防系统升级费', NULL, NOW()),

-- 不同缴费方式的多样化记录
('PAY202409071064', 'user-001', '张三', '1', 'A', '10', '101', 'water', 76.80, 'paid', '2024-09-15', '9月份水费', 'wechat', NOW()),
('PAY202409071065', 'user-001', '张三', '1', 'A', '10', '101', 'electricity', 123.40, 'paid', '2024-09-15', '9月份电费', 'alipay', NOW()),
('PAY202409071066', 'user-001', '张三', '1', 'A', '10', '101', 'gas', 89.60, 'paid', '2024-09-15', '9月份燃气费', 'bank', NOW()),
('PAY202409071067', 'user-001', '张三', '1', 'A', '10', '101', 'property', 1200.00, 'paid', '2024-09-15', '9月份物业费', 'cash', NOW()),

-- 高层用户的费用记录
('PAY202409071068', 'user-001', '张三', '1', 'A', '28', '2801', 'water', 92.50, 'pending', '2024-09-20', '28楼水费', NULL, NOW()),
('PAY202409071069', 'user-002', '李四', '2', 'B', '26', '2602', 'electricity', 178.90, 'paid', '2024-09-12', '26楼电费', 'wechat', NOW()),
('PAY202409071070', 'user-003', '王五', '3', 'C', '30', '3001', 'property', 1200.00, 'pending', '2024-09-25', '30楼物业费', NULL, NOW()),

-- 地下室用户的费用记录
('PAY202409071071', 'user-004', '赵六', '4', 'D', 'B1', 'B101', 'water', 68.40, 'paid', '2024-09-10', '地下室水费', 'cash', NOW()),
('PAY202409071072', 'user-005', '孙七', '5', 'E', 'B2', 'B201', 'electricity', 145.60, 'pending', '2024-09-18', '地下室电费', NULL, NOW()),
('PAY202409071073', 'user-001', '张三', '1', 'A', 'B1', 'B102', 'parking', 400.00, 'paid', '2024-09-08', '地下车位费', 'bank', NOW()),

-- 近期即将到期的费用（预警测试）
('PAY202409071074', 'user-001', '张三', '1', 'A', '10', '101', 'water', 81.20, 'pending', DATE_ADD(CURDATE(), INTERVAL 1 DAY), '明日到期水费', NULL, NOW()),
('PAY202409071075', 'user-002', '李四', '2', 'B', '20', '202', 'electricity', 134.70, 'pending', DATE_ADD(CURDATE(), INTERVAL 2 DAY), '后天到期电费', NULL, NOW()),
('PAY202409071076', 'user-003', '王五', '3', 'C', '15', '1501', 'gas', 96.80, 'pending', DATE_ADD(CURDATE(), INTERVAL 3 DAY), '3天后到期燃气费', NULL, NOW()),
('PAY202409071077', 'user-004', '赵六', '4', 'D', '8', '801', 'property', 1200.00, 'pending', DATE_ADD(CURDATE(), INTERVAL 5 DAY), '5天后到期物业费', NULL, NOW()),

-- 已逾期未缴费的记录（催缴测试）
('PAY202408071078', 'user-001', '张三', '1', 'A', '10', '101', 'water', 88.90, 'overdue', DATE_SUB(CURDATE(), INTERVAL 5 DAY), '5天前逾期水费', NULL, DATE_SUB(NOW(), INTERVAL 10 DAY)),
('PAY202408071079', 'user-002', '李四', '2', 'B', '20', '202', 'electricity', 142.30, 'overdue', DATE_SUB(CURDATE(), INTERVAL 10 DAY), '10天前逾期电费', NULL, DATE_SUB(NOW(), INTERVAL 15 DAY)),
('PAY202408071080', 'user-003', '王五', '3', 'C', '15', '1501', 'gas', 104.60, 'overdue', DATE_SUB(CURDATE(), INTERVAL 15 DAY), '15天前逾期燃气费', NULL, DATE_SUB(NOW(), INTERVAL 20 DAY)),
('PAY202407071081', 'user-004', '赵六', '4', 'D', '8', '801', 'property', 1200.00, 'overdue', DATE_SUB(CURDATE(), INTERVAL 30 DAY), '30天前逾期物业费', NULL, DATE_SUB(NOW(), INTERVAL 35 DAY)),

-- 大宗费用记录
('PAY202409071082', 'user-001', '张三', '1', 'A', '10', '101', 'other', 5000.00, 'pending', '2024-12-31', '年度物业专项维修基金', NULL, NOW()),
('PAY202409071083', 'user-003', '王五', '3', 'C', '15', '1501', 'other', 3000.00, 'paid', '2024-09-01', '小区景观改造费', 'bank', NOW()),
('PAY202409071084', 'user-005', '孙七', '5', 'E', '12', '1202', 'other', 2500.00, 'pending', '2024-10-15', '智能门禁系统建设费', NULL, NOW()),

-- 不同费用的详细描述
('PAY202409071085', 'user-001', '张三', '1', 'A', '10', '101', 'other', 120.00, 'paid', '2024-09-10', '小区公共照明电费分摊', 'wechat', NOW()),
('PAY202409071086', 'user-002', '李四', '2', 'B', '20', '202', 'other', 85.00, 'pending', '2024-09-20', '楼道清洁卫生费', NULL, NOW()),
('PAY202409071087', 'user-003', '王五', '3', 'C', '15', '1501', 'other', 65.00, 'paid', '2024-09-08', '垃圾分类处理费', 'alipay', NOW()),
('PAY202409071088', 'user-004', '赵六', '4', 'D', '8', '801', 'other', 95.00, 'pending', '2024-09-25', '安防监控维护费', NULL, NOW()),
('PAY202409071089', 'user-005', '孙七', '5', 'E', '12', '1202', 'other', 110.00, 'paid', '2024-09-12', '电梯运行维护费', 'cash', NOW()),

-- 季节性调整费
('PAY202409071090', 'user-001', '张三', '1', 'A', '10', '101', 'water', 95.80, 'pending', '2024-09-22', '9月份水费（夏季高峰）', NULL, NOW()),
('PAY202409071091', 'user-002', '李四', '2', 'B', '20', '202', 'electricity', 165.40, 'paid', '2024-09-15', '9月份电费（空调使用高峰）', 'wechat', NOW()),
('PAY202409071092', 'user-003', '王五', '3', 'C', '15', '1501', 'gas', 125.60, 'pending', '2024-09-28', '9月份燃气费（炊事高峰）', NULL, NOW()),

-- 优惠活动相关费用
('PAY202409071093', 'user-001', '张三', '1', 'A', '10', '101', 'property', 1080.00, 'paid', '2024-09-10', '9月份物业费（老年优惠减免120元）', 'alipay', NOW()),
('PAY202409071094', 'user-004', '赵六', '4', 'D', '8', '801', 'parking', 270.00, 'pending', '2024-09-20', '9月份停车费（月卡优惠30元）', NULL, NOW()),
('PAY202409071095', 'user-005', '孙七', '5', 'E', '12', '1202', 'water', 76.50, 'paid', '2024-09-12', '9月份水费（节水优惠10元）', 'wechat', NOW())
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

-- 更新统计信息
SELECT
    '费用数据插入完成！' as status,
    COUNT(*) as total_payments_added,
    SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending_count,
    SUM(CASE WHEN status = 'paid' THEN 1 ELSE 0 END) as paid_count,
    SUM(CASE WHEN status = 'overdue' THEN 1 ELSE 0 END) as overdue_count,
    SUM(CASE WHEN status = 'cancelled' THEN 1 ELSE 0 END) as cancelled_count,
    SUM(amount) as total_amount,
    AVG(amount) as average_amount,
    MAX(amount) as max_amount,
    MIN(amount) as min_amount
FROM payments
WHERE payment_id LIKE 'PAY2024090710%'
    OR payment_id LIKE 'PAY2024080710%'
    OR payment_id LIKE 'PAY2024070710%';
