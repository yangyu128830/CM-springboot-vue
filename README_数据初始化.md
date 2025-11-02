# 费用管理页面数据初始化指南

## 问题说明
费用管理页面没有数据显示可能是由于以下原因：
1. 数据库中没有费用数据
2. 后端服务没有运行
3. API请求失败

## 解决方案

### 方法一：完整后端环境设置（推荐用于生产环境）

#### 1. 安装和配置MySQL
确保MySQL服务正在运行，连接信息：
- 主机：localhost
- 端口：3306
- 用户名：root
- 密码：123456
- 数据库：community_environment

#### 2. 初始化数据库和数据
运行PowerShell脚本：
```powershell
cd C:\Users\ysy13\Desktop\work\代码\Ask_woods_backend
.\init_data.ps1
```

此脚本会：
- 检查MySQL服务状态
- 创建数据库（如果不存在）
- 执行用户数据初始化
- 执行费用数据初始化
- 验证数据导入结果

#### 3. 启动后端服务
```bash
# 确保Java环境已安装
java -jar target/big-event-0.0.1-SNAPSHOT.jar
```

#### 4. 启动前端服务
```bash
cd C:\Users\ysy13\Desktop\work\代码\Ask_woods_admin
npm run dev
```

### 方法二：使用模拟数据（快速测试）

当前前端代码已经集成了模拟数据功能：
- 当API请求失败时，自动显示模拟数据
- 当API返回空数据时，也会显示模拟数据
- 模拟数据包含8条不同状态的费用记录

这样您可以立即看到页面的完整功能，无需配置完整的后端环境。

## 数据结构说明

### 用户表 (users)
```sql
CREATE TABLE users (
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
);
```

### 费用表 (payments)
```sql
CREATE TABLE payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_id VARCHAR(64) UNIQUE NOT NULL,
    user_id VARCHAR(64) NOT NULL,
    username VARCHAR(50),
    category VARCHAR(50) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    due_date DATE,
    payment_date TIMESTAMP NULL,
    description TEXT,
    payment_method VARCHAR(50),
    invoice_number VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

## 测试数据

模拟数据包含以下费用记录：
1. 张三 - 水费 ¥85.50 (待缴费)
2. 李四 - 电费 ¥156.80 (已缴费)
3. 王五 - 物业费 ¥1200.00 (待缴费)
4. 张三 - 燃气费 ¥98.60 (逾期)
5. 赵六 - 停车费 ¥300.00 (已缴费)
6. 李四 - 水费 ¥92.30 (待缴费)
7. 孙七 - 电费 ¥145.20 (待缴费)
8. 王五 - 其他费用 ¥50.00 (已缴费)

## API端点

- `GET /api/admin/payments` - 获取所有费用记录
- `GET /api/admin/payments/statistics` - 获取费用统计数据
- `POST /api/admin/payments` - 创建新费用记录
- `PUT /api/admin/payments/{id}` - 更新费用记录
- `DELETE /api/admin/payments/{id}` - 删除费用记录

## 注意事项

1. 管理员权限：所有API端点都需要管理员权限
2. 认证：前端会自动发送Bearer token进行认证
3. 数据验证：金额、日期等字段有格式验证
4. 错误处理：API失败时会显示友好的错误提示

## 快速开始

如果您想立即看到页面效果：
1. 启动前端服务：`npm run dev`
2. 访问 http://localhost:5183
3. 页面会自动显示模拟数据，无需后端服务

如果您想设置完整环境，请按照方法一的步骤操作。
