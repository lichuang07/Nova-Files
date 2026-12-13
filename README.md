# Nova Files

<p>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0-1565C0" alt="License: AGPL-3.0"></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84" alt="Android 7.0+">
  <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF" alt="Kotlin 2.4">
  <img src="https://img.shields.io/badge/Compose-Material%203-4285F4" alt="Jetpack Compose">
</p>

**Nova Files** is a free, open-source file manager for Android: no ads, no accounts, no
tracking. It is a fork of [Strata](https://github.com/CluvexStudio/Strata) with a rebuilt
interface — a single-pane browser driven by tabs you can drag between, a home dashboard that
scans the whole device, and the power tools (archives, APK editing, network storage, an
encrypted vault) intact underneath.

> 中文说明见 [README.zh-CN.md](README.zh-CN.md)。

## Features

**Browsing**

- One pane, many tabs. Tabs live in the top bar; drag the list sideways to move between them,
  and the neighbouring tab slides in with your finger. On wide screens (≥ 600 dp) the neighbour
  is rendered as a live preview; on phones only the current tab moves.
- Grid and list views, per-folder sort order, breadcrumb navigation, forward/back history,
  hidden files, jump-to-path, and search by name or file content.
- Home dashboard: a storage ring, whole-device counts for images, video, audio, documents,
  archives and APKs, plus removable volumes (USB drives / SD cards) as their own tabs.
- Home data is cached first and refreshed in the background, so the page appears instantly and
  updates when the scan finishes.

**File operations**

- Copy, cut and paste (the paste bar appears only when the clipboard has something in it),
  drag files onto folders, multi-select, batch rename, bookmarks.
- Archives: open and extract ZIP, 7z, RAR, TAR, GZ, XZ, ZST and more; create ZIP, 7z and TAR
  archives, optionally password-protected.
- Recycle bin at `.nova/recycle` on each volume, with restore and automatic clean-up.
- Links, split and merge, file encryption, permissions, and a storage analyser for large and
  duplicate files.

**APK and code**

- App details, split-APK install, signing (v1–v3) and key management, cloning with a new name
  and icon, DEX and smali editing, a Java decompiler, and manifest / resource viewers.

**Viewers and editors**

- Images, audio, video, PDF, fonts, Markdown, hex, and a syntax-highlighting code editor.
- Office documents (`.docx`, `.xlsx`, `.pptx`) through [Docxion](https://github.com/MJrFusion/Docxion).

**Network and system**

- FTP, SFTP, SMB and WebDAV as ordinary tabs.
- Wi-Fi sharing: serve the current folder over FTP, or open it in a browser on another device.
- Termux integration to run and build code, plus root and Shizuku access for protected paths.

**Privacy**

- Encrypted vault opened with a fingerprint, app lock, and nothing leaving the device unless
  you share it.

**Design**

- Material 3 Expressive, dynamic colour, light and dark themes, and motion that follows the
  system "remove animations" setting.
- English, Simplified Chinese, Russian and Persian (full RTL).

## Requirements

- Android 7.0 (API 24) or newer.
- ARM64, ARMv7 or x86_64.

## Download

Builds are attached to [Releases](../../releases). The debug build uses the application ID
`com.nova.files.debug`, so it can be installed next to the release build.

## Build from source

The short version, once the toolchain is ready:

```bash
native/fetch-pdfium.sh     # download the prebuilt PDFium libraries (once)
native/build.sh            # build the Rust native library for all ABIs
./gradlew :app:assembleDebug
```

You need a JDK 17 that Gradle can find (the Kotlin toolchain targets 17 — a lone JDK 21 will
fail with "No matching toolchains"), the Android SDK (platform 37, build-tools, NDK) and a Rust
toolchain. Full instructions, including the versions this project pins and workarounds for
common failures, are in [docs/BUILDING.md](docs/BUILDING.md).

The APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

## Project layout

| Path | Contents |
|---|---|
| `app/src/main/java/dev/cluvex/strata/ui` | `AppShell` (routing, tab pager, drawer), top bar, tabs, drawer |
| `app/src/main/java/dev/cluvex/strata/feature` | Screens by feature: explorer, home, settings, viewers, media, share |
| `app/src/main/java/dev/cluvex/strata/core` | Filesystem, archives, APK, network, vault, analysis, data store |
| `app/src/main/res` | Strings (en, zh-rCN, ru, fa), themes, icons |
| `native` | Rust crate (PDFium bindings, archive helpers, DEX tools) and its build scripts |
| `docs` | Architecture and build notes |

[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) explains how the tab pager keeps pages alive,
how snapshots make tab switching instant, and where the native boundary sits.

## Contributing

Issues and pull requests are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first — it
covers the build, the code conventions and what a reviewable change looks like. By taking part
you agree to the [Code of Conduct](CODE_OF_CONDUCT.md). Security issues should follow
[SECURITY.md](SECURITY.md) instead of the public tracker.

## Credits

Nova Files stands on the work of others:

- [Strata](https://github.com/CluvexStudio/Strata) — the upstream project this fork is based on.
- [Docxion](https://github.com/MJrFusion/Docxion) — Office document rendering.
- [PDFium](https://pdfium.googlesource.com/pdfium/) — PDF rendering.
- [libsu](https://github.com/topjohnwu/libsu), [zip4j](https://github.com/srikanth-lingala/zip4j),
  [sshj](https://github.com/hierynomus/sshj) and
  [Apache Commons Compress](https://commons.apache.org/proper/commons-compress/).

Third-party licences are listed in the app under **Settings → About**.

## License

Nova Files is licensed under the [GNU Affero General Public License v3.0 or later](LICENSE).
Because it is a fork of an AGPL project, any distributed derivative must stay open under the
same licence. The package namespace `dev.cluvex.strata` is kept for compatibility with the
native library's JNI symbols; it does not affect the app's identity.
