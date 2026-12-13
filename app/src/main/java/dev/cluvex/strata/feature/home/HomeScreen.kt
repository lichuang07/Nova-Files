package dev.cluvex.strata.feature.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.cluvex.strata.R
import dev.cluvex.strata.core.analysis.CategorySlice
import dev.cluvex.strata.core.fs.RemovableVolume
import dev.cluvex.strata.core.fs.rememberRemovableVolumes
import dev.cluvex.strata.core.i18n.tr
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.core.model.MotionStyle
import dev.cluvex.strata.core.util.FileKind
import dev.cluvex.strata.core.util.Formatters
import dev.cluvex.strata.ui.nova.NovaMotion
import dev.cluvex.strata.ui.theme.KindPalette
import dev.cluvex.strata.ui.theme.LocalAppearance

/**
 * Nova Files home dashboard.
 *
 * A modern landing page with a storage gauge, file-category shortcuts, recent
 * files and tool entries. Runs on the app's expressive Material 3 theme.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    app: android.app.Application,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenStorageAnalysis: () -> Unit,
    // v6.9：首页「内部存储」卡片按点击位置分流——主体进文件浏览，圆环/「存储分析」链看分析
    onOpenLocalRoot: () -> Unit = {},
    // v6.9：U 盘 / SD 卡独立成标签，不再覆盖本地存储标签
    onOpenVolume: (String) -> Unit = {},
    onOpenFile: (FileItem) -> Unit,
    onOpenKind: (FileKind) -> Unit = {},
    onBack: () -> Unit,
    drawerOpen: Boolean = false,
    onOpenRemote: (dev.cluvex.strata.core.remote.RemoteConnection) -> Unit = {},
    onManageRemote: () -> Unit = {},
    remoteConnections: List<dev.cluvex.strata.core.remote.RemoteConnection> = emptyList(),
    navTabBar: dev.cluvex.strata.ui.NavTabBarState? = null,
    // v6.11：作为双页滑动的邻页预览时不做入场淡入（否则会边滑边淡，与其他页不一致）
    animateEnter: Boolean = true,
) {
    // 抽屉打开时让返回键先关抽屉，否则会直接把首页 pop 掉、抽屉还盖在文件页上
    BackHandler(enabled = !drawerOpen) { onBack() }

    val vm: HomeViewModel = viewModel(factory = HomeViewModel.factory(app))
    val state by vm.state.collectAsState()
    val scheme = MaterialTheme.colorScheme
    val appearance = LocalAppearance.current
    // 已挂载的 U 盘 / SD 卡：插拔时由系统广播自动刷新
    val removableVolumes = rememberRemovableVolumes()

    // v6.7：首页入场淡入 + 轻微上移；「减少动画」下直接呈现，不做位移
    // v6.12：不需要入场动画时直接把初始值设为 1——否则首帧是透明的，
    // 作为标签页滑进来时会先空一帧再淡入，看起来就是闪了一下。
    val reducedMotion = appearance.motion == MotionStyle.REDUCED
    val enterAnimated = animateEnter && !reducedMotion
    val appearAnim = remember { Animatable(if (enterAnimated) 0f else 1f) }
    val enterOffset = with(LocalDensity.current) { 12.dp.toPx() }
    LaunchedEffect(Unit) {
        if (!enterAnimated) {
            appearAnim.snapTo(1f)
        } else {
            appearAnim.animateTo(1f, tween(NovaMotion.MEDIUM_MS, easing = EaseOut))
        }
    }

    // 首次加载由 HomeViewModel 的 init 触发；这里不再重复 refresh，避免每次进首页跑两遍全盘扫描

    Scaffold(
        topBar = {},
        containerColor = scheme.surface,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .graphicsLayer {
                    alpha = appearAnim.value
                    translationY = (1f - appearAnim.value) * enterOffset
                },
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                StorageCard(
                    total = state.totalBytes,
                    free = state.freeBytes,
                    fileCount = state.scannedFiles,
                    loading = state.loading,
                    onClick = onOpenLocalRoot,
                    onAnalyze = onOpenStorageAnalysis,
                )
            }

            if (removableVolumes.isNotEmpty()) {
                item {
                    RemovableStorageCard(
                        volumes = removableVolumes,
                        onOpen = onOpenVolume,
                    )
                }
            }

            item {
                NetworkStorageCard(
                    connections = remoteConnections,
                    onOpen = onOpenRemote,
                    onManage = onManageRemote,
                )
            }

            item {
                SectionTitle(title = stringResource(R.string.nova_quick_categories), icon = Icons.Rounded.PieChart)
                Spacer(Modifier.height(12.dp))
                CategoryGrid(
                    slices = state.slices,
                    colorful = appearance.colorfulIcons,
                    // v6.1：分类点击进入全盘类型筛选，列出整机的同类文件（ES/RS 体验）
                    onCategory = { kind -> onOpenKind(kind) },
                )
            }

            item {
                SectionTitle(title = stringResource(R.string.nova_recent_files), icon = Icons.Rounded.InsertDriveFile)
                Spacer(Modifier.height(12.dp))
            }
            if (state.loading) {
                item {
                    Box(Modifier.fillMaxWidth().height(120.dp), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (state.recentFiles.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = scheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth().height(96.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.nova_no_recent), color = scheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                // v5.0：首页只展示少量最近文件，更多内容交给搜索与文件页，工具统一收进侧栏
                items(state.recentFiles.take(3), key = { it.path }) { file ->
                    RecentFileRow(
                        file = file,
                        colorful = appearance.colorfulIcons,
                        onClick = { onOpenFile(file) },
                        // 最近文件增删时平滑出现/位移
                        modifier = Modifier.animateItem(),
                    )
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

/**
 * U 盘 / SD 卡入口：有可移动卷时才显示，每个卷一行，点一下就在文件页打开。
 * 容量现读 StatFs（毫秒级），拔掉后由外层广播刷新使卡片自动消失。
 */
@Composable
private fun RemovableStorageCard(volumes: List<RemovableVolume>, onOpen: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Usb,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.nova_removable_storage),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
            }
            volumes.forEach { volume ->
                val free = volume.freeBytes()
                val total = volume.totalBytes()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = scheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(volume.path) },
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.Usb,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                volume.label,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = scheme.onSurface,
                            )
                            if (total > 0) {
                                Text(
                                    stringResource(
                                        R.string.nova_free_of_total,
                                        Formatters.size(free),
                                        Formatters.size(total),
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            Icons.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StorageCard(
    total: Long,
    free: Long,
    fileCount: Long,
    loading: Boolean,
    onClick: () -> Unit,
    onAnalyze: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val used = (total - free).coerceAtLeast(0)
    val fraction = if (total > 0) used.toFloat() / total.toFloat() else 0f
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(fraction) {
        sweep.animateTo(fraction, animationSpec = tween(1000))
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 圆环 = 容量可视化，点它看存储分析；卡片其余区域进入文件浏览
            Box(
                Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(38.dp))
                    .clickable(onClickLabel = stringResource(R.string.nova_storage_analysis), onClick = onAnalyze),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(scheme.surfaceContainerHighest, -90f, 360f, false, style = stroke)
                    drawArc(dev.cluvex.strata.ui.nova.NovaBrand.Aurora, -90f, 360f * sweep.value, false, style = stroke)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        // v6.10：百分比跟着圆环一起增长，而不是数字先跳、圆环后追
                        text = "${(sweep.value * 100).toInt()}%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.nova_used),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Storage,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.nova_internal_storage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (loading || total <= 0) {
                        stringResource(R.string.nova_reading)
                    } else {
                        stringResource(R.string.nova_free_of_total, Formatters.size(free), Formatters.size(total))
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurface,
                    maxLines = 2,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (loading) " " else stringResource(R.string.nova_scanned_files, fileCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                // 明确的次入口：点这行同样进入存储分析（与点圆环等效）
                Text(
                    text = stringResource(R.string.nova_storage_analysis) + " ›",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = scheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onAnalyze)
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                )
            }
            Icon(
                Icons.Rounded.ArrowForward,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * 网络存储入口卡：与「内部存储」平级。
 * 有已保存的连接时逐条列出（点击直达），无连接时引导前往网络存储页添加。
 */
@Composable
private fun NetworkStorageCard(
    connections: List<dev.cluvex.strata.core.remote.RemoteConnection>,
    onOpen: (dev.cluvex.strata.core.remote.RemoteConnection) -> Unit,
    onManage: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onManage),
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            // 标题行
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Cloud,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.nova_network_storage),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (connections.isEmpty()) stringResource(R.string.nova_add) else stringResource(R.string.nova_manage),
                    style = MaterialTheme.typography.labelMedium,
                    color = dev.cluvex.strata.ui.nova.NovaBrand.Nebula,
                )
            }

            if (connections.isEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.nova_network_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            } else {
                Spacer(Modifier.height(6.dp))
                connections.take(2).forEach { conn ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(conn) }
                            .padding(vertical = 9.dp),
                    ) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(scheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = conn.protocol.name.take(1),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSecondaryContainer,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = conn.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = conn.displayAddress,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            Icons.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = scheme.onSurfaceVariant,
                        )
                    }
                }
                if (connections.size > 2) {
                    Text(
                        text = stringResource(R.string.nova_more_connections, connections.size - 2),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** RS 风格分类宫格：3×2 平铺，一屏看全，不横向滚动。 */
@Composable
private fun CategoryGrid(
    slices: List<CategorySlice>,
    colorful: Boolean,
    onCategory: (FileKind) -> Unit,
) {
    val kinds = listOf(
        FileKind.IMAGE, FileKind.VIDEO, FileKind.AUDIO,
        FileKind.DOCUMENT, FileKind.APK, FileKind.ARCHIVE,
    )
    val scheme = MaterialTheme.colorScheme
    val countMap = remember(slices) { slices.associateBy { it.kind } }

    kinds.chunked(3).forEach { row ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            row.forEach { kind ->
                val colors = KindPalette.colors(kind, colorful, scheme, false)
                val count = countMap[kind]?.count ?: 0
                // v6.10：按压时轻微缩小，与文件列表项的触感保持一致
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val pressScale by animateFloatAsState(
                    if (pressed) 0.96f else 1f,
                    tween(120, easing = EaseOut),
                    label = "categoryPress",
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.container,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
                        .clickable(
                            interactionSource = interaction,
                            indication = LocalIndication.current,
                        ) { onCategory(kind) },
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = categoryIcon(kind),
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                            tint = colors.content,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = categoryLabel(kind),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.content,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.nova_items_count, count),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.content.copy(alpha = 0.75f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentFileRow(
    file: FileItem,
    colorful: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val kind = FileKindsLocal.of(file)
    val colors = KindPalette.colors(kind, colorful, scheme, false)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.container),
                Alignment.Center,
            ) {
                Icon(
                    kind.icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = colors.content,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${Formatters.size(file.size)} · ${relativeDate(file.lastModified)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun categoryIcon(kind: FileKind): ImageVector = when (kind) {
    FileKind.IMAGE -> Icons.Rounded.Image
    FileKind.VIDEO -> Icons.Rounded.Movie
    FileKind.AUDIO -> Icons.Rounded.Audiotrack
    FileKind.DOCUMENT -> Icons.Rounded.Description
    FileKind.APK -> Icons.Rounded.Android
    FileKind.ARCHIVE -> Icons.Rounded.FolderZip
    else -> Icons.Rounded.InsertDriveFile
}

private fun categoryLabel(kind: FileKind): String = when (kind) {
    FileKind.IMAGE -> tr(R.string.nova_cat_image)
    FileKind.VIDEO -> tr(R.string.nova_cat_video)
    FileKind.AUDIO -> tr(R.string.nova_cat_audio)
    FileKind.DOCUMENT -> tr(R.string.nova_cat_doc)
    FileKind.APK -> tr(R.string.nova_cat_apk)
    FileKind.ARCHIVE -> tr(R.string.nova_cat_archive)
    else -> tr(R.string.nova_cat_other)
}

private object FileKindsLocal {
    fun of(item: FileItem): FileKind = dev.cluvex.strata.core.util.FileKinds.of(item)
}

private fun relativeDate(ms: Long): String {
    val diff = System.currentTimeMillis() - ms
    val day = 1000L * 60 * 60 * 24
    return when {
        diff < 1000L * 60 * 60 -> tr(R.string.nova_today)
        diff < day -> tr(R.string.nova_yesterday)
        diff < day * 7 -> tr(R.string.nova_days_ago, diff / day)
        else -> java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date(ms))
    }
}
