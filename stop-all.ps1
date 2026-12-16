# 景区游客量智慧管理系统 - 停止服务
# 精准结束占用 8080(后端) 与 5173(前端) 的进程
function Stop-Port($port, $name) {
    $conns = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    if (-not $conns) {
        Write-Host "端口 $port ($name) 未在监听。" -ForegroundColor DarkGray
        return
    }
    $pids = $conns | Select-Object -ExpandProperty OwningProcess -Unique
    foreach ($procId in $pids) {
        try {
            $p = Get-Process -Id $procId -ErrorAction Stop
            Write-Host "结束 $name 进程 PID=$procId ($($p.ProcessName))" -ForegroundColor Yellow
            Stop-Process -Id $procId -Force
        } catch {
            Write-Host "无法结束 PID=$procId : $($_.Exception.Message)" -ForegroundColor Red
        }
    }
}

Stop-Port 8080 '后端'
Stop-Port 5173 '前端'
Write-Host "完成。" -ForegroundColor Green
