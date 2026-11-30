# 打包插件：检查输入 → 调 build_plugin.py → 打印产物信息
# 用法: pwsh -File build.ps1
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path

if (-not (Test-Path "$root\plugin\lib\zh.262.jar")) {
    throw "缺少构建输入：plugin\lib\zh.262.jar"
}

python "$root\build_plugin.py"
if ($LASTEXITCODE -ne 0) { throw "打包失败，退出码 $LASTEXITCODE" }

Get-ChildItem "$root\dist" | Select-Object Name, Length, LastWriteTime
