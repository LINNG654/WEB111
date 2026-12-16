# 启动后端（由 start-all.ps1 调用，也可单独运行）
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$mvn = Join-Path $root '.tools\apache-maven-3.9.9\bin\mvn.cmd'
$settings = Join-Path $root '.tools\settings.xml'
$env:MAVEN_OPTS = '-Dfile.encoding=UTF-8'
Write-Host "启动后端 http://127.0.0.1:8080 ..." -ForegroundColor Cyan
Set-Location -LiteralPath (Join-Path $root 'backend')
& $mvn -s $settings spring-boot:run
