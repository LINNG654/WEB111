# 启动后端 Spring Boot 服务（默认端口 8080）
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$backendDir = Join-Path $root 'backend'

if (-not (Test-Path (Join-Path $backendDir 'pom.xml'))) {
    Write-Host '[错误] 未找到 backend/pom.xml，请在项目根目录执行脚本。' -ForegroundColor Red
    exit 1
}

$maven = Get-Command mvn.cmd -ErrorAction SilentlyContinue
if (-not $maven) {
    $maven = Get-Command mvn -ErrorAction SilentlyContinue
}
if (-not $maven) {
    Write-Host '[错误] 未检测到 Maven，请先安装 Maven 并将其加入 PATH。' -ForegroundColor Red
    exit 1
}

Set-Location $backendDir
Write-Host '正在启动后端服务：http://localhost:8080' -ForegroundColor Cyan
& $maven.Source spring-boot:run
