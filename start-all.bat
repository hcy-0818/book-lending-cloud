@echo off
chcp 65001 >nul
title 图书借阅交流小程序 - 启动全部服务

echo ========================================
echo   图书借阅交流小程序 - 服务启动脚本
echo ========================================
echo.

REM 检查 Nacos 是否运行
echo [1/7] 检查 Nacos 服务...
curl -s http://localhost:8848/nacos >nul 2>&1
if errorlevel 1 (
    echo [警告] Nacos 未启动，请先启动 Nacos！
    echo 启动命令: cd nacos\bin ^&^& startup.cmd -m standalone
    pause
    exit /b
)
echo [OK] Nacos 运行中 (端口: 8848)

REM 检查 MySQL
echo.
echo [2/7] 检查 MySQL 服务...
mysqladmin -u root -p123456 ping >nul 2>&1
if errorlevel 1 (
    echo [警告] MySQL 未连接，请确保 MySQL 已启动！
    echo 数据库: book_lend, 用户: root, 密码: 123456
    pause
    exit /b
)
echo [OK] MySQL 运行中

REM 检查 Redis
echo.
echo [3/7] 检查 Redis 服务...
redis-cli ping >nul 2>&1
if errorlevel 1 (
    echo [警告] Redis 未连接 (端口: 6379)
    echo 请启动 Redis 后重试
    pause
    exit /b
)
echo [OK] Redis 运行中

REM 初始化数据库
echo.
echo [4/7] 初始化数据库...
mysql -u root -p123456 < sql\init.sql 2>nul
echo [OK] 数据库初始化完成

REM 启动微服务
echo.
echo [5/7] 启动用户服务 (端口: 8081)...
start "book-user-service" cmd /c "cd book-service-user && mvn spring-boot:run -q"
echo      等待用户服务启动...

REM 等待服务注册
timeout /t 8 /nobreak >nul

echo [6/7] 启动书籍服务 (端口: 8082)...
start "book-book-service" cmd /c "cd book-service-book && mvn spring-boot:run -q"

echo      启动借阅服务 (端口: 8083)...
start "book-borrow-service" cmd /c "cd book-service-borrow && mvn spring-boot:run -q"

echo      启动讨论服务 (端口: 8084)...
start "book-discuss-service" cmd /c "cd book-service-discuss && mvn spring-boot:run -q"

timeout /t 5 /nobreak >nul

echo [7/7] 启动 API 网关 (端口: 8080)...
start "book-gateway" cmd /c "cd book-gateway && mvn spring-boot:run -q"

echo.
echo ========================================
echo   全部服务启动完成！
echo ========================================
echo.
echo   服务列表:
echo   - API 网关:    http://localhost:8080
echo   - 用户服务:    http://localhost:8081
echo   - 书籍服务:    http://localhost:8082
echo   - 借阅服务:    http://localhost:8083
echo   - 讨论服务:    http://localhost:8084
echo   - Nacos 控制台: http://localhost:8848/nacos
echo.
echo   管理员账号: admin / admin123
echo.
pause
