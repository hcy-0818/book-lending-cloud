# Book Lending Cloud - Stop All Services
Write-Host "Stopping all microservices..." -ForegroundColor Yellow

$ports = @(8080, 8081, 8082, 8083, 8084)

foreach ($port in $ports) {
    $conn = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($conn) {
        $pid = $conn.OwningProcess
        Write-Host "  Stopping port $port (PID: $pid)" -ForegroundColor Red
        Stop-Process -Id $pid -Force -ErrorAction SilentlyContinue
    }
}

Write-Host "All stopped." -ForegroundColor Green
Write-Host "(Nacos and Redis need to be closed manually)" -ForegroundColor Yellow
