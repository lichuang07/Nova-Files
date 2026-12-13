# 构建说明

本文记录从零把 Nova Files 编出来的完整步骤，以及本机踩过的坑。命令以 Windows + Git Bash 为例，
Linux / macOS 只需把路径和行尾换掉。

## 一、需要的工具

| 工具 | 版本 | 用途 |
|---|---|---|
| JDK | **17 必须可被 Gradle 找到**（本项目在 21 上运行、17 上供 toolchain） | `jvmToolchain(17)` 要求恰好 17；只装 21 会报 "No matching toolchains" |
| Android SDK | `compileSdk 37`、`targetSdk 36`、`minSdk 24` | 编译与打包 |
| Android NDK | 27.x（本机 27.2.12479018） | `cargo-ndk` 交叉编译 Rust |
| Gradle | 9.7.1 | 由 `gradlew` 自动下载；也可用本地安装版 |
| Rust | stable（本机 1.98） | 原生库 |
| cargo-ndk | 4.x | 把 Rust 产物放进 `jniLibs` |
| curl / sha256sum / tar | 系统自带 | `fetch-pdfium.sh` 下载并校验 PDFium |

Android Gradle Plugin 9.3.2、Kotlin 2.4.0（含 Compose 编译器插件）、Compose BOM 2026.08.00。
这些版本在 `gradle/libs.versions.toml` 里，改动前请确认依赖兼容性。

## 二、准备环境

```bash
export JAVA_HOME=/path/to/jdk-21          # 或系统已配置的 JDK 17+
export ANDROID_HOME=/path/to/Android/Sdk
```

`local.properties` 里写上 SDK 路径（这个文件不进仓库）：

```properties
sdk.dir=C\:/Users/you/AppData/Local/Android/Sdk
```

如果网络需要代理，**不要写进项目的 `gradle.properties`**（会跟着仓库走），放在用户级
`~/.gradle/gradle.properties`：

```properties
systemProp.http.proxyHost=127.0.0.1
systemProp.http.proxyPort=7890
systemProp.https.proxyHost=127.0.0.1
systemProp.https.proxyPort=7890
systemProp.http.nonProxyHosts=localhost|127.0.0.1
```

## 三、准备原生库

`app/src/main/jniLibs/` 被 `.gitignore` 排除，克隆下来是空的。没有它也能编译，但运行时会因为
`UnsatisfiedLinkError` 崩在 PDF、压缩包和 DEX 相关功能上。所以先构建原生库：

```bash
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
cargo install cargo-ndk

native/fetch-pdfium.sh   # 从 pdfium-binaries 下载三个 ABI 的预编译库并校验 SHA-256
native/build.sh          # cargo ndk 构建 libstrata_native.so，输出到 app/src/main/jniLibs
```

`native/build.sh` 会从 `ANDROID_NDK_HOME`、`ANDROID_HOME/ndk/<最新>` 或 `~/Android/Sdk/ndk` 里找 NDK。
构建完成后确认：

```bash
find app/src/main/jniLibs -name '*.so'
# arm64-v8a/  armeabi-v7a/  x86_64/
```

只需要三个 ABI。模拟器用 x86_64，真机基本是 arm64-v8a。

## 四、编译

```bash
./gradlew :app:assembleDebug
# 或使用本地安装的 Gradle
gradle :app:assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`，包名 `com.nova.files.debug`。

只改 Kotlin、想快速验证能不能编过（不打包、不需要 jniLibs）：

```bash
./gradlew :app:compileDebugKotlin
```

离线构建（依赖已缓存时最快）：

```bash
./gradlew :app:assembleDebug --offline
```

## 五、版本号与发布构建

版本号在两个地方，必须一起改：

- `gradle.properties`：`strata.versionName`（如 `6.16.0`）、`strata.versionCode`（如 `61600`，
  规则是 `major*10000 + minor*100 + patch`）。
- `CHANGELOG.md`：在 `[Unreleased]` 下写清改动。

正式签名需要仓库根目录的 `keystore.properties`（已忽略，别提交）：

```properties
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

存在该文件时 `assembleRelease` 会用 release 签名，否则回落到 debug 签名。正式包会开启 R8
（`isMinifyEnabled` + `isShrinkResources`）。

## 六、常见问题

**`gradlew` 卡在下载 Gradle**

wrapper 下载走的是 JVM 自己的代理设置，不读 `~/.gradle/gradle.properties` 的 `systemProp`。要么设置环境变量：

```bash
export HTTPS_PROXY=http://127.0.0.1:7890
export HTTP_PROXY=http://127.0.0.1:7890
./gradlew :app:assembleDebug
```

要么直接用本地安装的 Gradle（本机即如此），版本对齐 9.7.1 即可。

**依赖拉不下来，但代理明明是通的**

`org.gradle.configuration-cache=true` 会把上一次解析的代理值缓存下来。改过代理端口后，先清一次：

```bash
./gradlew --stop
./gradlew :app:assembleDebug --no-configuration-cache
```

**`Module was compiled with an incompatible version of Kotlin`**

Docxion 等依赖要求 Kotlin 2.4 的 metadata。项目已固定在 2.4.0，不要把 Kotlin 降回 2.2 或更低。

**运行时报 `UnsatisfiedLinkError: dlopen failed: library "libstrata_native.so" not found`**

`jniLibs` 没构建，或构建只出了一个 ABI 而测试机是另一个。回到第三节重跑 `native/build.sh`。

**`No matching toolchains found for requested specification: {languageVersion=17}`**

`kotlin { jvmToolchain(17) }` 要求机器上有一个 17，不是「17 以上」。装一个 JDK 17，或者让 Gradle 知道它
在哪（`org.gradle.java.installations.paths`，放在用户级 `~/.gradle/gradle.properties`）。用 JDK 21 运行时
再另装 17 也可以，这正是本机的配置。

**`SDK location not found`**

缺 `local.properties`，或 `ANDROID_HOME` 没设。

**编译时 OOM / 卡在 `:app:compileDebugKotlin`**

`gradle.properties` 默认 `-Xmx3584m`。内存小的机器可以降到 `-Xmx2048m`，代价是编译变慢。

**改了 `gradle.properties` 的代理却没生效**

见上面第二条；同时注意项目里的 `gradle.properties` 是随仓库走的，个人代理请放用户级配置。

## 七、持续集成

`.github/workflows/build.yml` 在每次推送和 PR 上只做 Kotlin 编译检查（`:app:compileDebugKotlin`），
不构建原生库、不打包 APK：`jniLibs` 不在仓库里，把 Rust、NDK、PDFium 拉进 CI 会让每次运行多花十几分钟，
收益不大。要出安装包，在本地按第三节构建，或自己加一个手动触发的 release workflow。
