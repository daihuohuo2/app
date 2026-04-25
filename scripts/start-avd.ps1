param(
    [string]$Name
)

$ErrorActionPreference = 'Stop'

$sdkRoot = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$emulatorPath = Join-Path $sdkRoot 'emulator\emulator.exe'

if (-not (Test-Path $emulatorPath)) {
    throw "未找到 emulator.exe，请确认 Android Emulator 已安装：$emulatorPath"
}

$avds = & $emulatorPath -list-avds
if (-not $avds) {
    throw '当前没有可用的 AVD，请先在 Android Studio Device Manager 中创建模拟器。'
}

if (-not $Name) {
    $Name = $avds[0]
}

Write-Host "正在启动 AVD: $Name"
& $emulatorPath -avd $Name