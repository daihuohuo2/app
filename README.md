# 卷王养成记 Android 项目

这是一个纯原生 Android 工程，使用 Java + XML 开发，最低支持 Android 7.0（API 24）。项目已经切换到 `com.xuehai.app` 包名，并可通过 Gradle 正常构建 Debug 包。

## 当前技术栈

- Android Gradle Plugin 8.13.2
- compileSdk / targetSdk 36
- minSdk 24
- Java 17 源码兼容（可直接在 Android Studio 自带 JDK 21 环境下构建）
- 单 Activity + BottomNavigationView + 5 Fragment
- SharedPreferences + Gson 本地持久化

## 已实现的功能

- 首页：签到、经验与等级、知识之力、学习/娱乐应用使用统计、奖励领取
- 自习室：25/45/60/90 分钟倒计时、自习奖励、完成后跳转抽卡
- 抽卡：按稀有度掉落卡牌、持久化收集进度、结果弹窗
- 背包：卡牌总览、稀有度筛选、卡牌详情
- 我的：个人统计、成就列表、树洞入口、月度总结入口、清空本地数据
- 树洞：记录心情、查看列表、删除记录、生成月度总结图

## 运行前要求

确保本机满足以下条件：

1. 已安装 Android Studio。
2. 已安装 Android SDK，默认路径为 `C:\Users\20694\AppData\Local\Android\Sdk`。
3. 已安装 Android Studio 自带 JDK，或本机可用 JDK 17/21。
4. 已有可用真机或 AVD 模拟器。
5. `local.properties` 中的 `sdk.dir` 指向有效 SDK 路径。

## Android Studio 运行

1. 用 Android Studio 打开项目根目录。
2. 如提示 Gradle JDK，直接选择 Android Studio 自带 JDK。
3. 等待 Gradle Sync 完成。
4. 确认 `local.properties` 中的 `sdk.dir` 指向本机 Android SDK。
5. 在 Device Manager 中启动模拟器，或连接已开启 USB 调试的真机。
6. 选择 `app` 配置并直接运行。

## VS Code 运行

推荐扩展见 [.vscode/extensions.json](.vscode/extensions.json)。

推荐按下面顺序执行：

1. 运行 `android: doctor` 检查 SDK、adb、Gradle、设备状态。
2. 如需启动模拟器，运行 `android: start avd`。
3. 运行 `android: devInstall` 构建、安装并拉起应用。
4. 需要查看运行日志时，运行 `android: logcat`。

常用任务：

- `android: doctor`：检查 Android 开发环境是否完整
- `android: start avd`：启动第一个可用 AVD，或通过参数指定名称
- `android: assembleDebug`：构建 Debug APK
- `android: installDebug`：安装到设备
- `android: devInstall`：安装并直接启动应用
- `android: launch app`：在已安装状态下直接拉起应用
- `android: adb devices`：查看设备
- `android: logcat`：查看与应用相关的日志

## 脚本说明

脚本位于 `scripts/`：

- `android-doctor.ps1`：检查 JDK、SDK、adb、emulator、local.properties、设备状态
- `start-avd.ps1`：启动本机第一个可用 AVD
- `dev-install.ps1`：执行 `installDebug` 并启动 `com.xuehai.app/.MainActivity`
- `logcat-xuehai.ps1`：过滤应用运行日志

## 目录说明

- `app/src/main/java/com/xuehai/app/`：主 Activity、Fragment、Activity、adapter、dialog、util
- `app/src/main/res/layout/`：XML 页面布局
- `.vscode/tasks.json`：VS Code 任务入口
- `scripts/`：本地开发辅助脚本

## 已验证

- `./gradlew.bat clean`
- `./gradlew.bat assembleDebug`

以上构建已通过。
