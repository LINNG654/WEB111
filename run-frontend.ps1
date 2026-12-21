# 启动前端 Vite 开发服务器（默认端口 5173）
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$frontendDir = Join-Path $root 'frontend'

if (-not (Test-Path (Join-Path $frontendDir 'package.json'))) {
    Write-Host '[错误] 未找到 frontend/package.json，请在项目根目录执行脚本。' -ForegroundColor Red
    exit 1
}

$npm = Get-Command npm.cmd -ErrorAction SilentlyContinue
if (-not $npm) {
    $npm = Get-Command npm -ErrorAction SilentlyContinue
}
if (-not $npm) {
    Write-Host '[错误] 未检测到 npm，请先安装 Node.js 并将其加入 PATH。' -ForegroundColor Red
    exit 1
}

Set-Location $frontendDir
if (-not (Test-Path (Join-Path $frontendDir 'node_modules'))) {
    Write-Host '未检测到 node_modules，正在执行 npm install ...' -ForegroundColor Yellow
    & $npm.Source install
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }
}

Write-Host '正在启动前端服务：http://localhost:5173' -ForegroundColor Cyan
& $npm.Source run dev
