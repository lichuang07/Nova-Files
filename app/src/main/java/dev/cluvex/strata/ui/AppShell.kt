package dev.cluvex.strata.ui

import android.app.Application
import android.net.Uri
import android.os.Environment
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.cluvex.strata.R
import dev.cluvex.strata.core.i18n.tr
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.cluvex.strata.core.bookmarks.Bookmark
import dev.cluvex.strata.core.bookmarks.Bookmarks
import dev.cluvex.strata.core.data.SettingsRepository
import dev.cluvex.strata.core.data.StrataSettings
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.core.open.OpenResolver
import dev.cluvex.strata.core.open.OpenTarget
import dev.cluvex.strata.core.open.Opener
import dev.cluvex.strata.core.permission.rememberStorageAccessState
import dev.cluvex.strata.core.remote.RemoteConnection
import dev.cluvex.strata.core.remote.RemoteUri
import dev.cluvex.strata.core.root.RootManager
import dev.cluvex.strata.core.util.Formatters
import dev.cluvex.strata.core.util.IntentUtils
import dev.cluvex.strata.feature.apk.ApkDialog
import dev.cluvex.strata.feature.apk.ApkDialogActions
import dev.cluvex.strata.feature.apk.ApkInfoScreen
import dev.cluvex.strata.feature.apk.InstallPolicy
import dev.cluvex.strata.feature.apk.SignApkDialog
import dev.cluvex.strata.feature.apk.SplitInstallDialog
import dev.cluvex.strata.feature.apps.AppsActions
import dev.cluvex.strata.feature.apps.AppsScreen
import dev.cluvex.strata.feature.archive.ArchiveActions
import dev.cluvex.strata.feature.archive.ArchiveScreen
import dev.cluvex.strata.feature.arsc.ArscEditorScreen
import dev.cluvex.strata.feature.color.ColorPickerScreen
import dev.cluvex.strata.feature.compare.CompareScreen
import dev.cluvex.strata.feature.dex.DexScreen
import dev.cluvex.strata.feature.editor.TextEditorScreen
import dev.cluvex.strata.feature.explorer.ExplorerScreen
import dev.cluvex.strata.feature.explorer.ExplorerViewModel
import dev.cluvex.strata.feature.explorer.Pane
import dev.cluvex.strata.feature.hex.HexEditorScreen
import dev.cluvex.strata.feature.home.HomeScreen
import dev.cluvex.strata.feature.keys.ImportKeyDialog
import dev.cluvex.strata.feature.keys.SigningKeysScreen
import dev.cluvex.strata.feature.plugin.PluginsScreen
import dev.cluvex.strata.feature.markdown.MarkdownScreen
import dev.cluvex.strata.feature.media.FontViewerScreen
import dev.cluvex.strata.feature.pdf.PdfReaderScreen
import dev.cluvex.strata.feature.pdf.ReaderSource
import dev.cluvex.strata.feature.media.ImageViewerScreen
import dev.cluvex.strata.feature.media.MusicPlayerSheet
import dev.cluvex.strata.feature.media.VideoPlayerScreen
import dev.cluvex.strata.feature.ninepatch.NinePatchScreen
import dev.cluvex.strata.feature.open.OpenWithDialog
import dev.cluvex.strata.feature.remote.RemoteScreen
import dev.cluvex.strata.feature.search.SearchScreen
import dev.cluvex.strata.feature.settings.SettingsPage
import dev.cluvex.strata.feature.settings.SettingsScreen
import dev.cluvex.strata.feature.settings.ToolbarTab
import dev.cluvex.strata.feature.share.ShareScreen
import dev.cluvex.strata.feature.termux.LanguagesScreen
import dev.cluvex.strata.feature.trash.RecycleBinScreen
import dev.cluvex.strata.ui.drawer.DrawerActions
import dev.cluvex.strata.ui.drawer.StrataDrawerContent
import java.io.File
import dev.cluvex.strata.ui.expressive.Art
import dev.cluvex.strata.ui.expressive.ExpressiveHero
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

sealed interface Route {
    data object Home : Route
    data object Files : Route
    data object Mine : Route
    /** 设置页；[page] 非空时直接展开对应分组（如外观、关于），为空则停在设置首页 */
    data class Settings(val page: SettingsPage? = null) : Route
    data class Customize(val tab: ToolbarTab) : Route
    data object RecycleBin : Route
    data class Editor(val path: String) : Route
    data class Markdown(val path: String) : Route
    data class NinePatch(val path: String) : Route
    data class Hex(val path: String) : Route
    data class Search(val root: String) : Route
    data class ApkInfo(val path: String) : Route
    data class Archive(val path: String) : Route
    data class Image(val path: String) : Route
    data class Video(val path: String) : Route
    data class Font(val path: String) : Route
    data class Pdf(val path: String?, val uri: String?, val external: Boolean = false) : Route
    data class Document(val path: String) : Route
    data object Apps : Route
    data object Remote : Route
    data object Languages : Route
    data object ColorPicker : Route
    data object SigningKeys : Route
    data object Plugins : Route
    data object StorageAnalysis : Route
    data object Share : Route
    data class Dex(val path: String) : Route
    data class Compare(val left: String, val right: String) : Route
    data class Arsc(val path: String, val entry: String?) : Route
}

private sealed interface OpenDialog {
    data class Apk(val path: String) : OpenDialog
    data class SplitInstall(val path: String) : OpenDialog
    data class OpenWith(val item: FileItem) : OpenDialog
    data class SignApk(val item: FileItem) : OpenDialog
    data class Music(val path: String) : OpenDialog
    data class ImportKey(val path: String) : OpenDialog
}

private class ShellActions(
    val push: (Route) -> Unit,
    val pop: () -> Unit,
    val replace: (Route) -> Unit,
    val openFile: (FileItem) -> Unit,
    val openWith: (FileItem) -> Unit,
    val openWithOpener: (FileItem, Opener) -> Unit,
    val signApk: (FileItem) -> Unit,
    val locate: (folder: String, reveal: String?) -> Unit,
    val finish: () -> Unit,
    val switchTab: (Route) -> Unit = {},
    val openVault: () -> Unit = {},
    val openDrawer: () -> Unit = {},
    val goFolder: (String) -> Unit = {},
    val openKindFilter: (dev.cluvex.strata.core.util.FileKind) -> Unit = {},
    val openRemote: (dev.cluvex.strata.core.remote.RemoteConnection) -> Unit = {},
    // v6.9：内部存储根目录（定位到本地存储标签）与可移动卷（独立标签，不覆盖本地标签）
    val openLocalRoot: () -> Unit = {},
    val openVolume: (String) -> Unit = {},
)

/** v6.11：顶部标签引用——首页与文件标签统一排序，供双页滑动定位左右邻页。 */
private data class TabRef(val key: String, val tabId: Long, val isHome: Boolean)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppShell(
    settings: StrataSettings,
    settingsRepo: SettingsRepository,
    startPath: String? = null,
    startPathOther: String? = null,
    incoming: ReaderSource? = null,
    incomingFile: Uri? = null,
    onIncomingDone: () -> Unit = {},
) {
    val access = rememberStorageAccessState()
    if (!access.granted) {
        if (incoming?.uri != null) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                PdfReaderScreen(source = incoming, rootEnabled = false, onBack = onIncomingDone, onOpenWith = null)
            }
            return
        }
        PermissionScreen(onGrant = access.request)
        return
    }

    val context = LocalContext.current
    val app = context.applicationContext as Application
    val vm: ExplorerViewModel = viewModel(factory = ExplorerViewModel.factory(app))
    // v5.10：跟手抽屉——首页右滑时抽屉直接跟手滑出，内容区不位移、不回弹
    val drawerState = rememberNovaDrawerState()
    val scope = rememberCoroutineScope()
    val stack = remember {
        RouteStack(app)
        // v3.0 经典导航：启动直接进入文件列表（ES/RS 习惯），首页/分析/我的改为侧栏二级页
    }
    val route = stack.route
    // v3.0 经典导航：取消底部四 Tab，侧栏为主导航，全屏文件浏览
    val showBottomNav = false
    var visitedOtherRoute by remember { mutableStateOf(false) }
    // 打开路径后清栈切回 Files 时，跳过紧随其后的 refreshAll，避免取消刚发起的（远程）导航
    var skipNextFilesRefresh by remember { mutableStateOf(false) }
    var openDialog by remember { mutableStateOf<OpenDialog?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val saveable = rememberSaveableStateHolder()
    val motion = MaterialTheme.motionScheme
    // v6.10：跟手吸附等手写缓动也要跟随「减少动画」设置
    val reducedMotion = dev.cluvex.strata.ui.theme.LocalAppearance.current.motion == dev.cluvex.strata.core.model.MotionStyle.REDUCED
    val side = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1

    val root = remember { Environment.getExternalStorageDirectory()?.absolutePath ?: "/storage/emulated/0" }
    // v6.9：已挂载的可移动卷（U 盘 / SD 卡），用于标签命名与「独立标签」判断
    val removableVolumes = dev.cluvex.strata.core.fs.rememberRemovableVolumes()
    val sidebarBookmarks by remember(vm) {
        vm.state.map { s -> Bookmarks.inGroup(s.bookmarks, Bookmarks.DEFAULT_GROUP) }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(emptyList())
    val storages by remember(vm) {
        vm.state.map { it.storages }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(emptyList())
    // v6.4：只收集顶栏/标签真正需要的三个字段并各自去重。之前收集整个 ExplorerUiState，
    // 任务进度（每帧变化）会把顶栏、标签、ShellActions 一起整壳重组，这里从源头收窄。
    val shellTabs by remember(vm) {
        vm.state.map { it.windowTabs }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(emptyList())
    val shellActivePath by remember(vm) {
        vm.state.map { it.activePane.path }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(vm.rootPath)

    LaunchedEffect(incoming) {
        incoming?.let { stack.push(Route.Pdf(it.path, it.uri, external = true)) }
    }

    LaunchedEffect(startPath, startPathOther) {
        startPath?.let { vm.openPath(vm.state.value.active, it) }
        startPathOther?.let { vm.openPath(vm.state.value.inactive, it) }
    }

    LaunchedEffect(incomingFile) {
        incomingFile?.let { vm.locateIncoming(it) }
    }

    LaunchedEffect(route) {
        if (route == Route.Files) {
            if (skipNextFilesRefresh) {
                // 本次切回 Files 是由「打开指定路径」触发的，刷新会覆盖目标导航，故跳过
                skipNextFilesRefresh = false
            } else if (visitedOtherRoute) {
                vm.refreshAll()
                vm.checkRemoteEdits()
            }
        } else {
            visitedOtherRoute = true
        }
    }

    fun message(text: String) {
        scope.launch { snackbar.showSnackbar(text) }
    }

    fun openWith(item: FileItem, opener: Opener) {
        when (opener) {
            Opener.APK_VIEWER -> openDialog = OpenDialog.Apk(item.path)
            Opener.SPLIT_APK_INSTALLER -> openDialog = OpenDialog.SplitInstall(item.path)
            Opener.ARCHIVE_VIEWER -> stack.push(Route.Archive(item.path))
            Opener.TEXT_EDITOR -> stack.push(Route.Editor(item.path))
            Opener.MARKDOWN_VIEWER -> stack.push(Route.Markdown(item.path))
            Opener.NINE_PATCH_EDITOR -> stack.push(Route.NinePatch(item.path))
            Opener.SIGNING_KEY -> openDialog = OpenDialog.ImportKey(item.path)
            Opener.HEX_EDITOR -> stack.push(Route.Hex(item.path))
            Opener.IMAGE_VIEWER -> stack.push(Route.Image(item.path))
            Opener.VIDEO_PLAYER -> stack.push(Route.Video(item.path))
            Opener.MUSIC_PLAYER -> openDialog = OpenDialog.Music(item.path)
            Opener.FONT_VIEWER -> stack.push(Route.Font(item.path))
            Opener.PDF_READER -> stack.push(Route.Pdf(item.path, null))
            Opener.DOCUMENT_VIEWER -> stack.push(Route.Document(item.path))
            Opener.DEX_EDITOR -> stack.push(Route.Dex(item.path))
            Opener.ARSC_EDITOR -> stack.push(Route.Arsc(item.path, null))
        }
    }

    fun openFile(item: FileItem) {
        when (val target = OpenResolver.resolve(item, settings.openDefaults)) {
            null -> openDialog = OpenDialog.OpenWith(item)
            is OpenTarget.BuiltIn -> openWith(item, target.opener)
            is OpenTarget.App ->
                if (!IntentUtils.openIn(context, item, target.packageName, target.activity)) openDialog = OpenDialog.OpenWith(item)
        }
    }

    fun locate(folder: String, reveal: String?) {
        skipNextFilesRefresh = route != Route.Files
        stack.clear()
        openDialog = null
        vm.showInFolder(vm.state.value.active, folder, reveal)
    }

    // v6.9：判断路径是否落在某个可移动卷内（U 盘 / SD 卡）
    fun isVolumePath(path: String): Boolean =
        removableVolumes.any { path == it.path || path.startsWith(it.path.trimEnd('/') + "/") }

    // v6.9：打开可移动卷——已有该卷标签就切过去，否则另开标签，绝不覆盖「本地存储」标签
    fun openVolumeTab(path: String) {
        val existing = vm.state.value.windowTabs.firstOrNull {
            it.path == path || it.path.startsWith(path.trimEnd('/') + "/")
        }
        if (existing != null) {
            vm.switchTab(existing.id)
            vm.openPath(vm.state.value.active, path)
        } else {
            vm.openInNewTab(vm.state.value.active, path)
        }
    }

    val actions = ShellActions(
        push = { stack.push(it) },
        pop = { stack.pop() },
        replace = { stack.replace(it) },
        openFile = { openFile(it) },
        openWith = { openDialog = OpenDialog.OpenWith(it) },
        openWithOpener = { item, opener -> openWith(item, opener) },
        signApk = { openDialog = OpenDialog.SignApk(it) },
        locate = { folder, reveal -> locate(folder, reveal) },
        finish = onIncomingDone,
        switchTab = { r -> stack.switchTab(r) },
        openVault = {
            skipNextFilesRefresh = route != Route.Files
            stack.clear()
            vm.openVault()
        },
        openDrawer = { scope.launch { drawerState.open() } },
        goFolder = { path ->
            skipNextFilesRefresh = route != Route.Files
            vm.openPath(vm.state.value.active, path)
            scope.launch { drawerState.close() }
            stack.clear()
        },
        // v6.1：首页分类 → 在当前文件标签启动全盘类型筛选
        openKindFilter = { kind ->
            skipNextFilesRefresh = route != Route.Files
            vm.openKindFilter(vm.state.value.active, kind)
            scope.launch { drawerState.close() }
            stack.clear()
        },
        openRemote = { c ->
            skipNextFilesRefresh = route != Route.Files
            // v5.1：网络存储与本地目录同为顶部标签，打开连接时另开标签而非覆盖当前位置
            vm.openInNewTab(vm.state.value.active, RemoteUri.of(c.id, c.initialPath))
            scope.launch { drawerState.close() }
            stack.clear()
        },
        // v6.9：首页「内部存储」卡片主体 → 定位到本地存储标签并打开根目录
        openLocalRoot = {
            skipNextFilesRefresh = route != Route.Files
            val localTab = vm.state.value.windowTabs.firstOrNull {
                !RemoteUri.isRemote(it.path) && !isVolumePath(it.path) &&
                    (it.path == root || it.path.startsWith(root.trimEnd('/') + "/"))
            }
            if (localTab != null) {
                if (localTab.id != vm.state.value.activeTabId) vm.switchTab(localTab.id)
                vm.openPath(vm.state.value.active, root)
            } else {
                vm.openInNewTab(vm.state.value.active, root)
            }
            scope.launch { drawerState.close() }
            stack.clear()
        },
        // v6.9：U 盘 / SD 卡独立成标签
        openVolume = { path ->
            skipNextFilesRefresh = route != Route.Files
            openVolumeTab(path)
            scope.launch { drawerState.close() }
            stack.clear()
        },
    )

    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }
    BackHandler(
        // 抽屉打开时不要抢返回键——先让抽屉关闭。这个兜底注册在抽屉 BackHandler 之后、
        // 优先级更高，所以必须显式排除抽屉打开的情况，否则按返回会把页面 pop 掉而抽屉还开着。
        enabled = !drawerState.isOpen && (
            route is Route.Settings || route == Route.Mine || route == Route.StorageAnalysis ||
                route == Route.Home ||
                route is Route.Customize || route == Route.RecycleBin || route is Route.Search || route is Route.ApkInfo ||
                route == Route.ColorPicker
            ),
    ) {
        stack.pop()
    }

    fun go(path: String) {
        skipNextFilesRefresh = route != Route.Files
        // 可移动卷走独立标签，避免覆盖当前本地存储标签
        if (isVolumePath(path)) openVolumeTab(path) else vm.openPath(vm.state.value.active, path)
        scope.launch { drawerState.close() }
        stack.clear()
    }

    // v5.9：跟手横滑——slideX 实时跟随手指偏移内容区，松手吸附切换（像左侧栏那样拖到哪跟到哪）
    var slideX by remember { mutableFloatStateOf(0f) }
    val slideAnim = remember { Animatable(0f) }
    var contentWidth by remember { mutableIntStateOf(1) }
    val density = LocalDensity.current
    val drawerWidthPx = with(density) { dev.cluvex.strata.ui.NovaDrawerWidth.toPx() }.coerceAtLeast(1f)
    // v5.8：标签切换方向（1=切到右侧标签，-1=切到左侧标签）
    var tabSlideDir by remember { mutableIntStateOf(1) }
    // v6.12：邻页预热——左右邻页提前组合好并留在组合里，滑过去时首帧就是完整画面。
    // 稍等一拍再预热，避免启动瞬间就去组合首页（它有自己的全盘扫描）与相邻标签。
    var warmed by remember { mutableStateOf(false) }
    var lastActiveIndex by remember { mutableIntStateOf(1) }
    // v6.13 兜底：抽屉一打开，内容区必须归位。万一上一次手势把内容留在两页中间，
    // 这里顺手复位，避免"卡在半页"的状态一直留着。
    LaunchedEffect(drawerState.isOpen) {
        if (drawerState.isOpen && slideX != 0f) {
            slideAnim.snapTo(0f)
            slideX = 0f
        }
    }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(400)
        warmed = true
    }

    // 把内容区平滑滑到目标 x（松手吸附 / 点击标签时调用）
    suspend fun glideTo(target: Float, durationMs: Int = 220) {
        slideAnim.snapTo(slideX)
        // 减少动画时直接到位，不做缓动
        if (reducedMotion) {
            slideX = target
            slideAnim.snapTo(target)
            return
        }
        slideAnim.animateTo(target, tween(durationMs, easing = EaseOut)) { slideX = value }
    }

    // v5.3：统一标签切换——首页与本地/网络文件标签平级，左右切换都走这里
    fun selectTab(id: Long) {
        val curIdx = if (route == Route.Home) 0 else shellTabs.indexOfFirst { it.id == vm.activeTabIdNow } + 1
        val toIdx = if (id == HOME_TAB_ID) 0 else shellTabs.indexOfFirst { it.id == id } + 1
        if (curIdx >= 0 && toIdx >= 0) tabSlideDir = if (toIdx > curIdx) 1 else -1
        if (id == HOME_TAB_ID) {
            if (route != Route.Home) stack.switchTab(Route.Home)
            return
        }
        if (route != Route.Files) {
            // 从首页（或其它页）切回某个文件标签：先回到 Files，跳过随后的自动刷新以免覆盖标签导航
            skipNextFilesRefresh = true
            stack.clear()
        }
        vm.switchTab(id)
    }

    // 点击标签时的跟手式动画切换：当前页滑出 → 换页 → 新页滑入
    fun selectTabAnimated(id: Long) {
        val curIdx = if (route == Route.Home) 0 else shellTabs.indexOfFirst { it.id == vm.activeTabIdNow } + 1
        val toIdx = if (id == HOME_TAB_ID) 0 else shellTabs.indexOfFirst { it.id == id } + 1
        if (curIdx < 0 || toIdx < 0 || curIdx == toIdx) return
        val dir = if (toIdx > curIdx) 1 else -1
        tabSlideDir = dir
        scope.launch {
            // 邻页还没组合（刚启动就点了标签）：先补上邻页，等它落到画面上再滑，
            // 否则 150ms 的滑动过程里邻页位置是空的
            if (!warmed) {
                warmed = true
                kotlinx.coroutines.delay(40)
            }
            val w = contentWidth.toFloat()
            // 滑到邻页占满屏（邻页此时已真实渲染，跟手可见）
            glideTo(-dir * w, 150)
            // 切换后位移归零：新页正好在邻页刚才的位置，视觉无缝衔接
            selectTab(id)
            slideAnim.snapTo(0f)
            slideX = 0f
        }
    }

    fun newTabFromAnywhere() {
        if (route != Route.Files) {
            skipNextFilesRefresh = true
            stack.clear()
        }
        vm.newTab()
    }

    // v5.7：文件页「更多」菜单的动作桥，ExplorerScreen 填入回调，顶栏点击时读取
    val menuController = remember { dev.cluvex.strata.ui.ExplorerMenuController() }

    // 预取标签文案：buildList 的 lambda 不是 @Composable 作用域，不能在里面直接调 stringResource
    val homeTabLabel = stringResource(R.string.nova_home)
    val localTabLabel = stringResource(R.string.nova_tab_local)
    val navTabBar = NavTabBarState(
        tabs = buildList {
            add(NavTab(HOME_TAB_ID, homeTabLabel, NavTab.Kind.HOME, closable = false))
            shellTabs.forEach { tab ->
                val path = tab.path
                val remote = RemoteUri.isRemote(path)
                val volume = removableVolumes.firstOrNull { path == it.path || path.startsWith(it.path.trimEnd('/') + "/") }
                // v5.11：标签名固定为类型名——本地统一「本地存储」，网络用连接名，不再随进入的目录变化
                // v6.9：可移动卷（U 盘 / SD 卡）显示卷名并单独成标签，不再挤占「本地存储」
                val label = when {
                    remote -> RemoteUri.name(path).ifEmpty { tab.label }
                    volume != null -> volume.label
                    else -> localTabLabel
                }
                val kind = when {
                    remote -> NavTab.Kind.REMOTE
                    volume != null -> NavTab.Kind.REMOVABLE
                    else -> NavTab.Kind.LOCAL
                }
                add(NavTab(tab.id, label, kind, closable = true))
            }
        },
        activeId = if (route == Route.Home) HOME_TAB_ID else vm.activeTabIdNow,
        onSelect = ::selectTabAnimated,
        onClose = { id -> vm.closeTab(id) },
    )

    NovaModalDrawer(
        state = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerShape = RoundedCornerShape(topEnd = 40.dp, bottomEnd = 40.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                fun push(r: Route) {
                    scope.launch { drawerState.close() }
                    stack.push(r)
                }
                StrataDrawerContent(
                    root = root,
                    rootMode = settings.rootAccess,
                    bookmarks = sidebarBookmarks,
                    storages = storages,
                    open = drawerState.targetValue == DrawerValue.Open,
                    closed = drawerState.currentValue == DrawerValue.Closed && drawerState.targetValue == DrawerValue.Closed,
                    actions = DrawerActions(
                        onShortcut = ::go,
                        onBookmark = { b ->
                            skipNextFilesRefresh = route != Route.Files
                            vm.openBookmark(vm.state.value.active, b)
                            scope.launch { drawerState.close() }
                            stack.clear()
                        },
                        onRecycleBin = { push(Route.RecycleBin) },
                        onApps = { push(Route.Apps) },
                        onNetwork = { push(Route.Remote) },
                        onStorage = { c ->
                            skipNextFilesRefresh = route != Route.Files
                            vm.openInNewTab(vm.state.value.active, RemoteUri.of(c.id, c.initialPath))
                            scope.launch { drawerState.close() }
                            stack.clear()
                        },
                        onLanguages = { push(Route.Languages) },
                        onSettings = { push(Route.Settings()) },
                        onShare = { push(Route.Share) },
                        onColorPicker = { push(Route.ColorPicker) },
                        onSigningKeys = { push(Route.SigningKeys) },
                        onPlugins = { push(Route.Plugins) },
                        onStorageAnalysis = { push(Route.StorageAnalysis) },
                        onHome = { push(Route.Home) },
                        onFiles = {
                            scope.launch { drawerState.close() }
                            stack.clear()
                        },
                        onMine = { push(Route.Mine) },
                        onVault = {
                            skipNextFilesRefresh = route != Route.Files
                            vm.openVault()
                            scope.launch { drawerState.close() }
                            stack.clear()
                        },
                    ),
                )
            }
        },
    ) {
        // v5.5：标签栏提升到应用顶层、全局唯一一条——首页/本地/网络位置完全一致。
        // 仅在主导航页（文件页 / 首页）显示；进入文件查看器等子页面时隐藏，让内容全屏。
        val showNavTabs = route == Route.Files || route == Route.Home
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            if (showNavTabs) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .background(MaterialTheme.colorScheme.surface),
                ) {
                    dev.cluvex.strata.ui.MainTopBar(
                        tabs = navTabBar,
                        controller = menuController.takeIf { route == Route.Files },
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onSearch = {
                            val path = if (route == Route.Home) vm.rootPath else shellActivePath
                            // 网络存储不支持本地全盘搜索：与底栏/更多菜单入口保持一致，避免进了搜索页却永远无结果
                            if (RemoteUri.isRemote(path)) message(tr(R.string.explorer_search_local_only))
                            else stack.push(Route.Search(path))
                        },
                        showMore = route == Route.Files,
                    )
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    )
                }
            }
            // 内容区：跟手横滑——拖动时页面实时跟随手指（像侧栏那样），松手吸附到相邻标签
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .then(if (showNavTabs) Modifier.consumeWindowInsets(WindowInsets.statusBars) else Modifier)
                    .onGloballyPositioned { contentWidth = it.size.width.coerceAtLeast(1) }
                    .pointerInput(if (showNavTabs) navTabBar.tabs.map { it.id } else null, if (showNavTabs) navTabBar.activeId else -999L) {
                        if (showNavTabs) {
                            val atHome = navTabBar.activeId == HOME_TAB_ID
                            // v6.13：一次手势只归一目标。此前是「逐帧」判断归谁，
                            // 于是「首页右滑拉开抽屉后再反手拖回」会出现：抽屉先关闭，
                            // 多出来的位移转去平移标签，松手却又按抽屉手势提前返回——
                            // 内容区就永久停在两个标签中间。现在第一个位移就定身份，中途不换。
                            var drawerDrivenHere = false
                            var pagerDrivenHere = false
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    drawerDrivenHere = false
                                    pagerDrivenHere = false
                                    // 刚到启动就开划：立刻补上邻页，避免边缘露空
                                    warmed = true
                                },
                                onHorizontalDrag = { _, amount ->
                                    if (!drawerDrivenHere && !pagerDrivenHere) {
                                        drawerDrivenHere = drawerState.progress > 0.001f || (atHome && amount > 0f)
                                        pagerDrivenHere = !drawerDrivenHere
                                    }
                                    if (drawerDrivenHere) {
                                        // 抽屉跟手从左侧滑出/收回，内容区完全不动
                                        drawerState.snap(drawerState.progress + amount / drawerWidthPx)
                                        return@detectHorizontalDragGestures
                                    }
                                    // 其它标签之间：页面跟手平移
                                    val w = contentWidth.toFloat()
                                    slideX = (slideX + amount).coerceIn(-w, w)
                                },
                                onDragEnd = {
                                    if (drawerDrivenHere) {
                                        // 抽屉跟手结束 → 按 50% 吸附开/关
                                        scope.launch { if (drawerState.isOpen) drawerState.open() else drawerState.close() }
                                        // 兜底：内容区若被带偏过也一并归位
                                        if (slideX != 0f) scope.launch { glideTo(0f, 160) }
                                        return@detectHorizontalDragGestures
                                    }
                                    if (pagerDrivenHere.not()) return@detectHorizontalDragGestures
                                    val w = contentWidth.toFloat()
                                    val off = slideX
                                    // 140f 原本是「像素」，未按密度换算；高密度屏上实际只有 ~47dp，
                                    // 轻轻一划就误触切标签。这里改成 140dp 对应的像素值。
                                    val threshold = (w * 0.22f).coerceAtMost(with(density) { 140.dp.toPx() })
                                    val tabs = navTabBar.tabs
                                    val current = tabs.indexOfFirst { it.id == navTabBar.activeId }
                                    val next = if (off < -threshold) tabs.getOrNull(current + 1) else if (off > threshold) tabs.getOrNull(current - 1) else null
                                    if (next != null) {
                                        // 吸附：继续滑到邻页占满屏，切换后位移归零即无缝
                                        tabSlideDir = if (off < 0f) 1 else -1
                                        scope.launch {
                                            slideAnim.snapTo(slideX)
                                            slideAnim.animateTo(if (off < 0f) -w else w, tween(160, easing = EaseOut)) { slideX = value }
                                            selectTab(next.id)
                                            slideAnim.snapTo(0f)
                                            slideX = 0f
                                        }
                                    } else {
                                        // 未达阈值 → 回弹
                                        scope.launch { glideTo(0f, 180) }
                                    }
                                },
                                onDragCancel = {
                                    if (drawerDrivenHere) {
                                        scope.launch { drawerState.close() }
                                        if (slideX != 0f) scope.launch { glideTo(0f, 160) }
                                    } else {
                                        scope.launch { glideTo(0f, 160) }
                                    }
                                },
                            )
                        }
                    },
            ) {
                // v6.12：标签页「常驻三页」结构——当前页与左右邻页一直留在组合里，
                // 切换标签只改变图层位移，内容不重建，所以不会再出现整页闪一下。
                val tabRefs = remember(shellTabs) {
                    buildList {
                        add(TabRef("page-home", HOME_TAB_ID, true))
                        // 启动瞬间还没有窗口标签：先给当前文件页占个位置，ensureTabs 之后自然接上
                        if (shellTabs.isEmpty()) add(TabRef("tab-0", 0L, false))
                        else shellTabs.forEach { add(TabRef("tab-${it.id}", it.id, false)) }
                    }
                }
                // 活动页下标：首页恒为 0，其后依次是文件标签。读同步镜像，避免比窗格数据晚一帧。
                val onMainTab = route == Route.Files || route == Route.Home
                val computedIndex = when {
                    route == Route.Home -> 0
                    shellTabs.isEmpty() -> 1
                    else -> shellTabs.indexOfFirst { it.id == vm.activeTabIdNow }.let { if (it >= 0) it + 1 else 1 }
                }
                // 打开子页（设置/查看器）时沿用最后停留的那一页，返回时底下还是它，
                // 不会在子页滑出的动画里露出别的标签
                val activeIndex = if (onMainTab) computedIndex else lastActiveIndex
                SideEffect { if (onMainTab) lastActiveIndex = activeIndex }
                // 每个标签一份滚动记忆：邻页预览与真实页共用，切换时保持同一位置
                val tabScrollMemories = remember { HashMap<Long, HashMap<String, Pair<Int, Int>>>() }
                fun scrollMemoryFor(tabId: Long) = tabScrollMemories.getOrPut(tabId) { HashMap() }

                // 邻页不能触发任何导航，统一用空回调（显式标类型，避免被推断成 Any）
                val noop: () -> Unit = {}
                val noopFile: (FileItem) -> Unit = {}
                val noopPath: (String) -> Unit = {}
                val noopPair: (FileItem, FileItem) -> Unit = { _, _ -> }
                val noopOpener: (FileItem, Opener) -> Unit = { _, _ -> }
                val noopKind: (dev.cluvex.strata.core.util.FileKind) -> Unit = {}
                val noopRemote: (RemoteConnection) -> Unit = {}
                val noopCustomize: (ToolbarTab) -> Unit = {}
                // v6.16：邻页预览只在宽屏出现。窄屏一屏只放得下一页，滑过来露出的
                // 那一小条邻页内容既看不清也帮不上忙——这里只滑当前页，邻页位置留底色；
                // 宽屏（平板、手机横屏，≥600dp）有空间同时看到两页，才继续画邻页画面。
                val wideWindow = LocalConfiguration.current.screenWidthDp >= 600

                // 单个标签页：active 时是全功能真实页，否则是同布局的只读预览。
                // 两种状态共用同一个调用点，所以「激活」只是参数变化，组合不会被丢弃重建。
                @Composable
                fun TabPage(ref: TabRef, active: Boolean) {
                    saveable.SaveableStateProvider(ref.key) {
                        if (ref.isHome) {
                            HomeScreen(
                                app = context.applicationContext as android.app.Application,
                                onOpenDrawer = if (active) actions.openDrawer else noop,
                                onOpenSearch = if (active) ({ actions.push(Route.Search(vm.rootPath)) }) else noop,
                                onOpenStorageAnalysis = if (active) ({ actions.push(Route.StorageAnalysis) }) else noop,
                                onOpenLocalRoot = if (active) actions.openLocalRoot else noop,
                                onOpenVolume = if (active) actions.openVolume else noopPath,
                                onOpenFile = if (active) actions.openFile else noopFile,
                                onOpenKind = if (active) actions.openKindFilter else noopKind,
                                onOpenRemote = if (active) actions.openRemote else noopRemote,
                                onManageRemote = if (active) ({ actions.push(Route.Remote) }) else noop,
                                onBack = if (active) actions.pop else noop,
                                remoteConnections = storages,
                                // 邻页不能抢返回键（drawerOpen=true 关掉它的 BackHandler），
                                // 有子页压在上面时也让给子页
                                drawerOpen = if (active) drawerState.isOpen || !onMainTab else true,
                                navTabBar = null,
                                // 平级标签的动效由跟手滑动承担，不再叠一层淡入（否则滑到位会闪一下）
                                animateEnter = false,
                            )
                        } else {
                            // 邻页一律按快照组合：即使窄屏不绘制它，组合也留在那儿，
                            // 成为当前页时只翻 alpha，不用重建列表（不会闪）
                            val snap = if (active) null else vm.snapshotFor(ref.tabId)
                            if (!active && snap == null) {
                                // 还没打开过的标签没有画面，先铺底色，避免错显成当前页
                                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
                            } else {
                                ExplorerScreen(
                                    vm = vm,
                                    onOpenFile = if (active) ({ openFile(it) }) else noopFile,
                                    onOpenWithOpener = if (active) ({ item, opener -> openWith(item, opener) }) else noopOpener,
                                    onOpenWith = if (active) ({ openDialog = OpenDialog.OpenWith(it) }) else noopFile,
                                    onCompare = if (active) ({ a, b -> stack.push(Route.Compare(a.path, b.path)) }) else noopPair,
                                    onOpenSearch = if (active) ({ stack.push(Route.Search(it)) }) else noopPath,
                                    onOpenDrawer = if (active) ({ scope.launch { drawerState.open() }; Unit }) else noop,
                                    onOpenHome = if (active) ({ stack.push(Route.Home) }) else noop,
                                    onCustomize = if (active) ({ tab -> stack.push(Route.Customize(tab)) }) else noopCustomize,
                                    drawerOpen = if (active) drawerState.isOpen || !onMainTab else true,
                                    appSnackbar = if (active) snackbar else null,
                                    bottomInset = if (showBottomNav) dev.cluvex.strata.ui.nova.NovaNavHeight else 0.dp,
                                    navTabBar = null,
                                    showTabBar = false,
                                    menuController = if (active) menuController else null,
                                    previewPane = snap,
                                    previewActive = if (snap != null) Pane.LEFT else null,
                                    scrollMemory = scrollMemoryFor(ref.tabId),
                                )
                            }
                        }
                    }
                }

                Box(
                    Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    // 三页并排：当前页停在 0，左右邻页各在一屏之外。
                    // 预热后再加邻页，避免启动瞬间就把首页/邻标签也组合起来。
                    tabRefs.forEachIndexed { index, ref ->
                        val rel = index - activeIndex
                        if (rel == 0 || (warmed && rel >= -1 && rel <= 1)) {
                            key(ref.key) {
                                val width = contentWidth.toFloat()
                                Box(
                                    Modifier.fillMaxSize().graphicsLayer {
                                        val offset = slideX + rel * width
                                        translationX = offset
                                        val offscreen = kotlin.math.abs(offset) >= width - 0.5f
                                        // 窄屏的非当前页一律不绘制（组合仍在，见上面的 snap）；
                                        // 成为当前页时只翻 alpha，不用重建内容
                                        alpha = if (offscreen || (!wideWindow && rel != 0)) 0f else 1f
                                    },
                                ) {
                                    TabPage(ref = ref, active = rel == 0)
                                }
                            }
                        }
                    }
                    // 子页层压在上面：标签页始终留在底下，进出子页都不会重建列表
                    val topEntry = stack.top?.takeIf { it.route != Route.Home }
                    AnimatedContent(
                        targetState = topEntry,
                        contentKey = { it?.key ?: -1L },
                        transitionSpec = {
                            if (targetState != null) {
                                // 进入子页：从右侧轻微滑入 + 淡入
                                (
                                    fadeIn(motion.defaultEffectsSpec()) +
                                        slideInHorizontally(motion.defaultSpatialSpec()) { w -> side * w / 12 }
                                    ).togetherWith(
                                    fadeOut(motion.fastEffectsSpec()) +
                                        slideOutHorizontally(motion.defaultSpatialSpec()) { w -> -side * w / 16 }
                                )
                            } else {
                                // 返回：向右轻微滑出，露出底下的标签页
                                fadeIn(motion.fastEffectsSpec()).togetherWith(
                                    slideOutHorizontally(motion.defaultSpatialSpec()) { w -> side * w / 12 } +
                                        fadeOut(motion.defaultEffectsSpec())
                                )
                            }
                        },
                        label = "route",
                    ) { entry ->
                        if (entry != null) {
                            DisposableEffect(entry) {
                                onDispose {
                                    if (!stack.contains(entry)) {
                                        entry.viewModelStore.clear()
                                        saveable.removeState(entry.key)
                                    }
                                }
                            }
                            saveable.SaveableStateProvider(entry.key) {
                                CompositionLocalProvider(LocalViewModelStoreOwner provides entry) {
                                    Surface(
                                        Modifier
                                            .fillMaxSize()
                                            .padding(bottom = if (showBottomNav) dev.cluvex.strata.ui.nova.NovaNavHeight else 0.dp),
                                        color = MaterialTheme.colorScheme.background,
                                    ) {
                                        Screen(
                                            entry.route, settings, settingsRepo, vm, actions, storages,
                                            navTabBar = null,
                                            drawerOpen = drawerState.isOpen,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                SnackbarHost(
                    snackbar,
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (showBottomNav) dev.cluvex.strata.ui.nova.NovaNavHeight else 0.dp)
                        .navigationBarsPadding(),
                )
            }
        }
    }

    val policy = InstallPolicy(
        rootMode = settings.rootAccess,
        installWithRoot = settings.installWithRoot,
        verifyFirst = settings.verifyBeforeInstall,
    )
    when (val d = openDialog) {
        null -> Unit
        is OpenDialog.Apk -> ApkDialog(
            path = d.path,
            policy = policy,
            actions = ApkDialogActions(
                onView = { stack.push(Route.Archive(d.path)) },
                onSign = { openDialog = OpenDialog.SignApk(FileItem.of(File(d.path))) },
                onDetails = { openDialog = null; stack.push(Route.ApkInfo(d.path)) },
                onDexTools = { openDialog = null; stack.push(Route.Dex(d.path)) },
                onGoTo = { folder, reveal -> locate(folder, reveal) },
                onMessage = ::message,
            ),
            onDismiss = { openDialog = null },
        )
        is OpenDialog.SplitInstall -> SplitInstallDialog(
            path = d.path,
            policy = policy,
            onView = { stack.push(Route.Archive(d.path)) },
            onDismiss = { openDialog = null },
        )
        is OpenDialog.OpenWith -> OpenWithDialog(
            item = d.item,
            onBuiltIn = { opener -> openDialog = null; openWith(d.item, opener) },
            onApp = { target, mime ->
                openDialog = null
                if (!IntentUtils.openIn(context, d.item, target.packageName, target.activity, mime)) message(tr(R.string.ui_open_in_app_failed))
            },
            onSetDefault = { target ->
                val ext = d.item.extension
                scope.launch { settingsRepo.setOpenDefault(ext, target) }
                message(if (ext.isEmpty()) tr(R.string.ui_default_no_extension) else tr(R.string.ui_default_for_ext, ext))
                openDialog = null
                when (target) {
                    is OpenTarget.BuiltIn -> openWith(d.item, target.opener)
                    is OpenTarget.App -> IntentUtils.openIn(context, d.item, target.packageName, target.activity)
                }
            },
            onDismiss = { openDialog = null },
        )
        is OpenDialog.Music -> MusicPlayerSheet(
            path = d.path,
            showHidden = settings.showHidden,
            onDismiss = { openDialog = null },
        )
        is OpenDialog.SignApk -> SignApkDialog(
            item = d.item,
            onConfirm = { request -> vm.signApk(d.item, request); openDialog = null },
            onDismiss = { openDialog = null },
        )
        is OpenDialog.ImportKey -> ImportKeyDialog(d.path) { result ->
            openDialog = null
            result?.let(::message)
        }
    }
}

@Composable
private fun Screen(
    r: Route,
    settings: StrataSettings,
    settingsRepo: SettingsRepository,
    vm: ExplorerViewModel,
    actions: ShellActions,
    storages: List<dev.cluvex.strata.core.remote.RemoteConnection> = emptyList(),
    navTabBar: NavTabBarState? = null,
    drawerOpen: Boolean = false,
) {
    when (r) {
        Route.Home -> {
            val context = androidx.compose.ui.platform.LocalContext.current
            HomeScreen(
                app = context.applicationContext as Application,
                onOpenDrawer = actions.openDrawer,
                onOpenSearch = { actions.push(Route.Search(vm.rootPath)) },
                onOpenStorageAnalysis = { actions.push(Route.StorageAnalysis) },
                onOpenLocalRoot = actions.openLocalRoot,
                onOpenVolume = actions.openVolume,
                onOpenFile = actions.openFile,
                onOpenKind = actions.openKindFilter,
                onOpenRemote = actions.openRemote,
                onManageRemote = { actions.push(Route.Remote) },
                remoteConnections = storages,
                onBack = actions.pop,
                drawerOpen = drawerOpen,
                navTabBar = navTabBar,
            )
        }
        Route.Files -> Unit
        Route.Mine -> dev.cluvex.strata.feature.mine.MineScreen(
            onOpenSettings = { actions.push(Route.Settings()) },
            // 外观 / 关于 直接展开对应分组，而不是都落到设置首页
            onOpenAppearance = { actions.push(Route.Settings(SettingsPage.APPEARANCE)) },
            onOpenRecycleBin = { actions.push(Route.RecycleBin) },
            onOpenApps = { actions.push(Route.Apps) },
            onOpenAnalysis = { actions.push(Route.StorageAnalysis) },
            onOpenVault = actions.openVault,
            onOpenAbout = { actions.push(Route.Settings(SettingsPage.ABOUT)) },
        )
        is Route.Settings -> {
            val s = rememberCoroutineScope()
            val rootState by RootManager.state.collectAsStateWithLifecycle()
            val explorer by vm.state.collectAsStateWithLifecycle()
            SettingsScreen(
                settings = settings,
                repo = settingsRepo,
                rootState = rootState,
                onRootAccess = { v -> s.launch { settingsRepo.setRootAccess(v && RootManager.request()) } },
                onOpenRecycleBin = { actions.push(Route.RecycleBin) },
                activeFolder = explorer.activePane.path,
                onBack = actions.pop,
                onOpenVault = actions.openVault,
                startPage = r.page,
            )
        }
        is Route.Customize -> {
            val s = rememberCoroutineScope()
            val rootState by RootManager.state.collectAsStateWithLifecycle()
            val explorer by vm.state.collectAsStateWithLifecycle()
            SettingsScreen(
                settings = settings,
                repo = settingsRepo,
                rootState = rootState,
                onRootAccess = { v -> s.launch { settingsRepo.setRootAccess(v && RootManager.request()) } },
                onOpenRecycleBin = { actions.push(Route.RecycleBin) },
                activeFolder = explorer.activePane.path,
                onBack = actions.pop,
                startPage = SettingsPage.TOOLBAR,
                startTab = r.tab,
            )
        }
        Route.RecycleBin -> RecycleBinScreen(
            onBack = actions.pop,
            onChanged = { vm.refreshAll() },
        )
        is Route.Editor -> {
            val s = rememberCoroutineScope()
            TextEditorScreen(
                path = r.path,
                onBack = actions.pop,
                rootEnabled = settings.rootAccess,
                prefs = settings.editor,
                onPrefs = { p -> s.launch { settingsRepo.setEditorPrefs(p) } },
                onOpenHex = { actions.replace(Route.Hex(r.path)) },
                onPreview = if (File(r.path).extension.lowercase() in OpenResolver.markdown) ({ actions.push(Route.Markdown(r.path)) }) else null,
            )
        }
        is Route.NinePatch -> NinePatchScreen(path = r.path, rootEnabled = settings.rootAccess, onBack = actions.pop)
        is Route.Markdown -> MarkdownScreen(
            path = r.path,
            rootEnabled = settings.rootAccess,
            onBack = actions.pop,
            onEdit = { actions.push(Route.Editor(r.path)) },
            onOpenLocal = { p ->
                if (File(p).extension.lowercase() in OpenResolver.markdown) actions.push(Route.Markdown(p)) else actions.openFile(FileItem.of(File(p)))
            },
        )
        is Route.Hex -> HexEditorScreen(path = r.path, onBack = actions.pop, rootEnabled = settings.rootAccess)
        is Route.ApkInfo -> ApkInfoScreen(
            path = r.path,
            onBack = actions.pop,
            onSign = { actions.signApk(FileItem.of(File(r.path))) },
        )
        is Route.Archive -> ArchiveScreen(
            path = r.path,
            otherPaneDir = vm.state.value.let { it.pane(it.inactive).path },
            actions = ArchiveActions(
                onBack = actions.pop,
                onOpenFile = { file -> actions.openFile(FileItem.of(file)) },
                onSignApk = { p -> actions.signApk(FileItem.of(File(p))) },
                onLocate = actions.locate,
                onOpenArsc = { archive, entry -> actions.push(Route.Arsc(archive, entry)) },
            ),
        )
        is Route.Image -> ImageViewerScreen(
            path = r.path,
            showHidden = settings.showHidden,
            onBack = actions.pop,
            onOpenWith = actions.openWith,
        )
        is Route.Video -> VideoPlayerScreen(path = r.path, showHidden = settings.showHidden, onBack = actions.pop)
        is Route.Font -> FontViewerScreen(path = r.path, onBack = actions.pop)
        is Route.Pdf -> PdfReaderScreen(
            source = ReaderSource(r.path, r.uri),
            rootEnabled = settings.rootAccess,
            onBack = if (r.external) actions.finish else actions.pop,
            onOpenWith = r.path?.let { p -> { actions.openWith(FileItem.of(File(p))) } },
        )
        is Route.Document -> dev.cluvex.strata.feature.document.DocumentReaderScreen(
            path = r.path,
            darkTheme = settings.appearance.themeMode == dev.cluvex.strata.core.model.ThemeMode.DARK ||
                (settings.appearance.themeMode == dev.cluvex.strata.core.model.ThemeMode.SYSTEM &&
                    androidx.compose.foundation.isSystemInDarkTheme()),
            onBack = actions.pop,
            onOpenWith = { actions.openWith(FileItem.of(File(r.path))) },
        )
        is Route.Dex -> DexScreen(
            path = r.path,
            onBack = actions.pop,
            onLocate = actions.locate,
            onSignApk = { p -> actions.signApk(FileItem.of(File(p))) },
        )
        is Route.Arsc -> ArscEditorScreen(
            path = r.path,
            entry = r.entry,
            rootEnabled = settings.rootAccess,
            onBack = actions.pop,
            onSignApk = { p -> actions.signApk(FileItem.of(File(p))) },
        )
        is Route.Compare -> CompareScreen(
            leftPath = r.left,
            rightPath = r.right,
            rootEnabled = settings.rootAccess,
            onBack = actions.pop,
        )
        Route.Languages -> LanguagesScreen(onBack = actions.pop)
        Route.ColorPicker -> ColorPickerScreen(onBack = actions.pop)
        Route.Share -> ShareScreen(
            currentFolder = vm.state.value.let { it.pane(it.active).path }.takeUnless { RemoteUri.isRemote(it) }
                ?: (android.os.Environment.getExternalStorageDirectory()?.path ?: "/storage/emulated/0"),
            onBack = actions.pop,
        )
        Route.SigningKeys -> SigningKeysScreen(
            exportDir = vm.state.value.let { it.pane(it.active).path }.takeUnless { RemoteUri.isRemote(it) }
                ?: (android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)?.path
                    ?: "/storage/emulated/0/Download"),
            onBack = actions.pop,
            onLocate = actions.locate,
        )
        Route.Plugins -> PluginsScreen(onBack = actions.pop)
        Route.StorageAnalysis -> dev.cluvex.strata.feature.analysis.AnalysisScreen(onBack = actions.pop)
        Route.Remote -> RemoteScreen(
            onBack = actions.pop,
            onOpenLocalFile = { actions.openFile(FileItem.of(File(it))) },
            onLocate = actions.locate,
            localDir = vm.state.value.let { it.pane(it.active).path },
        )
        Route.Apps -> {
            val s = rememberCoroutineScope()
            AppsScreen(
                extractDir = settings.apkExtractDir,
                namePattern = settings.apkNamePattern,
                actions = AppsActions(
                    onBack = actions.pop,
                    onOpenApk = { p -> actions.openWithOpener(FileItem.of(File(p)), Opener.APK_VIEWER) },
                    onLocate = actions.locate,
                    onExtractSettings = { d, p -> s.launch { settingsRepo.setApkExtraction(d, p) } },
                ),
            )
        }
        is Route.Search -> SearchScreen(
            root = r.root,
            onBack = actions.pop,
            onOpenItem = { item ->
                if (item.isDirectory) actions.locate(item.path, null) else actions.openFile(item)
            },
        )
    }
}

@Composable
private fun PermissionScreen(onGrant: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ExpressiveHero(art = Art.WELCOME, size = 200.dp)
            Text(
                stringResource(R.string.ui_storage_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.ui_storage_body),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onGrant) { Text(stringResource(R.string.ui_storage_grant)) }
        }
    }
}
