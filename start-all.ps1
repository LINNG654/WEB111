# 一键在新窗口中启动后端与前端
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$backendScript = Join-Path $root 'run-backend.ps1'
$frontendScript = Join-Path $root 'run-frontend.ps1'

foreach ($script in @($backendScript, $frontendScript)) {
    if (-not (Test-Path $script)) {
        Write-Host "[错误] 缺少启动脚本：$script" -ForegroundColor Red
        exit 1
    }
}

Write-Host '正在新窗口中启动后端服务 ...' -ForegroundColor Cyan
Start-Process -FilePath 'powershell.exe' -ArgumentList @('-NoExit', '-ExecutionPolicy', 'Bypass', '-File', "`"$backendScript`"")
Start-Sleep -Seconds 2

Write-Host '正在新窗口中启动前端服务 ...' -ForegroundColor Cyan
Start-Process -FilePath 'powershell.exe' -ArgumentList @('-NoExit', '-ExecutionPolicy', 'Bypass', '-File', "`"$frontendScript`"")

Write-Host ''
Write-Host '启动完成，请稍候片刻后在浏览器访问：' -ForegroundColor Green
Write-Host '  前端地址：http://localhost:5173' -ForegroundColor Green
Write-Host '  后端地址：http://localhost:8080' -ForegroundColor Green
Write-Host '如需停止服务，请执行：.\stop-all.ps1' -ForegroundColor Yellow
