# 初始化用户数据的PowerShell脚本
Write-Host "正在初始化用户数据..." -ForegroundColor Green

# 检查MySQL是否运行
try {
    $mysqlProcess = Get-Process -Name "mysqld" -ErrorAction SilentlyContinue
    if ($mysqlProcess) {
        Write-Host "MySQL服务正在运行" -ForegroundColor Green
    } else {
        Write-Host "MySQL服务未运行，请先启动MySQL" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "无法检查MySQL进程状态" -ForegroundColor Yellow
}

# 运行SQL初始化脚本
Write-Host "执行用户数据初始化脚本..." -ForegroundColor Yellow
try {
    # 尝试使用mysql命令行工具
    $mysqlPath = Get-Command mysql -ErrorAction SilentlyContinue
    if ($mysqlPath) {
        mysql -u root -p123456 -e "source init_users_data.sql" 2>&1
        Write-Host "用户数据初始化完成" -ForegroundColor Green
    } else {
        Write-Host "MySQL命令行工具未找到，请手动执行以下SQL脚本:" -ForegroundColor Yellow
        Write-Host "文件路径: $PWD\init_users_data.sql" -ForegroundColor Cyan
        Write-Host "或者将MySQL添加到系统PATH中" -ForegroundColor Yellow
    }
} catch {
    Write-Host "执行SQL脚本失败: $_" -ForegroundColor Red
}

Write-Host "初始化脚本执行完成" -ForegroundColor Green
Write-Host "请检查数据库中的用户数据" -ForegroundColor Cyan
