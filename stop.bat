@echo off
chcp 65001 >nul
title 停止全部服务
echo ========================================
echo   正在停止所有微服务...
echo ========================================
for %%p in (8080 8081 8082 8083 8084) do (
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr :%%p ^| findstr LISTENING') do (
        echo   停止端口 %%p (PID: %%a)
        taskkill /PID %%a /F >nul 2>&1
    )
)
echo.
echo 全部微服务已停止！
echo.
echo 如需停止 Nacos 和 Redis，请手动关闭对应窗口。
pause
