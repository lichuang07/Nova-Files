package dev.cluvex.strata.feature.explorer

import dev.cluvex.strata.core.i18n.separator
import dev.cluvex.strata.feature.vault.VaultSetupDialog
import dev.cluvex.strata.feature.vault.VaultUnlockDialog
import android.app.Activity
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ManageSearch
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.cluvex.strata.R
import dev.cluvex.strata.core.i18n.tr
import dev.cluvex.strata.core.fs.Mounts
import dev.cluvex.strata.core.data.sortFor
import dev.cluvex.strata.core.model.FolderSorts
import dev.cluvex.strata.core.archive.ArchiveFormat
import dev.cluvex.strata.core.fs.Conflict
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.core.open.Opener
import dev.cluvex.strata.core.remote.RemoteProtocol
import dev.cluvex.strata.core.remote.RemoteUri
import dev.cluvex.strata.core.termux.Project
import dev.cluvex.strata.core.termux.TermuxProjects
import dev.cluvex.strata.core.util.FileKind
import dev.cluvex.strata.core.util.FileKinds
import dev.cluvex.strata.core.util.IntentUtils
import dev.cluvex.strata.feature.explorer.dnd.DragLayer
import dev.cluvex.strata.feature.explorer.dnd.FileDragState
import dev.cluvex.strata.feature.explorer.dnd.LocalFileDrag
import dev.cluvex.strata.feature.explorer.dnd.dragHost
import dev.cluvex.strata.feature.apk.SignApkDialog
import dev.cluvex.strata.feature.explorer.components.BatchRenameDialog
import dev.cluvex.strata.feature.explorer.components.BookmarkActions
import dev.cluvex.strata.feature.explorer.components.BookmarksSheet
import dev.cluvex.strata.feature.explorer.components.BottomBarActions
import dev.cluvex.strata.feature.explorer.components.ChecksumDialog
import dev.cluvex.strata.feature.explorer.components.CreateArchiveDialog
import dev.cluvex.strata.feature.explorer.components.CreateLinkDialog
import dev.cluvex.strata.feature.explorer.components.DeleteDialog
import dev.cluvex.strata.feature.explorer.components.EncryptDialog
import dev.cluvex.strata.feature.explorer.components.ExplorerBottomBar
import dev.cluvex.strata.feature.explorer.components.InputDialog
import dev.cluvex.strata.feature.explorer.components.InputSelection
import dev.cluvex.strata.feature.explorer.components.ItemActionSheet
import dev.cluvex.strata.feature.explorer.components.ItemActions
import dev.cluvex.strata.feature.explorer.components.MergeDialog
import dev.cluvex.strata.feature.explorer.components.PaneColumn
import dev.cluvex.strata.feature.explorer.components.PasswordDialog
import dev.cluvex.strata.feature.explorer.components.SortSheet
import dev.cluvex.strata.feature.explorer.components.SplitDialog
import dev.cluvex.strata.feature.explorer.components.TaskOverlay
import dev.cluvex.strata.feature.explorer.components.TransferDialog
import dev.cluvex.strata.feature.props.PropertiesSheet
import dev.cluvex.strata.feature.remote.HostKeyChangedDialog
import dev.cluvex.strata.feature.remote.StoragePasswordDialog
import dev.cluvex.strata.feature.settings.ToolbarTab
import dev.cluvex.strata.feature.termux.NewProjectSheet
import dev.cluvex.strata.feature.termux.ProjectRunSheet
import dev.cluvex.strata.feature.termux.TerminalGate
import dev.cluvex.strata.feature.termux.TermuxViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface Dialog {
    data object None : Dialog
    data class NewFolder(val pane: Pane) : Dialog
    data class NewFile(val pane: Pane) : Dialog
    data object Delete : Dialog
    data object Sort : Dialog
    data object Windows : Dialog
    data object Bookmarks : Dialog
    data class CreateArchive(val pane: Pane, val items: List<FileItem>) : Dialog
    data class BatchRename(val pane: Pane, val items: List<FileItem>) : Dialog
    data class CreateLink(val pane: Pane, val items: List<FileItem>) : Dialog
    data class Split(val pane: Pane, val item: FileItem) : Dialog
    data class Merge(val pane: Pane, val items: List<FileItem>) : Dialog
    data class Encrypt(val pane: Pane, val item: FileItem) : Dialog
    data class Decrypt(val pane: Pane, val item: FileItem) : Dialog
    data class SignApk(val item: FileItem) : Dialog
    data class Transfer(val move: Boolean) : Dialog
    data class JumpTo(val pane: Pane) : Dialog
    data class Rename(val pane: Pane, val item: FileItem) : Dialog
    data class ItemSheet(val pane: Pane, val item: FileItem) : Dialog
    data class Checksum(val item: FileItem) : Dialog
    data class Properties(val items: List<FileItem>) : Dialog
    data class NewProject(val dir: String) : Dialog
    data class RunProject(val project: Project) : Dialog
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorerScreen(
    vm: ExplorerViewModel,
    onOpenFile: (FileItem) -> Unit,
    onOpenWithOpener: (FileItem, Opener) -> Unit,
    onOpenWith: (FileItem) -> Unit,
    onCompare: (FileItem, FileItem) -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenHome: () -> Unit = {},
    onCustomize: (ToolbarTab) -> Unit = {},
    drawerOpen: Boolean = false,
    appSnackbar: SnackbarHostState? = null,
    bottomInset: androidx.compose.ui.unit.Dp = 0.dp,
    navTabBar: dev.cluvex.strata.ui.NavTabBarState? = null,
    showTabBar: Boolean = true,
    menuController: dev.cluvex.strata.ui.ExplorerMenuController? = null,
    // v6.11：双页滑动的邻页预览——用指定窗格快照渲染只读邻页（不注册返回键、不处理消息）
    previewPane: PaneState? = null,
    previewActive: Pane? = null,
    // v6.11：外部可注入滚动记忆，让邻页预览与真实页共享同一份滚动位置
    scrollMemory: MutableMap<String, Pair<Int, Int>>? = null,
) {
    val rawUi by vm.state.collectAsStateWithLifecycle()
    val preview = previewPane != null
    // 预览模式下把快照装进指定窗格，其余逻辑原样复用
    val ui = if (previewPane == null) rawUi else rawUi.copy(
        left = if (previewActive != Pane.RIGHT) previewPane else rawUi.left,
        right = if (previewActive == Pane.RIGHT) previewPane else rawUi.right,
        active = previewActive ?: rawUi.active,
    )
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var dialog by remember { mutableStateOf<Dialog>(Dialog.None) }
    var overflow by remember { mutableStateOf(false) }
    var lastBackPress by remember { mutableLongStateOf(0L) }
    val rootPath = vm.rootPath
    val termux = viewModel<TermuxViewModel>().session
    val sshHere = RemoteUri.parse(ui.activePane.path)?.let { (id, dir) ->
        ui.storages.firstOrNull { it.id == id && it.protocol == RemoteProtocol.SFTP }?.let { it to dir }
    }
    val activePath = ui.activePane.path
    val project by produceState<Project?>(null, activePath, ui.activePane.items) {
        // 邻页预览不检测项目，避免滑动时做多余 IO
        value = if (preview || RemoteUri.isRemote(activePath)) null
        else withContext(Dispatchers.IO) { TermuxProjects.detect(java.io.File(activePath)) }
    }

    // 邻页预览不能消费消息，否则滑动一次就把真正的提示吃掉了
    if (!preview) {
        LaunchedEffect(ui.message) {
            ui.message?.let {
                vm.consumeMessage()
                (appSnackbar ?: snackbar).showSnackbar(it)
            }
        }
    }

    BackHandler(enabled = !drawerOpen && !preview) {
        val pane = ui.activePane
        when {
            pane.hasSelection -> vm.clearSelection(ui.active)
            ui.searchActive -> vm.setSearchActive(false)
            pane.isKindFilter -> vm.exitKindFilter(ui.active)
            pane.path != rootPath && pane.path != "/" -> vm.navigateUp(ui.active)
            !ui.settings.behavior.doubleBackToExit -> (context as? Activity)?.finish()
            else -> {
                val now = SystemClock.uptimeMillis()
                if (now - lastBackPress < 2000) {
                    (context as? Activity)?.finish()
                } else {
                    lastBackPress = now
                    scope.launch { snackbar.showSnackbar(tr(R.string.explorer_press_back_again)) }
                }
            }
        }
    }

    fun withLocal(item: FileItem, use: (FileItem) -> Unit) {
        if (RemoteUri.isRemote(item.path)) vm.openRemote(item, use) else use(item)
    }

    fun localOnly(item: FileItem, block: () -> Unit) {
        if (RemoteUri.isRemote(item.path)) {
            dialog = Dialog.None
            scope.launch { (appSnackbar ?: snackbar).showSnackbar(tr(R.string.explorer_not_on_storage)) }
        } else {
            block()
        }
    }

    fun handleOpen(pane: Pane, item: FileItem) {
        when {
            item.isDirectory -> vm.open(pane, item)
            FileKinds.of(item) == FileKind.ENCRYPTED -> localOnly(item) { dialog = Dialog.Decrypt(pane, item) }
            else -> withLocal(item) { onOpenFile(it) }
        }
    }

    fun visibleOfActive() = visibleItems(ui.activePane, ui.settings, ui.query).map { it.path }

    // 选中集合按 items/selected 缓存：大目录下每次重组都 filter 一遍会反复分配新 List
    val selection = remember(ui.activePane.items, ui.activePane.selected) {
        ui.activePane.items.filter { it.path in ui.activePane.selected }
    }
    val single = selection.singleOrNull()
    val smaliFolder by produceState(false, single?.path, ui.active) {
        value = single != null && single.isDirectory && vm.hasSmali(ui.active, single)
    }
    val jarFile = single != null && !single.isDirectory && single.extension.equals("jar", ignoreCase = true)

    fun selectionInOrder() = visibleItems(ui.activePane, ui.settings, ui.query).filter { it.path in ui.activePane.selected }

    fun archiveName(items: List<FileItem>, folder: String): String =
        items.singleOrNull()?.let { ArchiveFormat.ZIP.defaultName(it).removeSuffix(ArchiveFormat.ZIP.extension) }
            ?: java.io.File(folder).name.ifEmpty { "archive" }

    val drag = remember { FileDragState() }
    drag.haptics = LocalHapticFeedback.current
    drag.onDrop = { session, spot -> vm.dropInto(session.pane, session.items, spot.dir) }
    drag.onSpring = { spot -> Pane.entries.getOrNull(spot.pane)?.let { p -> vm.setActive(p); vm.openPath(p, spot.dir) } }
    val host = remember { arrayOfNulls<LayoutCoordinates>(1) }

    // v5.7：把「更多」菜单的动作填进桥，供 AppShell 顶栏点击时读取（普通赋值，无重组开销）
    if (menuController != null) {
        menuController.canBack = ui.activePane.history.canBack
        menuController.canForward = ui.activePane.history.canForward
        menuController.gridMode = ui.settings.list.viewMode == dev.cluvex.strata.core.model.ViewMode.GRID
        menuController.canPaste = ui.clipboard != null
        menuController.tabCount = ui.windowTabs.size
        menuController.showHiddenLabel = stringResource(if (ui.settings.showHidden) R.string.common_hide_hidden else R.string.common_show_hidden)
        menuController.mountLabel = ui.activePane.mount?.let { m ->
            if (ui.settings.rootAccess && m.point in Mounts.SYSTEM_POINTS) {
                stringResource(if (m.readOnly) R.string.explorer_mount_rw else R.string.explorer_mount_ro, m.point)
            } else null
        }
        menuController.sshLabel = sshHere?.let { (c, _) -> stringResource(R.string.explorer_ssh_here) }
        menuController.onHome = onOpenHome
        menuController.onBack = { vm.goBack(ui.active) }
        menuController.onForward = { vm.goForward(ui.active) }
        menuController.onUp = { vm.navigateUp(ui.active) }
        menuController.onToggleView = {
            vm.setViewMode(if (menuController.gridMode) dev.cluvex.strata.core.model.ViewMode.LIST else dev.cluvex.strata.core.model.ViewMode.GRID)
        }
        menuController.onWindows = { dialog = Dialog.Windows }
        menuController.onNewTab = { vm.newTab() }
        menuController.onNewFolder = { dialog = Dialog.NewFolder(ui.active) }
        menuController.onNewFile = { dialog = Dialog.NewFile(ui.active) }
        menuController.onSort = { dialog = Dialog.Sort }
        menuController.onBookmarks = { dialog = Dialog.Bookmarks }
        menuController.onPaste = { vm.paste(ui.active) }
        menuController.onRefresh = { vm.refreshAll() }
        menuController.onJump = { dialog = Dialog.JumpTo(ui.active) }
        menuController.onToggleHidden = { vm.setShowHidden(!ui.settings.showHidden) }
        menuController.onAdvancedSearch = {
            if (RemoteUri.isRemote(ui.activePane.path)) {
                scope.launch { snackbar.showSnackbar(tr(R.string.explorer_search_local_only)) }
            } else onOpenSearch(ui.activePane.path)
        }
        menuController.onToggleMount = {
            ui.activePane.mount?.let { m -> vm.remount(ui.active, writable = m.readOnly) }
        }
        menuController.onSsh = { sshHere?.let { (c, dir) -> termux.openSsh(c.host, c.port, c.username, dir) } }
    }

    // 撤销/隐藏文件提示同样只在真实页处理，邻页预览不得消费
    if (!preview) {
        LaunchedEffect(ui.undo?.seq) {
            val u = ui.undo ?: return@LaunchedEffect
            val result = (appSnackbar ?: snackbar).showSnackbar(u.message, actionLabel = tr(R.string.explorer_undo), duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) vm.undoMove(u) else vm.consumeUndo(u.seq)
        }

        LaunchedEffect(ui.incoming?.seq) {
            val c = ui.incoming ?: return@LaunchedEffect
            val result = (appSnackbar ?: snackbar).showSnackbar(
                tr(R.string.explorer_incoming_hidden, c.name),
                actionLabel = tr(R.string.explorer_incoming_save),
                withDismissAction = true,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) vm.saveIncomingCopy(c) else vm.consumeIncoming(c.seq)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { host[0] = it }
            .dragHost(drag) { host[0] },
    ) {
    CompositionLocalProvider(LocalFileDrag provides drag) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        // v5.11：恢复路径面包屑——标签栏下方只显示当前路径，搜索态隐藏（FilterBar 已在内容区）
        topBar = {
            if (!ui.searchActive) {
                val filterKind = ui.activePane.kindFilter
                if (filterKind != null) {
                    // v6.1：全盘类型筛选标题——显示「所有图片 · N 项」并可一键退出
                    FilterTitleBar(
                        title = filterKind.filterTitle(),
                        count = ui.activePane.items.size,
                        onExit = { vm.exitKindFilter(ui.active) },
                    )
                } else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        PathBreadcrumb(
                            path = ui.activePane.path,
                            display = if (RemoteUri.isRemote(ui.activePane.path)) ui.displayPath(ui.activePane.path) else null,
                            rootPath = rootPath,
                            onJump = { vm.openPath(ui.active, it) },
                        )
                    }
                }
            }
        },
        bottomBar = {
            // v5.1：底栏按需出现——仅多选或剪贴板有待粘贴内容时显示，浏览态保持清爽
            if (ui.activePane.selected.isNotEmpty() || ui.clipboard?.items?.isNotEmpty() == true) {
            androidx.compose.foundation.layout.Box(Modifier.padding(bottom = bottomInset)) {
            ExplorerBottomBar(
                selectionCount = ui.activePane.selected.size,
                canBack = ui.activePane.history.canBack,
                canForward = ui.activePane.history.canForward,
                clipboardCount = ui.clipboard?.items?.size ?: 0,
                clipboardIsMove = ui.clipboard?.move == true,
                selectedFiles = selection.count { !it.isDirectory },
                remote = ui.isRemote(ui.active),
                projectLabel = project?.kind?.label,
                smaliFolder = smaliFolder,
                jarFile = jarFile,
                vault = ui.isVault(ui.active),
                browse = ui.settings.actions.browse,
                selection = ui.settings.actions.selection,
                showHidden = ui.settings.showHidden,
                actions = BottomBarActions(
                    onBack = { vm.goBack(ui.active) },
                    onForward = { vm.goForward(ui.active) },
                    onUp = { vm.navigateUp(ui.active) },
                    onHome = { vm.goHome(ui.active) },
                    onNewFolder = { dialog = Dialog.NewFolder(ui.active) },
                    onNewFile = { dialog = Dialog.NewFile(ui.active) },
                    onRefresh = { vm.refresh(ui.active) },
                    onPaste = { vm.paste(ui.active) },
                    onCancelClipboard = vm::clearClipboard,
                    onSelectAll = { vm.selectAll(ui.active, visibleOfActive()) },
                    onClearSelection = { vm.clearSelection(ui.active) },
                    onCopyToClipboard = { vm.copySelectionToClipboard(ui.active, move = false) },
                    onCutToClipboard = { vm.copySelectionToClipboard(ui.active, move = true) },
                    onDelete = { dialog = Dialog.Delete },
                    onRename = { selection.firstOrNull()?.let { dialog = Dialog.Rename(ui.active, it) } },
                    onCompress = { dialog = Dialog.CreateArchive(ui.active, selectionInOrder()) },
                    onShare = { IntentUtils.share(context, selection) },
                    onProperties = { dialog = Dialog.Properties(selection) },
                    onInvert = { vm.invertSelection(ui.active, visibleOfActive()) },
                    onBookmarks = { dialog = Dialog.Bookmarks },
                    onBookmarkFolder = { vm.addBookmarks(listOf(ui.activePane.path)) },
                    onBookmarkSelection = { vm.addSelectionToBookmarks(ui.active) },
                    onBatchRename = { dialog = Dialog.BatchRename(ui.active, selectionInOrder()) },
                    onCreateLinks = { dialog = Dialog.CreateLink(ui.active, selectionInOrder()) },
                    onMerge = { dialog = Dialog.Merge(ui.active, selectionInOrder().filterNot { it.isDirectory }) },
                    onCompare = {
                        val two = selectionInOrder().filterNot { it.isDirectory }
                        if (two.size == 2) onCompare(two[0], two[1])
                    },
                    onNewProject = { dialog = Dialog.NewProject(ui.activePane.path) },
                    onOpenTerminal = { termux.openTerminal(ui.activePane.path) },
                    onRunProject = { project?.let { dialog = Dialog.RunProject(it) } },
                    onSmaliToDex = { single?.let { vm.smaliToDex(ui.active, it) } },
                    onJarToDex = { single?.let { vm.jarToDex(ui.active, it) } },
                    onFilter = { vm.setSearchActive(true) },
                    onSearch = {
                        if (RemoteUri.isRemote(ui.activePane.path)) {
                            scope.launch { snackbar.showSnackbar(tr(R.string.explorer_search_local_only)) }
                        } else {
                            onOpenSearch(ui.activePane.path)
                        }
                    },
                    onSort = { dialog = Dialog.Sort },
                    onJump = { dialog = Dialog.JumpTo(ui.active) },
                    onToggleHidden = { vm.setShowHidden(!ui.settings.showHidden) },
                    onCustomize = onCustomize,
                    onMoveToVault = { vm.moveSelectionToVault(ui.active) },
                    onRestore = { vm.restoreFromVault(ui.active) },
                ),
            )
            }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // 搜索态输入栏：展开/收起带高度过渡，避免突然出现把列表"推"下去
            AnimatedVisibility(
                visible = ui.searchActive,
                enter = fadeIn(tween(160)) + expandVertically(tween(200, easing = EaseOut)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(160, easing = EaseIn)),
            ) {
                FilterBar(query = ui.query, onQuery = vm::setQuery, onClose = { vm.setSearchActive(false) })
            }
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                @Composable
                fun paneColumn(pane: Pane, modifier: Modifier) {
                    val state = ui.pane(pane)
                    val visible = remember(state.items, ui.settings, ui.query) { visibleItems(state, ui.settings, ui.query) }
                    PaneColumn(
                        state = state,
                        visible = visible,
                        isActive = ui.active == pane,
                        showActive = false,
                        rootPath = rootPath,
                        onActivate = { vm.setActive(pane) },
                        onUp = { vm.setActive(pane); vm.navigateUp(pane) },
                        onOpen = { handleOpen(pane, it) },
                        onToggleSelect = { vm.toggleSelect(pane, it) },
                        onItemMenu = { dialog = Dialog.ItemSheet(pane, it) },
                        onJumpTo = { dialog = Dialog.JumpTo(pane) },
                        onRefresh = { vm.setActive(pane); vm.refresh(pane) },
                        modifier = modifier,
                        displayPath = if (RemoteUri.isRemote(state.path)) ui.displayPath(state.path) else null,
                        pane = pane,
                        scrollMemoryOverride = scrollMemory,
                    )
                }
                // v6.16：双窗格已移除，永远单栏——只渲染当前激活的那一栏
                paneColumn(ui.active, Modifier.weight(1f).fillMaxSize())
            }
        }
    }
    }
    DragLayer(drag) { host[0]?.positionInRoot() ?: Offset.Zero }
    }

    when (val d = dialog) {
        Dialog.None -> Unit
        is Dialog.NewFolder -> InputDialog(
            title = stringResource(R.string.common_new_folder), label = stringResource(R.string.explorer_folder_name),
            onConfirm = { vm.newFolder(d.pane, it); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.NewFile -> InputDialog(
            title = stringResource(R.string.common_new_file), label = stringResource(R.string.explorer_file_name),
            onConfirm = { vm.newFile(d.pane, it); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        Dialog.Bookmarks -> BookmarksSheet(
            bookmarks = ui.bookmarks,
            actions = BookmarkActions(
                onOpen = { vm.openBookmark(ui.active, it); dialog = Dialog.None },
                onAddCurrent = { vm.addBookmarks(listOf(ui.activePane.path)) },
                onUpdate = { path, edited -> vm.updateBookmark(path, edited) },
                onMove = { path, offset -> vm.moveBookmark(path, offset) },
                onDelete = { vm.removeBookmark(it) },
                onRenameGroup = { from, to -> vm.renameBookmarkGroup(from, to) },
                onDeleteGroup = { vm.deleteBookmarkGroup(it) },
            ),
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.CreateArchive -> CreateArchiveDialog(
            items = d.items,
            defaultName = archiveName(d.items, ui.pane(d.pane).path),
            onConfirm = { name, options, independent ->
                vm.createArchive(d.pane, d.items, name, options, independent)
                dialog = Dialog.None
            },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.BatchRename -> BatchRenameDialog(
            items = d.items,
            history = ui.renameHistory,
            preview = { rule, order, descending -> vm.previewRename(d.pane, d.items, rule, order, descending) },
            onApply = { plan, rule -> vm.applyRename(d.pane, plan, rule); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.CreateLink -> CreateLinkDialog(
            items = d.items,
            defaultParent = ui.pane(d.pane).path,
            onConfirm = { parent, requests -> vm.createLinks(d.pane, parent, requests); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.Split -> SplitDialog(
            item = d.item,
            onConfirm = { method, pattern -> vm.splitFile(d.pane, d.item, method, pattern); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.Merge -> MergeDialog(
            parts = d.items,
            existingNames = ui.pane(d.pane).items.mapTo(HashSet()) { it.name },
            onConfirm = { ordered, output, pdf -> vm.mergeFiles(d.pane, ordered, output, pdf); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.Encrypt -> EncryptDialog(
            item = d.item,
            onConfirm = { pw -> vm.encryptFile(d.pane, d.item, pw); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.Decrypt -> PasswordDialog(
            title = stringResource(R.string.explorer_decrypt_file),
            fileName = d.item.name,
            wrong = false,
            onConfirm = { pw -> vm.decryptFile(d.pane, d.item, pw); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.SignApk -> SignApkDialog(
            item = d.item,
            onConfirm = { request -> vm.signApk(d.item, request); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.JumpTo -> InputDialog(
            title = stringResource(R.string.explorer_jump_to_path), label = stringResource(R.string.common_path), initial = ui.pane(d.pane).path,
            confirmText = stringResource(R.string.explorer_go), select = InputSelection.ALL, ltr = true,
            onConfirm = { vm.openPath(d.pane, it.trim()); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.Rename -> InputDialog(
            title = stringResource(R.string.common_rename), label = stringResource(R.string.explorer_new_name), initial = d.item.name,
            select = if (d.item.isDirectory) InputSelection.ALL else InputSelection.BASE_NAME,
            onConfirm = { vm.rename(d.pane, d.item, it); vm.clearSelection(d.pane); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.Transfer -> Unit
        Dialog.Delete -> DeleteDialog(
            count = ui.activePane.selected.size,
            recycleByDefault = ui.settings.trashByDefault,
            allowRecycle = remember(ui.active, ui.activePane.path, ui.activePane.viaRoot) { vm.canRecycle(ui.active) },
            onConfirm = { toBin -> vm.deleteSelection(ui.active, toBin); dialog = Dialog.None },
            onDismiss = { dialog = Dialog.None },
        )
        Dialog.Sort -> {
            val folder = ui.activePane.path
            var own by remember(folder) { mutableStateOf(ui.settings.folderSorts.containsKey(FolderSorts.key(folder))) }
            var order by remember(folder) { mutableStateOf(ui.settings.sortFor(folder)) }
            SortSheet(
                current = order,
                showHidden = ui.settings.showHidden,
                onChange = { o ->
                    order = o
                    if (own) vm.setFolderSort(folder, o) else vm.setSort(o)
                },
                onToggleHidden = vm::setShowHidden,
                onDismiss = { dialog = Dialog.None },
                thisFolderOnly = own,
                folderName = ui.displayPath(folder).substringAfterLast('/').ifBlank { ui.displayPath(folder) },
                onThisFolderOnly = { on ->
                    own = on
                    vm.setFolderSort(folder, if (on) order else null)
                    if (!on) order = ui.settings.sortOrder
                },
            )
        }
        Dialog.Windows -> AlertDialog(
            onDismissRequest = { dialog = Dialog.None },
            title = { Text(stringResource(R.string.nova_windows_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ui.windowTabs.forEach { tab ->
                        val active = tab.id == ui.activeTabId
                        val scheme = MaterialTheme.colorScheme
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) scheme.primaryContainer else scheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { vm.switchTab(tab.id); dialog = Dialog.None },
                        ) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.Folder,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (active) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    tab.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (active) scheme.onPrimaryContainer else scheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (ui.windowTabs.size > 1) {
                                    IconButton(onClick = { vm.closeTab(tab.id) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.nova_close_window), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { vm.newTab(); dialog = Dialog.None }) { Text(stringResource(R.string.nova_new_window)) } },
            dismissButton = { TextButton(onClick = { dialog = Dialog.None }) { Text(stringResource(R.string.nova_close)) } },
        )
        is Dialog.ItemSheet -> ItemActionSheet(
            item = d.item,
            smaliFolder = produceState(false, d.item.path) { value = d.item.isDirectory && vm.hasSmali(d.pane, d.item) }.value,
            actions = ItemActions(
                onSelect = { vm.setActive(d.pane); vm.toggleSelect(d.pane, d.item); dialog = Dialog.None },
                onCopy = { vm.setActive(d.pane); vm.clearSelection(d.pane); vm.toggleSelect(d.pane, d.item, sound = false); vm.copySelectionToClipboard(d.pane, move = false); dialog = Dialog.None },
                onCut = { vm.setActive(d.pane); vm.clearSelection(d.pane); vm.toggleSelect(d.pane, d.item, sound = false); vm.copySelectionToClipboard(d.pane, move = true); dialog = Dialog.None },
                onOpen = {
                    dialog = Dialog.None
                    handleOpen(d.pane, d.item)
                },
                onOpenWith = { dialog = Dialog.None; withLocal(d.item) { onOpenWith(it) } },
                onOpenAsText = { dialog = Dialog.None; withLocal(d.item) { onOpenWithOpener(it, Opener.TEXT_EDITOR) } },
                onHex = { dialog = Dialog.None; withLocal(d.item) { onOpenWithOpener(it, Opener.HEX_EDITOR) } },
                onRename = { dialog = Dialog.Rename(d.pane, d.item) },
                onShare = { dialog = Dialog.None; withLocal(d.item) { IntentUtils.share(context, listOf(it)) } },
                onChecksum = { dialog = Dialog.None; withLocal(d.item) { dialog = Dialog.Checksum(it) } },
                onExtract = { localOnly(d.item) { vm.extractArchive(d.pane, d.item); dialog = Dialog.None } },
                onApkInfo = { dialog = Dialog.None; withLocal(d.item) { onOpenWithOpener(it, Opener.APK_VIEWER) } },
                onView = { dialog = Dialog.None; withLocal(d.item) { onOpenWithOpener(it, Opener.ARCHIVE_VIEWER) } },
                onSignApk = { localOnly(d.item) { dialog = Dialog.SignApk(d.item) } },
                onCompress = { localOnly(d.item) { dialog = Dialog.CreateArchive(d.pane, listOf(d.item)) } },
                onAddBookmark = { vm.addBookmarks(listOf(d.item.path)); dialog = Dialog.None },
                onCreateLink = { localOnly(d.item) { dialog = Dialog.CreateLink(d.pane, listOf(d.item)) } },
                onSplit = { localOnly(d.item) { dialog = Dialog.Split(d.pane, d.item) } },
                onEncrypt = { localOnly(d.item) { dialog = Dialog.Encrypt(d.pane, d.item) } },
                onDecrypt = { localOnly(d.item) { dialog = Dialog.Decrypt(d.pane, d.item) } },
                onProperties = { localOnly(d.item) { dialog = Dialog.Properties(listOf(d.item)) } },
                onDelete = {
                    vm.setActive(d.pane)
                    vm.clearSelection(d.pane)
                    vm.toggleSelect(d.pane, d.item, sound = false)
                    dialog = Dialog.Delete
                },
                onSmaliToDex = { localOnly(d.item) { dialog = Dialog.None; vm.smaliToDex(d.pane, d.item) } },
                onJarToDex = { localOnly(d.item) { dialog = Dialog.None; vm.jarToDex(d.pane, d.item) } },
                onMoveToVault = { localOnly(d.item) { dialog = Dialog.None; vm.moveToVault(d.pane, listOf(d.item)) } },
                onRestore = { dialog = Dialog.None; vm.restoreFromVault(d.pane, listOf(d.item)) },
            ),
            onDismiss = { dialog = Dialog.None },
            layout = ui.settings.actions.sheet,
            onCustomize = { dialog = Dialog.None; onCustomize(ToolbarTab.SHEET) },
        )
        is Dialog.Checksum -> ChecksumDialog(item = d.item, onDismiss = { dialog = Dialog.None })
        is Dialog.Properties -> PropertiesSheet(
            items = d.items,
            rootEnabled = ui.settings.rootAccess,
            onDismiss = { dialog = Dialog.None },
            onChanged = { vm.refreshAll() },
        )
        is Dialog.NewProject -> NewProjectSheet(
            parentDir = d.dir,
            session = termux,
            onCreated = { path ->
                dialog = Dialog.None
                vm.revealCreated(d.dir, path)
            },
            onDismiss = { dialog = Dialog.None },
        )
        is Dialog.RunProject -> ProjectRunSheet(d.project, onDismiss = { dialog = Dialog.None }, session = termux)
    }

    if (ui.remoteEdits.isNotEmpty() && dialog == Dialog.None) {
        val edits = ui.remoteEdits
        AlertDialog(
            onDismissRequest = vm::keepRemoteEdits,
            title = { Text(stringResource(R.string.explorer_upload_title)) },
            text = {
                Text(
                    if (edits.size == 1) {
                        stringResource(
                            R.string.explorer_upload_one,
                            RemoteUri.name(edits[0].uri),
                            ui.displayPath(RemoteUri.parent(edits[0].uri) ?: edits[0].uri),
                        )
                    } else {
                        pluralStringResource(R.plurals.explorer_upload_many, edits.size, edits.size)
                    },
                )
            },
            confirmButton = { TextButton(onClick = vm::uploadRemoteEdits) { Text(stringResource(R.string.explorer_upload)) } },
            dismissButton = { TextButton(onClick = vm::keepRemoteEdits) { Text(stringResource(R.string.explorer_not_now)) } },
        )
    }
    TerminalGate(termux, appSnackbar ?: snackbar)
    when (val prompt = ui.storagePrompt) {
        null -> Unit
        is StoragePrompt.Password -> StoragePasswordDialog(prompt.connection, onConfirm = vm::unlockStorage, onDismiss = vm::dismissStoragePrompt)
        is StoragePrompt.HostKey -> HostKeyChangedDialog(
            prompt.connection, old = prompt.connection.hostKey, presented = prompt.presented,
            onTrust = vm::trustStorageKey, onDismiss = vm::dismissStoragePrompt,
        )
        is StoragePrompt.Vault -> if (prompt.setup) {
            VaultSetupDialog(onDismiss = vm::dismissStoragePrompt, onReady = vm::vaultReady)
        } else {
            VaultUnlockDialog(onDismiss = vm::dismissStoragePrompt, onUnlocked = vm::vaultReady)
        }
    }

    ui.transferPrompt?.let { prompt ->
        TransferDialog(
            move = prompt.move,
            count = prompt.count,
            destination = prompt.destination,
            conflicts = prompt.conflicts,
            onConfirm = { conflict -> vm.confirmTransfer(conflict) },
            onDismiss = { vm.cancelTransfer() },
        )
    }

    ui.passwordPrompt?.let { p ->
        PasswordDialog(
            title = stringResource(if (p.purpose == PasswordPurpose.EXTRACT) R.string.explorer_encrypted_archive else R.string.explorer_decrypt_file),
            fileName = p.item.name,
            wrong = p.wrong,
            onConfirm = vm::submitPassword,
            onDismiss = vm::dismissPasswordPrompt,
        )
    }

    ui.task?.let { TaskOverlay(it) }
    ui.build?.let { dev.cluvex.strata.feature.build.BuildDialog(it, onClose = vm::closeBuild) }
    if ((ui.task != null || ui.build?.finished == false) && ui.settings.behavior.keepScreenOnTasks) {
        val view = LocalView.current
        DisposableEffect(view) {
            view.keepScreenOn = true
            onDispose { view.keepScreenOn = false }
        }
    }
}

/**
 * ES/RS 风格路径面包屑：逐级可点击跳转。
 * 本地路径以「内部存储」为根，远程路径以连接名为根。
 */
@Composable
private fun PathBreadcrumb(
    path: String,
    display: String?,
    rootPath: String,
    onJump: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    val rootLabel = stringResource(R.string.explorer_root)
    val storageLabel = stringResource(R.string.explorer_internal_storage)
    val crumbs = remember(path, display, rootPath, rootLabel, storageLabel) {
        buildList {
            if (display != null) {
                // 远程：连接根可返回，其余层级仅作展示（跳转回连接根）
                val base = RemoteUri.name(path).ifEmpty { display.substringBefore(':') }
                add(base to path)
                val rel = RemoteUri.path(path).trim('/')
                if (rel.isNotEmpty()) {
                    var uri = path.trimEnd('/')
                    rel.split('/').forEach { seg ->
                        uri = "$uri/$seg"
                        add(seg to uri)
                    }
                }
            } else if (path == "/") {
                add(rootLabel to "/")
            } else {
                val base = rootPath.trimEnd('/')
                if (path == base || path.startsWith(base + "/")) {
                    add(storageLabel to base)
                    val rel = path.removePrefix(base).trim('/')
                    if (rel.isNotEmpty()) {
                        var acc = base
                        rel.split('/').forEach { seg ->
                            acc += "/$seg"
                            add(seg to acc)
                        }
                    }
                } else {
                    add(rootLabel to "/")
                    var acc = ""
                    path.trim('/').split('/').filter { it.isNotEmpty() }.forEach { seg ->
                        acc += "/$seg"
                        add(seg to acc)
                    }
                }
            }
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(scroll),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        crumbs.forEachIndexed { index, (label, target) ->
            if (index > 0) {
                Text(" › ", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
            }
            val last = index == crumbs.lastIndex
            Text(
                label,
                style = if (last) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                fontWeight = if (last) FontWeight.Bold else FontWeight.Normal,
                color = if (last) colors.onSurface else colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { onJump(target) },
            )
        }
    }
}

/**
 * v5.1：本地目录与网络存储同级的标签栏。
 * 横向可滑动，点击切换；活动标签显示实时路径，网络标签以云图标区分。
 */
@Composable
private fun WindowTabsRow(
    tabs: List<dev.cluvex.strata.feature.explorer.WindowTab>,
    activeId: Long,
    currentPath: String,
    onSelect: (Long) -> Unit,
    onNew: () -> Unit,
    onClose: (Long) -> Unit,
) {
    if (tabs.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(colors.surfaceContainerLow)
            .horizontalScroll(scroll)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        tabs.forEach { tab ->
            val active = tab.id == activeId
            val path = if (active) currentPath else tab.path
            val remote = RemoteUri.isRemote(path)
            val label = if (active) {
                when {
                    currentPath == "/" -> stringResource(R.string.explorer_root)
                    remote -> RemoteUri.name(currentPath).ifEmpty { tab.label }
                    else -> java.io.File(currentPath).name.ifEmpty { stringResource(R.string.explorer_root) }
                }
            } else tab.label
            // v5.2：去掉标签外的圆角方块背景，只留图标 + 文字；选中态用底部指示线
            val tint = if (active) colors.primary else colors.onSurfaceVariant
            Column(
                Modifier
                    .clickable { onSelect(tab.id) }
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (remote) Icons.Rounded.Cloud else Icons.Rounded.Folder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = tint,
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.sizeIn(maxWidth = 120.dp),
                    )
                    if (tabs.size > 1) {
                        IconButton(onClick = { onClose(tab.id) }, modifier = Modifier.size(20.dp)) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.nova_close_tab),
                                modifier = Modifier.size(13.dp),
                                tint = tint,
                            )
                        }
                    }
                }
                Box(
                    Modifier
                        .padding(top = 2.dp)
                        .size(width = 24.dp, height = 2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(if (active) colors.primary else Color.Transparent),
                )
            }
        }
        IconButton(onClick = onNew, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.nova_new_tab), modifier = Modifier.size(18.dp), tint = colors.onSurfaceVariant)
        }
    }
}

@Composable
internal fun countsLine(items: List<FileItem>): String {
    val folders = items.count { it.isDirectory }
    val files = items.size - folders
    return pluralStringResource(R.plurals.common_folders, folders, folders) + separator() + pluralStringResource(R.plurals.common_files, files, files)
}

/** v6.1：全盘类型筛选标题栏——左侧返回箭头退出筛选，中间标题与数量。 */
@Composable
private fun FilterTitleBar(title: String, count: Int, onExit: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .clickable(onClick = onExit),
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                stringResource(R.string.nova_items_count, count),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBar(query: String, onQuery: (String) -> Unit, onClose: () -> Unit) {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.common_close)) }
        },
        title = {
            OutlinedTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
                placeholder = { Text(stringResource(R.string.explorer_filter_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
    )
}
