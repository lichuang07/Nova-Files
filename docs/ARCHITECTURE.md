# 架构说明

这份文档说明 Nova Files 的分层、几处不太直观的机制（尤其是标签翻页），以及哪些地方改了就坏。
它不是入门教程，读之前先看一遍 [BUILDING.md](BUILDING.md)。

## 一、分层

```
app/src/main/java/dev/cluvex/strata/
├── MainActivity.kt / StrataApp.kt     入口、主题、设置流、一次性迁移
├── ui/                                外壳层：路由、标签页、侧栏、顶栏
│   ├── AppShell.kt                    ★ 整个应用的骨架
│   ├── NovaDrawer.kt                  跟手抽屉
│   ├── NavTabs.kt                     标签数据模型与标签栏
│   ├── MainTopBar.kt / ActionIcons.kt 顶栏与动作图标
│   └── nova/                          设计系统（颜色、形状、动效、字号）
├── feature/                           按功能划分的页面
│   ├── explorer/                      文件浏览（ViewModel、PaneColumn、底栏、拖拽）
│   ├── home/                          首页看板与缓存
│   ├── settings/                      设置（14 个页面）
│   ├── media/ document/ pdf/ …        各查看器与编辑器
│   └── share/                         局域网共享
└── core/                              与界面无关的能力
    ├── fs/                            路径、存储卷、文件操作
    ├── archive/ apk/ dex/             压缩包、APK、DEX
    ├── net/                            FTP / SFTP / SMB / WebDAV
    ├── vault/ trash/                  保险箱、回收站
    ├── analysis/                      存储分析
    └── data/                          DataStore 设置仓库
native/                                Rust：PDFium、压缩、DEX 辅助
```

界面层只通过 `ExplorerViewModel` 暴露的状态与回调操作文件，不直接读磁盘（少数同步取名字的地方例外）。
所有会阻塞的工作都应在 `Dispatchers.IO` 上——这条不是风格建议：早期卷枚举在组合期同步执行，直接卡住了
邻页的首帧。

## 二、标签翻页：为什么是三页常驻

这是本项目最容易被改坏的部分，值得单独说清。

**问题**：早期的标签切换用 `AnimatedContent` + 内容 key。切标签时旧页面被销毁、新页面重新组合，
于是出现一帧「旧页面壳 + 新数据」，或者新页面先空一帧再淡入——用户看到的就是「闪一下」。
另外，活动标签 id 走 `StateFlow` + `collectAsStateWithLifecycle`，比窗格数据晚一帧。

**现在的结构**（`ui/AppShell.kt`）：

```
tabRefs = [首页] + [每个窗口标签]        // 顺序即标签栏顺序
activeIndex                              // 当前在哪一页

Box(clipToBounds) {
    tabRefs.forEachIndexed { index, ref ->
        val rel = index - activeIndex    // -1 左邻、0 当前、+1 右邻
        if (rel == 0 || (warmed && rel in -1..1)) {
            key(ref.key) {
                Box(graphicsLayer {
                    translationX = slideX + rel * width
                    alpha = if (offscreen || (!wideWindow && rel != 0)) 0f else 1f
                }) {
                    TabPage(ref, active = rel == 0)
                }
            }
        }
    }
}
```

几个要点：

- **当前页与左右邻页一直在组合里**，静止时邻页停在屏幕外、`alpha = 0`。滑动只改图层位移，不换内容，
  所以没有「换页那一帧」。
- **`active` 只是一个参数**。同一个 `TabPage` 调用点，`active` 从 false 变 true 时，页面从「只读预览」
  变成「真实页」，但组合不会被丢弃，列表项、缩略图、滚动位置全部延续。
- **`slideX` 跟手，松手用 `glideTo` 吸附**。单击标签走 `selectTabAnimated`：先滑到邻页占满屏，
  再切换 `activeIndex` 并把 `slideX` 归零，视觉上无缝。
- **窄屏不画邻页**（`screenWidthDp < 600`）：非当前页 `alpha` 恒为 0，滑过来只是一片底色。
  组合仍然保留，成为当前页时只翻 alpha。
- **手势必须先定归属**：首页右滑是抽屉、其它情况是翻页。一次手势在第一个位移时决定归谁
  （`drawerDrivenHere` / `pagerDrivenHere`），中途不换，否则「拉开抽屉再反手拖回」会把内容卡在两页中间。

**配套的两件事**：

1. `ExplorerViewModel.activeTabIdNow`：`activeTabId` 的同步镜像（`mutableStateOf`），让标签壳与窗格数据
   落在同一帧。所有写 `activeTabId` 的地方都要同步更新它。
2. `TabSnapshot`：切换标签时先立即还原快照（路径、历史、列表、滚动位置），再静默刷新。这样切过去
   不需要等一次目录读取。

**已知取舍**：三页常驻会多占一份组合内存；离当前页超过一屏的标签会被丢弃，回来时从快照复原。

## 三、首页

- `HomeViewModel` 先读 `HomeCache` 渲染，再在后台 `StorageAnalyzer.dashboard()` 扫全盘统计各类文件数量，
  完成后写回缓存并刷新界面。
- 存储容量来自 `StatFs`，注意单位：`totalBytes` / `freeBytes` 本身就是字节，不要再乘块大小
  （早期乘了 4096，容量直接显示成 PB）。
- 可移动卷由 `core/fs/StorageVolumes` 枚举（`StorageManager` + 扫 `/storage` + 监听挂载广播），
  同样是 IO，必须放在后台。
- 首页分类（图片 / 视频 / 音频 / 文档 / 压缩包 / APK）是**全盘筛选**，通过 `ExplorerViewModel.openKindFilter`
  在文件页以 `kindFilter` 状态呈现，返回时回到原路径。

## 四、数据模型与设置

- `ExplorerState` 保留 `left` / `right` 两个 `PaneState`，是历史遗留的双窗格模型。界面只显示 `active`
  那一栏；`other` 仍被「在另一窗格打开」、粘贴目标等逻辑使用，所以**不要**急着删掉另一半。
- `SettingsRepository` 基于 DataStore，`AppSettings` 分成 `appearance` / `list` / `behavior` / `operations`
  / `security` / `editor` 等块。一次性迁移（`migrateNovaV4/V5/V57/V59`）在 `MainActivity` 启动时执行，
  改默认值时要考虑老用户是否需要迁移。
- `core/model/ActionLayout` 管底栏与长按菜单的可自定义布局，用 `Zoned` 做「一级 / 更多 / 隐藏」三区编码，
  `Zoned.decode` 对未知名字是容错的（删掉的旧动作会被自动忽略），改枚举不必写迁移。

## 五、原生边界

`native/` 是独立的 Rust crate，通过 JNI 暴露 PDFium 渲染、压缩、DEX 处理等能力。因为 JNI 符号写着
`dev.cluvex.strata`，**代码命名空间不能改**：

- 改 `namespace` 或 `applicationId` 之外的重命名，会让 `libstrata_native.so` 找不到 Java 方法而崩溃。
- 同理，`strata_vault` 密钥别名、`strata-vault-key-v1` AAD、DataStore 文件名也保留旧名——
  改了会让已有用户的保险箱解不开、设置被重置。

对用户可见的品牌（应用名、图标、共享网页、备份文件名、FTP 用户名、终端 shell 名、回收站目录）
已经全部换成 Nova，这部分见 `CHANGELOG.md` 的 6.14 一节。

## 六、国际化

- 文案分文件：`strings.xml`（通用）、`strings_explorer.xml`、`strings_settings.xml`、`strings_nova.xml`
  等，四种语言目录：`values`（英文）、`values-zh-rCN`、`values-ru`、`values-fa`。
- 新增文案必须同时给中文，波斯语需要完整的 RTL 语义（不要照搬英文语序）。
- 布局要考虑 RTL：抽屉、滑动方向、方向性图标都用 `LocalLayoutDirection` 判断，不要写死左右。

## 七、修改前的检查清单

- 动标签翻页：确认三页常驻结构没被破坏，`activeTabIdNow` 同步，`TabSnapshot` 仍能还原。
- 动首页：确认缓存优先逻辑还在，扫描在后台线程。
- 动设置：确认新开关有消费方（写入却从不读取的开关是 bug，触感开关曾因此失效多个版本）。
- 动文件操作：确认回收站路径、`ActionLayout` 的默认布局、i18n 都跟着改。
- 动原生层：`native/build.sh` 重新出三个 ABI，确认 `jniLibs` 齐全。
