$ErrorActionPreference = 'Stop'

$projectRoot = Resolve-Path (Join-Path $PSScriptRoot '..')
$adbPath = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'

Push-Location $projectRoot
try {
    if (-not (Test-Path $adbPath)) {
        throw "adb 未找到，请确认 Android SDK 已安装并位于 $env:LOCALAPPDATA\Android\Sdk"
    }

    $connected = & $adbPath devices | Select-String 'device$'
    if (-not $connected) {
        throw "未检测到可用设备或模拟器，请先连接真机或启动 AVD。"
    }

    & .\gradlew.bat installDebug
    & $adbPath shell am start -n com.xuehai.app/.SplashActivity | Out-Host
} finally {
    Pop-Location
}

