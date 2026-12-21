# 一键停止占用 8080 / 5173 端口的后端与前端服务
$ports = @(8080, 5173)
$stopped = 0

foreach ($port in $ports) {
    $connections = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    if (-not $connections) {
        Write-Host "端口 $port 当前未被占用。" -ForegroundColor DarkGray
        continue
    }

    $processIds = $connections | Select-Object -ExpandProperty OwningProcess -Unique
    foreach ($processId in $processIds) {
        $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
        if ($process) {
            Write-Host "正在停止端口 $port 对应的进程：$($process.ProcessName) (PID=$processId)" -ForegroundColor Yellow
            Stop-Process -Id $processId -Force
            $stopped++
        }
    }
}

if ($stopped -gt 0) {
    Write-Host "已停止 $stopped 个进程。" -ForegroundColor Green
} else {
    Write-Host '没有需要停止的服务。' -ForegroundColor Green
}
