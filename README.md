# 专用遥控器

Android 红外遥控应用，当前支持四季沐歌 LT-LED065-1A 吸顶灯。面向 Redmi K60、K70、K80，需系统提供 38 kHz 红外发射功能。新版尚未在三款机型上逐一实测。

[下载 v1.2 APK](./Remote-K60-K70-K80.apk) · [开发日志](./开发日志.md)

在首页选择灯具，手机顶部朝向灯具。开关共用一个键，亮度和色温可按住连续调节。码值来自 [Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB)（CC0），根据实测组合。

## Windows 本地构建

在 tools 下放置 JDK 17（jdk-17 开头的目录）、Android SDK Platform 34（android-34）和 Build Tools 34（android-14）。用 PowerShell 7 运行 ./build.ps1。首次构建会生成本地签名，妥善备份 tools/local.p12 和 tools/local.pass，切勿上传。新签名无法覆盖原签名版本。
