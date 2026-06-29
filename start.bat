@echo off
title Book Lending Cloud

set PROJ=%~dp0

echo ============================================
echo   Book Lending Cloud - Start All
echo ============================================

echo [1/3] Nacos ...
curl -s http://localhost:8848/nacos >nul 2>&1
if not errorlevel 1 (
    echo        Already running
) else (
    echo        Starting, wait 20 seconds ...
    start "Nacos" /MIN cmd /c "cd /d %PROJ%..\..\demo6-cloud\nacos\bin && startup.cmd -m standalone"
    timeout /t 20 /nobreak >nul
)

echo [2/3] Redis ...
"D:\huanjingpeizhi\Redis\redis-cli.exe" ping >nul 2>&1
if not errorlevel 1 (
    echo        Already running
) else (
    echo        Starting ...
    start "Redis" /MIN "D:\huanjingpeizhi\Redis\redis-server.exe"
    timeout /t 3 /nobreak >nul
)

echo [3/3] Starting services ...

start "Gateway-8080"  java -jar "%PROJ%book-gateway\target\book-gateway-1.0.0-SNAPSHOT.jar"
start "User-8081"     java -jar "%PROJ%book-service-user\target\book-service-user-1.0.0-SNAPSHOT.jar"
start "Book-8082"     java -jar "%PROJ%book-service-book\target\book-service-book-1.0.0-SNAPSHOT.jar"
start "Borrow-8083"   java -jar "%PROJ%book-service-borrow\target\book-service-borrow-1.0.0-SNAPSHOT.jar"
start "Discuss-8084"  java -jar "%PROJ%book-service-discuss\target\book-service-discuss-1.0.0-SNAPSHOT.jar"

timeout /t 15 /nobreak >nul

echo.
echo ============================================
echo   Done!
echo ============================================
echo   Gateway : http://localhost:8080
echo   Admin UI: http://localhost:3002
echo   Nacos   : http://localhost:8848/nacos
echo   Login   : admin / admin123
echo ============================================
pause
