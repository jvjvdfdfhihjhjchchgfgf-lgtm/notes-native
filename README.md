# 纸上笔记 · Native

一个完全离线的本地笔记应用，Kotlin + Jetpack Compose + Room（后续接入）。

当前是流水线验证版本：只显示一句 Hello，用来确认 GitHub Actions 能稳定产出可安装的 APK。

## 构建

推送 `main` 或手动运行 `build-apk` workflow：

```bash
gh workflow run build-apk
```

构建产物：

- Actions artifact：`paper-notes-debug`（保留 7 天）
- 打 `v*` 标签时自动发布到 GitHub Release

## 本地构建

需要 JDK 17+ 和 Android SDK 35：

```bash
gradle assembleDebug
```

APK 路径：`app/build/outputs/apk/debug/app-debug.apk`

## 版本基线

| 项 | 版本 |
|---|---|
| AGP | 8.7.3 |
| Gradle | 8.9 |
| Kotlin | 2.0.21 |
| Compose BOM | 2024.12.01 |
| compileSdk / targetSdk | 35 |
| minSdk | 26 |

## 注意

当前是 debug 签名，CI 每次构建的签名可能不同，覆盖安装前需要先卸载旧版本。正式版会改用固定的 release 签名。
