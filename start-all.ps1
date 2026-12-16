# 景区游客量智慧管理系统 - 一键启动（后端 8080 + 前端 5173）
$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$psExe = (Get-Process -Id $PID).Path   # 当前 PowerShell 宿主（pwsh.exe 或 powershell.exe）

if (-not (Test-Path (Join-Path $root '.tools\apache-maven-3.9.9\bin\mvn.cmd'))) {
    Write-Host "未找到内置 Maven，请确认 .tools 目录完整。" -ForegroundColor Red
    exit 1
}

Write-Host "==> 启动后端 (http://127.0.0.1:8080) ..." -ForegroundColor Cyan
Start-Process -FilePath $psExe -ArgumentList @('-NoExit', '-ExecutionPolicy', 'Bypass', '-File', "`"$(Join-Path $root 'run-backend.ps1')`"")

Start-Sleep -Seconds 2

Write-Host "==> 启动前端 (http://127.0.0.1:5173) ..." -ForegroundColor Cyan
Start-Process -FilePath $psExe -ArgumentList @('-NoExit', '-ExecutionPolicy', 'Bypass', '-File', "`"$(Join-Path $root 'run-frontend.ps1')`"")

Write-Host ""
Write-Host "后端启动约需 20-40 秒（首次依赖下载更久）。" -ForegroundColor Green
Write-Host "就绪后浏览器访问: http://127.0.0.1:5173" -ForegroundColor Green
Write-Host "演示账号: admin / admin123 (管理员)    tourist / tourist123 (游客)" -ForegroundColor Green
