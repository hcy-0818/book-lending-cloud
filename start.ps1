# Book Lending Cloud - Start All Services
# Run: right click -> "Run with PowerShell" or: powershell -File start.ps1

$ErrorActionPreference = "Stop"

$NacosDir   = "E:\claude\code\项目\demo6-cloud\nacos\bin"
$RedisExe   = "D:\huanjingpeizhi\Redis\redis-server.exe"
$RedisCli   = "D:\huanjingpeizhi\Redis\redis-cli.exe"
$MysqlBin   = "C:\Program Files\MySQL\MySQL Server 8.0\bin"
$ProjectDir = "E:\claude\code\项目\book-lending-cloud"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  Book Lending Cloud - Start All Services" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# ── 1. Nacos ──
Write-Host "[1/5] Nacos ... " -NoNewline
try {
    $null = Invoke-WebRequest -Uri http://localhost:8848/nacos -TimeoutSec 3 -UseBasicParsing
    Write-Host "already running" -ForegroundColor Green
} catch {
    Write-Host "starting (wait 20s)..." -ForegroundColor Yellow
    $startScript = Join-Path $NacosDir "startup.cmd"
    Start-Process -FilePath "cmd.exe" -ArgumentList "/c", $startScript, "-m", "standalone" -WorkingDirectory $NacosDir -WindowStyle Minimized
    Start-Sleep -Seconds 20
}

# ── 2. Redis ──
Write-Host "[2/5] Redis ... " -NoNewline
try {
    & $RedisCli ping 2>$null | Out-Null
    Write-Host "already running" -ForegroundColor Green
} catch {
    Write-Host "starting..." -ForegroundColor Yellow
    Start-Process -FilePath $RedisExe -WindowStyle Minimized
    Start-Sleep -Seconds 3
}

# ── 3. MySQL ──
Write-Host "[3/5] MySQL ... " -NoNewline
$mysqlAdmin = Join-Path $MysqlBin "mysqladmin.exe"
try {
    & $mysqlAdmin -u root -p123456 ping 2>$null | Out-Null
    Write-Host "running" -ForegroundColor Green
} catch {
    Write-Host "NOT RUNNING! Run: net start MySQL80" -ForegroundColor Red
    pause
    exit 1
}

# ── 4. Init DB ──
Write-Host "[4/5] Init Database ... " -NoNewline
$mysqlExe = Join-Path $MysqlBin "mysql.exe"
$sqlFile = Join-Path $ProjectDir "sql\init.sql"
Get-Content $sqlFile -Encoding UTF8 | & $mysqlExe -u root -p123456 --default-character-set=utf8mb4 2>$null
Write-Host "done" -ForegroundColor Green

# ── 5. Start JARs ──
Write-Host "[5/5] Starting Microservices ..." -ForegroundColor Yellow

$jars = @(
    @{Name="Gateway-8080"; Path="book-gateway\target\book-gateway-1.0.0-SNAPSHOT.jar"},
    @{Name="User-8081";    Path="book-service-user\target\book-service-user-1.0.0-SNAPSHOT.jar"},
    @{Name="Book-8082";    Path="book-service-book\target\book-service-book-1.0.0-SNAPSHOT.jar"},
    @{Name="Borrow-8083";  Path="book-service-borrow\target\book-service-borrow-1.0.0-SNAPSHOT.jar"},
    @{Name="Discuss-8084"; Path="book-service-discuss\target\book-service-discuss-1.0.0-SNAPSHOT.jar"}
)

foreach ($jar in $jars) {
    $fullPath = Join-Path $ProjectDir $jar.Path
    if (Test-Path $fullPath) {
        Write-Host "  Starting $($jar.Name)..." -ForegroundColor Green
        Start-Process -FilePath "java" -ArgumentList "-jar", $fullPath -WindowStyle Minimized
        Start-Sleep -Seconds 2
    } else {
        Write-Host "  MISSING: $fullPath" -ForegroundColor Red
        Write-Host "  Run first: cd $ProjectDir && mvnw.cmd clean package -DskipTests" -ForegroundColor Yellow
        pause
        exit 1
    }
}

Start-Sleep -Seconds 10

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  All services started!" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "  Gateway : http://localhost:8080"
Write-Host "  Admin UI: http://localhost:3002"
Write-Host "  Nacos   : http://localhost:8848/nacos"
Write-Host ""
Write-Host "  Admin login: admin / admin123"
Write-Host ""

pause
