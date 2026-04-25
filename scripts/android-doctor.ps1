$ErrorActionPreference = 'Stop'

$projectRoot = Resolve-Path (Join-Path $PSScriptRoot '..')
$localProperties = Join-Path $projectRoot 'local.properties'
$gradleWrapper = Join-Path $projectRoot 'gradlew.bat'
$sdkDir = $null

Write-Host '== 学海奇谭 Android 环境检查 ==' -ForegroundColor Cyan

if (-not (Test-Path $gradleWrapper)) {
    throw '未找到 gradlew.bat，当前目录不是有效的 Android Gradle 工程。'
}

if (-not (Test-Path $localProperties)) {
    throw '未找到 local.properties，请先在 Android Studio 中同步一次项目或手动配置 sdk.dir。'
}

$sdkLine = Select-String -Path $localProperties -Pattern '^sdk\.dir=' | Select-Object -First 1
if (-not $sdkLine) {
    throw 'local.properties 中未找到 sdk.dir。'
}

$sdkDir = ($sdkLine.Line -replace '^sdk\.dir=', '') -replace '\\:', ':' -replace '\\\\', '\'
$adbPath = Join-Path $sdkDir 'platform-tools\adb.exe'
$emulatorPath = Join-Path $sdkDir 'emulator\emulator.exe'

Write-Host "项目目录: $projectRoot"
Write-Host "SDK 路径: $sdkDir"

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw '未检测到 java，请确认 JDK 已安装并加入 PATH。'
}

$javaVersion = & java -version 2>&1 | Select-Object -First 1
Write-Host "Java: $javaVersion"

if (-not (Test-Path $adbPath)) {
    throw "未找到 adb: $adbPath"
}

Write-Host "adb: $adbPath"

if (Test-Path $emulatorPath) {
    Write-Host "emulator: $emulatorPath"
    $avds = & $emulatorPath -list-avds
    if ($avds) {
        Write-Host '可用 AVD:'
        $avds | ForEach-Object { Write-Host "- $_" }
    } else {
        Write-Host '未发现 AVD，请在 Android Studio Device Manager 中创建模拟器。' -ForegroundColor Yellow
    }
} else {
    Write-Host '未找到 emulator.exe，若需模拟器请在 SDK Manager 中安装 Android Emulator。' -ForegroundColor Yellow
}

$devices = & $adbPath devices
Write-Host '设备状态:'
$devices | ForEach-Object { Write-Host $_ }

Push-Location $projectRoot
try {
    Write-Host '执行 Gradle 健康检查...' -ForegroundColor Cyan
    & .\gradlew.bat -q help | Out-Null
    Write-Host 'Gradle: 正常' -ForegroundColor Green
} finally {
    Pop-Location
}

Write-Host '环境检查完成。' -ForegroundColor Green