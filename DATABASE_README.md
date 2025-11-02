# 社区管理系统数据库文档

## 📋 概述

本数据库基于社区管理系统的实际功能需求设计，包含完整的用户管理、费用管理、活动管理、问题反馈和维修管理等核心功能模块。

## 🗂️ 数据库文件说明

### 1. `complete_database_schema.sql`
完整的数据库结构和初始化数据脚本，包含：
- ✅ 数据库创建
- ✅ 所有表结构定义
- ✅ 索引优化
- ✅ 测试数据插入
- ✅ 视图定义
- ✅ 存储过程
- ✅ 触发器
- ✅ 约束和权限设置

### 2. `setup_database.ps1`
PowerShell自动化脚本，用于一键初始化数据库：
- ✅ 自动检测MySQL服务
- ✅ 数据库连接测试
- ✅ 脚本执行和验证
- ✅ 详细的状态反馈

## 🏗️ 数据库结构

### 核心数据表

#### 1. 用户表 (`users`)
```sql
用户基本信息管理
- user_id: 用户唯一标识
- username: 用户名（唯一）
- password: 密码（MD5加密）
- nickname: 昵称
- phone: 手机号
- email: 邮箱
- sex: 性别
- avatar: 头像URL
- is_super_admin: 是否超级管理员
```

#### 2. 费用表 (`payments`)
```sql
社区费用管理
- payment_id: 费用编号（唯一）
- user_id: 用户ID
- username: 用户名
- address_unit/building/floor/room: 结构化地址
- category: 费用类型（水费、电费、燃气费等）
- amount: 费用金额
- status: 支付状态
- due_date: 应缴日期
- payment_date: 实际缴费日期
- payment_method: 支付方式
- description: 费用说明
```

#### 3. 活动表 (`community_activity`)
```sql
社区活动管理
- activity_id: 活动编号
- title: 活动标题
- description: 活动描述
- category: 活动类型
- start_date/end_date: 活动日期
- location: 活动地点
- max_participants: 最大参与人数
- status: 活动状态
```

#### 4. 问题反馈表 (`problem_feedback`)
```sql
居民问题反馈
- feedback_id: 反馈编号
- title: 问题标题
- description: 问题描述
- category: 问题类型
- priority: 优先级
- status: 处理状态
- location: 问题地点
```

#### 5. 维修反馈表 (`repair_feedback`)
```sql
设备维修管理
- feedback_id: 维修编号
- title: 维修标题
- category: 维修类型
- estimated_cost: 预估费用
- actual_cost: 实际费用
- status: 维修状态
```

#### 6. 审计日志表 (`audit_log`)
```sql
系统操作日志
- operator_id: 操作者ID
- action: 操作类型
- target_type: 目标类型
- target_id: 目标ID
- detail: 操作详情
- created_at: 操作时间
```

## 🚀 快速开始

### 方法一：一键初始化（推荐）

1. **确保MySQL已安装并运行**
   ```bash
   # 检查MySQL服务状态
   sudo systemctl status mysql
   ```

2. **运行初始化脚本**
   ```powershell
   # Windows PowerShell
   .\setup_database.ps1

   # 或者指定自定义参数
   .\setup_database.ps1 -MySqlHost "192.168.1.100" -MySqlPort "3307" -MySqlUser "admin" -MySqlPassword "password"
   ```

3. **验证安装**
   脚本会自动验证数据库创建是否成功，并显示统计信息。

### 方法二：手动执行

1. **创建数据库**
   ```sql
   CREATE DATABASE community_environment
       CHARACTER SET utf8mb4
       COLLATE utf8mb4_0900_ai_ci;
   ```

2. **执行SQL脚本**
   ```bash
   mysql -u root -p < complete_database_schema.sql
   ```

## 📊 数据统计视图

### 费用统计视图 (`payment_statistics`)
```sql
-- 查看各类费用的统计信息
SELECT * FROM payment_statistics;
```

### 用户费用汇总视图 (`user_payment_summary`)
```sql
-- 查看每个用户的费用汇总
SELECT * FROM user_payment_summary;
```

## 🔧 存储过程

### 生成编号存储过程
- `generate_payment_id()`: 生成费用编号
- `generate_activity_id()`: 生成活动编号
- `generate_feedback_id()`: 生成反馈编号

### 使用示例
```sql
-- 生成新的费用编号
CALL generate_payment_id(@new_id);
SELECT @new_id;
```

## ⚡ 触发器

### 自动更新触发器
- `payment_update_audit`: 费用状态变更时自动记录审计日志
- `activity_participant_count_update`: 活动报名时自动更新参与人数

## 🔒 安全和权限

### 推荐的用户权限设置
```sql
-- 创建应用专用用户
CREATE USER 'community_app'@'localhost' IDENTIFIED BY 'your_secure_password';

-- 授予必要权限
GRANT SELECT, INSERT, UPDATE, DELETE ON community_environment.* TO 'community_app'@'localhost';

-- 刷新权限
FLUSH PRIVILEGES;
```

### 数据备份建议
```bash
# 每日备份
mysqldump -u root -p community_environment > backup_$(date +%Y%m%d).sql

# 定时备份脚本
crontab -e
# 添加：0 2 * * * /path/to/backup.sh
```

## 📈 性能优化

### 索引策略
- ✅ 主键索引：所有表的主键
- ✅ 唯一索引：用户名、费用编号等唯一字段
- ✅ 复合索引：用户+状态、类别+状态等常用查询组合
- ✅ 时间索引：创建时间、缴费日期等时间字段

### 查询优化建议
```sql
-- 使用索引的查询示例
SELECT * FROM payments
WHERE user_id = 'user001' AND status = 'pending'
ORDER BY created_at DESC;

-- 统计查询优化
SELECT
    DATE(created_at) as date,
    COUNT(*) as count,
    SUM(amount) as total
FROM payments
WHERE created_at >= '2024-01-01'
GROUP BY DATE(created_at);
```

## 🧪 测试数据

### 默认管理员账号
- **用户名**: admin
- **密码**: 123456 (MD5: e10adc3949ba59abbe56e057f20f883e)
- **权限**: 超级管理员

### 测试用户账号
- **张三**: zhangsan / 123456
- **李四**: lisi / 123456
- **王五**: wangwu / 123456
- **赵六**: zhaoliu / 123456
- **孙七**: sunqi / 123456

## 🔍 故障排除

### 常见问题

#### 1. MySQL连接失败
```bash
# 检查MySQL服务状态
sudo systemctl status mysql

# 重启MySQL服务
sudo systemctl restart mysql

# 检查端口占用
netstat -tulpn | grep :3306
```

#### 2. 字符集问题
```sql
-- 检查数据库字符集
SHOW VARIABLES LIKE 'character_set%';

-- 修改字符集
ALTER DATABASE community_environment CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

#### 3. 权限问题
```sql
-- 检查用户权限
SHOW GRANTS FOR 'community_app'@'localhost';

-- 重新授权
GRANT ALL PRIVILEGES ON community_environment.* TO 'community_app'@'localhost';
```

## 📚 表关系图

```
users (用户表)
├── 1:N ── payments (费用表)
├── 1:N ── activity_participants (活动参与)
├── 1:N ── problem_feedback (问题反馈)
└── 1:N ── repair_feedback (维修反馈)

community_activity (活动表)
└── 1:N ── activity_participants (活动参与)

audit_log (审计日志)
└── 记录所有重要操作
```

## 🎯 扩展建议

### 未来功能扩展
1. **消息通知表**: 存储系统通知和用户消息
2. **文件附件表**: 存储上传的文件和图片
3. **投票表**: 社区投票功能
4. **公告表**: 社区公告管理
5. **访客记录表**: 访客管理系统

### 数据迁移
当需要升级数据库结构时：
```sql
-- 创建新版本表
-- 迁移数据
-- 更新索引
-- 删除旧表
-- 重命名新表
```

## 📞 技术支持

如遇数据库相关问题，请：
1. 查看MySQL错误日志：`/var/log/mysql/error.log`
2. 检查数据库连接配置
3. 验证SQL语法是否正确
4. 确认用户权限设置

---

**最后更新**: 2024年9月
**数据库版本**: MySQL 8.0+
**字符集**: UTF8MB4
