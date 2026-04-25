$ErrorActionPreference = 'Stop'

$adbPath = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
if (-not (Test-Path $adbPath)) {
    throw "adb 未找到，请确认 Android SDK 已安装并位于 $env:LOCALAPPDATA\Android\Sdk"
}

& $adbPath logcat | Select-String 'AndroidRuntime|com.xuehai.app|System.err'
