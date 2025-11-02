# 社区管理系统数据库初始化脚本
# 使用方法: .\setup_database.ps1

param(
    [string]$MySqlHost = "localhost",
    [string]$MySqlPort = "3306",
    [string]$MySqlUser = "root",
    [string]$MySqlPassword = "123456",
    [string]$DatabaseName = "community_environment"
)

Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "  社区管理系统数据库初始化工具" -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

# 检查MySQL是否安装
Write-Host "1. 检查MySQL服务..." -ForegroundColor Yellow
try {
    $mysqlService = Get-Service -Name "*mysql*" -ErrorAction Stop
    if ($mysqlService.Status -ne "Running") {
        Write-Host "启动MySQL服务..." -ForegroundColor Yellow
        Start-Service $mysqlService.Name
        Start-Sleep -Seconds 3
    }
    Write-Host "✓ MySQL服务正在运行" -ForegroundColor Green
} catch {
    Write-Host "✗ 未找到MySQL服务，请确保MySQL已正确安装" -ForegroundColor Red
    Write-Host "  下载地址: https://dev.mysql.com/downloads/mysql/" -ForegroundColor Yellow
    exit 1
}

# 检查数据库脚本文件是否存在
$scriptPath = Join-Path $PSScriptRoot "complete_database_schema.sql"
if (-not (Test-Path $scriptPath)) {
    Write-Host "✗ 数据库脚本文件不存在: $scriptPath" -ForegroundColor Red
    exit 1
}

Write-Host "2. 连接数据库..." -ForegroundColor Yellow

# 测试数据库连接
$testConnection = mysql -h $MySqlHost -P $MySqlPort -u $MySqlUser -p$MySqlPassword -e "SELECT 1;" 2>$null
if ($LASTEXITCODE -ne 0) {
    Write-Host "✗ 数据库连接失败，请检查连接参数" -ForegroundColor Red
    Write-Host "  主机: $MySqlHost" -ForegroundColor Yellow
    Write-Host "  端口: $MySqlPort" -ForegroundColor Yellow
    Write-Host "  用户: $MySqlUser" -ForegroundColor Yellow
    Write-Host "  数据库: $DatabaseName" -ForegroundColor Yellow
    exit 1
}

Write-Host "✓ 数据库连接成功" -ForegroundColor Green

Write-Host "3. 执行数据库脚本..." -ForegroundColor Yellow
Write-Host "  脚本文件: $scriptPath" -ForegroundColor Gray

try {
    # 执行数据库脚本
    $result = mysql -h $MySqlHost -P $MySqlPort -u $MySqlUser -p$MySqlPassword < $scriptPath

    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ 数据库脚本执行成功" -ForegroundColor Green
    } else {
        Write-Host "✗ 数据库脚本执行失败" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "✗ 执行数据库脚本时出错: $_" -ForegroundColor Red
    exit 1
}

Write-Host "4. 验证数据库创建..." -ForegroundColor Yellow

# 验证数据库和表是否创建成功
$verificationQuery = @"
USE $DatabaseName;
SELECT '数据库验证' as check_type, '$DatabaseName' as database_name, COUNT(*) as tables_count
FROM information_schema.tables
WHERE table_schema = '$DatabaseName';

SELECT '用户表' as table_name, COUNT(*) as records_count FROM users
UNION ALL
SELECT '费用表' as table_name, COUNT(*) as records_count FROM payments
UNION ALL
SELECT '活动表' as table_name, COUNT(*) as records_count FROM community_activity
UNION ALL
SELECT '问题反馈表' as table_name, COUNT(*) as records_count FROM problem_feedback
UNION ALL
SELECT '维修反馈表' as table_name, COUNT(*) as records_count FROM repair_feedback
UNION ALL
SELECT '审计日志表' as table_name, COUNT(*) as records_count FROM audit_log;
"@

Write-Host "  数据库验证结果:" -ForegroundColor Cyan
mysql -h $MySqlHost -P $MySqlPort -u $MySqlUser -p$MySqlPassword -e $verificationQuery

Write-Host ""
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "  数据库初始化完成！" -ForegroundColor Green
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "📊 数据库信息:" -ForegroundColor Cyan
Write-Host "  数据库名: $DatabaseName" -ForegroundColor White
Write-Host "  主机地址: $MySqlHost:$MySqlPort" -ForegroundColor White
Write-Host "  管理员账号: admin / 123456" -ForegroundColor White
Write-Host ""
Write-Host "🚀 下一步操作:" -ForegroundColor Yellow
Write-Host "  1. 启动后端服务: java -jar target/big-event-0.0.1-SNAPSHOT.jar" -ForegroundColor White
Write-Host "  2. 启动前端服务: cd Ask_woods_admin && npm run dev" -ForegroundColor White
Write-Host "  3. 访问系统: http://localhost:5173" -ForegroundColor White
Write-Host ""
Write-Host "📝 测试账号:" -ForegroundColor Cyan
Write-Host "  管理员: admin / 123456" -ForegroundColor White
Write-Host "  测试用户: zhangsan / 123456" -ForegroundColor White
Write-Host "  测试用户: lisi / 123456" -ForegroundColor White
Write-Host ""
Write-Host "✅ 所有操作完成！" -ForegroundColor Green
