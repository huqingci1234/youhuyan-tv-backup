# Android 工程

本仓库根目录包含 Android Gradle 工程（`:app` 模块）。

## 当前内容
- Kotlin + Jetpack Compose 基础界面
- Android 手机与 Android TV 启动入口
- GitHub Actions 自动构建 debug APK

## 当前限制
目前仅是 UI/构建骨架。搜索按钮、影视源导入、JSON/XML/JS 解析、播放内核、弹幕、赞赏码弹窗均未实现。构建成功也不等于播放功能验收完成。

## 构建
需要 JDK 17、Android SDK 35 和 Gradle 8.9 或兼容版本：

```bash
gradle assembleDebug
```
