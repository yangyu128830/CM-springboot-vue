-- 检查数据库中费用管理相关的数据
USE community_environment;

-- 1. 检查用户表中的管理员用户
SELECT '=== 用户表数据 ===' as info;
SELECT user_id, username, nickname, is_super_admin FROM users WHERE is_super_admin = TRUE OR username = 'admin';

-- 2. 检查费用表中的数据
SELECT '=== 费用表数据统计 ===' as info;
SELECT
    COUNT(*) as total_payments,
    SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending_count,
    SUM(CASE WHEN status = 'paid' THEN 1 ELSE 0 END) as paid_count,
    SUM(CASE WHEN status = 'overdue' THEN 1 ELSE 0 END) as overdue_count,
    SUM(CASE WHEN status = 'cancelled' THEN 1 ELSE 0 END) as cancelled_count,
    SUM(amount) as total_amount,
    AVG(amount) as avg_amount,
    MIN(amount) as min_amount,
    MAX(amount) as max_amount
FROM payments;

-- 3. 查看最新的10条费用记录
SELECT '=== 最新的10条费用记录 ===' as info;
SELECT
    payment_id,
    user_id,
    username,
    category,
    amount,
    status,
    due_date,
    created_at
FROM payments
ORDER BY created_at DESC
LIMIT 10;

-- 4. 按类别统计
SELECT '=== 按类别统计 ===' as info;
SELECT
    category,
    COUNT(*) as count,
    SUM(amount) as total_amount,
    AVG(amount) as avg_amount
FROM payments
GROUP BY category
ORDER BY count DESC;

-- 5. 检查是否有逾期费用
SELECT '=== 逾期费用检查 ===' as info;
SELECT
    payment_id,
    user_id,
    username,
    amount,
    due_date,
    DATEDIFF(CURDATE(), due_date) as overdue_days
FROM payments
WHERE status = 'pending' AND due_date < CURDATE()
ORDER BY due_date ASC
LIMIT 5;
