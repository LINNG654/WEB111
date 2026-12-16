# 启动前端（由 start-all.ps1 调用，也可单独运行）
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location -LiteralPath (Join-Path $root 'frontend')
if (-not (Test-Path '.\node_modules')) {
    Write-Host "首次运行，安装前端依赖..." -ForegroundColor Yellow
    npm install
}
Write-Host "启动前端 http://127.0.0.1:5173 ..." -ForegroundColor Cyan
npm run dev
