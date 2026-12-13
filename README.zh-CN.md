# Nova Files（星芒文件）

<p>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0-1565C0" alt="License: AGPL-3.0"></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84" alt="Android 7.0+">
  <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF" alt="Kotlin 2.4">
  <img src="https://img.shields.io/badge/Compose-Material%203-4285F4" alt="Jetpack Compose">
</p>

**Nova Files** 是一款免费开源的安卓文件管理器：没有广告、不用登录、不做追踪。它以
[Strata](https://github.com/CluvexStudio/Strata) 为底座，重做了整个界面——单栏浏览、可左右拖动的多标签、
会扫描全盘的首页看板，同时保留压缩包、APK 编辑、网络存储、加密保险箱这些进阶工具。

> English: [README.md](README.md)

## 功能

**浏览**

- 单栏 + 多标签。标签在顶栏，左右拖动列表即可在标签之间切换，邻页会跟着手指滑入；
  宽屏（≥ 600dp）显示邻页实时预览，手机则只滑动当前页。
- 列表 / 网格两种视图、每个文件夹独立记住排序、路径面包屑、前进后退、显示隐藏文件、
  跳转路径，以及按名称或文件内容搜索。
- 首页看板：存储环形占用、全盘统计图片 / 视频 / 音频 / 文档 / 压缩包 / APK 数量，
  U 盘与 SD 卡作为独立标签出现。
- 首页先读缓存、再后台刷新：进页面立即有内容，扫描完成后自动更新。

**文件操作**

- 复制、剪切、粘贴（只有剪贴板有内容时才出现粘贴栏）、拖拽到文件夹、多选、批量重命名、书签。
- 压缩包：打开与解压 ZIP / 7z / RAR / TAR / GZ / XZ / ZST 等，支持创建 ZIP / 7z / TAR 并可加密码。
- 回收站位于每个存储卷的 `.nova/recycle`，支持恢复与自动清理。
- 链接、分割与合并、文件加密、权限修改，以及大文件与重复文件的存储分析。

**APK 与代码**

- 应用详情、拆分 APK 安装、签名（v1–v3）与密钥管理、换名换图标克隆、
  DEX 与 smali 编辑、Java 反编译、清单与资源查看。

**查看与编辑**

- 图片、音频、视频、PDF、字体、Markdown、十六进制，以及带语法高亮的代码编辑器。
- Office 文档（`.docx`、`.xlsx`、`.pptx`）通过 [Docxion](https://github.com/MJrFusion/Docxion) 渲染。

**网络与系统**

- FTP、SFTP、SMB、WebDAV 作为普通标签打开。
- Wi-Fi 共享：把当前目录用 FTP 分享出去，或在另一台设备的浏览器里直接浏览。
- 通过 Termux 运行与构建代码；受保护目录可用 root 或 Shizuku 访问。

**隐私**

- 指纹解锁的加密保险箱、应用锁；除非您主动分享，否则数据不离开设备。

**设计**

- Material 3 Expressive、动态取色、深浅色主题；动效跟随系统「减少动画」设置。
- 简体中文、英文、俄语、波斯语（完整 RTL）。

## 运行要求

- Android 7.0（API 24）及以上。
- ARM64、ARMv7 或 x86_64。

## 下载

安装包见 [Releases](../../releases)。调试版包名为 `com.nova.files.debug`，可与正式版共存。

## 从源码构建

工具链就绪后，三条命令：

```bash
native/fetch-pdfium.sh     # 下载预编译的 PDFium（只需一次）
native/build.sh            # 编译 Rust 原生库（全部 ABI）
./gradlew :app:assembleDebug
```

需要 Gradle 能找到的 JDK 17（Kotlin toolchain 目标为 17；只装 JDK 21 会报
"No matching toolchains"）、Android SDK（platform 37、build-tools、NDK）以及 Rust 工具链。
完整步骤、本项目锁定的版本号、常见报错的处理，见 [docs/BUILDING.md](docs/BUILDING.md)。

产物在 `app/build/outputs/apk/debug/app-debug.apk`。

## 目录结构

| 路径 | 内容 |
|---|---|
| `app/src/main/java/dev/cluvex/strata/ui` | `AppShell`（路由、标签翻页、侧栏）、顶栏、标签栏、抽屉 |
| `app/src/main/java/dev/cluvex/strata/feature` | 按功能划分的页面：文件、首页、设置、查看器、媒体、共享 |
| `app/src/main/java/dev/cluvex/strata/core` | 文件系统、压缩包、APK、网络、保险箱、分析、设置存储 |
| `app/src/main/res` | 文案（中 / 英 / 俄 / 波斯）、主题、图标 |
| `native` | Rust 工程（PDFium 绑定、压缩辅助、DEX 工具）与构建脚本 |
| `docs` | 架构与构建说明 |

[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) 讲了标签翻页如何保持页面常驻、快照如何让切换瞬时完成，
以及原生层的边界在哪里。

## 参与贡献

欢迎提 Issue 和 Pull Request。动手前请先读 [CONTRIBUTING.md](CONTRIBUTING.md)，里面写了构建方式、
代码约定和一个「好审查的改动」长什么样。参与即表示同意 [行为准则](CODE_OF_CONDUCT.md)；
安全问题请按 [SECURITY.md](SECURITY.md) 私下报告，不要直接开 Issue。

## 致谢

- [Strata](https://github.com/CluvexStudio/Strata) — 本项目的上游。
- [Docxion](https://github.com/MJrFusion/Docxion) — Office 文档渲染。
- [PDFium](https://pdfium.googlesource.com/pdfium/) — PDF 渲染。
- [libsu](https://github.com/topjohnwu/libsu)、[zip4j](https://github.com/srikanth-lingala/zip4j)、
  [sshj](https://github.com/hierynomus/sshj)、
  [Apache Commons Compress](https://commons.apache.org/proper/commons-compress/)。

第三方组件的许可证列在应用内 **设置 → 关于**。

## 许可证

Nova Files 采用 [GNU AGPL v3.0 或更高版本](LICENSE)。由于基于 AGPL 项目二次开发，
任何分发出去的衍生版本都必须以同一协议开源。代码内部命名空间 `dev.cluvex.strata`
因原生库的 JNI 符号而保留，不影响应用身份。
