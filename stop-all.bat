@echo off
chcp 65001 >nul
title 图书借阅交流小程序 - 停止全部服务

echo ========================================
echo   正在停止所有服务...
echo ========================================

REM 按端口停止进程
for %%p in (8080 8081 8082 8083 8084) do (
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr :%%p ^| findstr LISTENING') do (
        echo 停止端口 %%p (PID: %%a)
        taskkill /PID %%a /F >nul 2>&1
    )
)

echo.
echo 全部服务已停止！
pause
