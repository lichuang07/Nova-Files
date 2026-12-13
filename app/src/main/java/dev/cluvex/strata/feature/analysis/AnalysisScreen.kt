package dev.cluvex.strata.feature.analysis

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.cluvex.strata.core.analysis.AnalysisResult
import dev.cluvex.strata.core.analysis.CategorySlice
import dev.cluvex.strata.core.analysis.DuplicateGroup
import dev.cluvex.strata.core.analysis.ScannedFile
import dev.cluvex.strata.core.analysis.StorageAnalyzer
import dev.cluvex.strata.core.util.Formatters
import dev.cluvex.strata.ui.theme.KindPalette
import kotlinx.coroutines.launch

private data class TabItem(val title: String)

/**
 * Modern storage analysis screen with three tabs: overview, duplicate files and largest files.
 * Ported from Findex's analyzer/cleaner concepts and adapted to Strata's expressive theme.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnalysisScreen(onBack: () -> Unit) {
    val analyzer = remember { StorageAnalyzer() }
    var result by remember { mutableStateOf<AnalysisResult?>(null) }
    var duplicates by remember { mutableStateOf<List<DuplicateGroup>>(emptyList()) }
    var largest by remember { mutableStateOf<List<ScannedFile>>(emptyList()) }
    var busy by remember { mutableStateOf(true) }
    var scanningLabel by remember { mutableStateOf("正在扫描存储…") }

    LaunchedEffect(Unit) {
        result = analyzer.analyze()
        busy = false
    }

    BackHandler(onBack = onBack)

    val tabs = remember { listOf(TabItem("概览"), TabItem("重复文件"), TabItem("大文件")) }
    val pager = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    val scheme = MaterialTheme.colorScheme
    val headerShape = RoundedCornerShape(10.dp)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = headerShape,
                            color = dev.cluvex.strata.ui.nova.NovaBrand.Nebula,
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(Modifier.fillMaxSize(), Alignment.Center) {
                                Icon(
                                    Icons.Rounded.DeleteSweep,
                                    contentDescription = null,
                                    tint = androidx.compose.ui.graphics.Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("存储分析", color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            PrimaryTabRow(selectedTabIndex = pager.currentPage) {
                tabs.forEachIndexed { index, tab ->
                    Tab(
                        selected = pager.currentPage == index,
                        onClick = { scope.launch { pager.animateScrollToPage(index) } },
                        text = { Text(tab.title) },
                    )
                }
            }
            HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth()) { page ->
                when (page) {
                    0 -> OverviewTab(result, busy, scheme)
                    1 -> DuplicatesTab(
                        duplicates, busy,
                        onScan = {
                            scope.launch {
                                busy = true
                                scanningLabel = "正在查找重复文件…"
                                duplicates = analyzer.findDuplicates()
                                busy = false
                            }
                        },
                    )
                    2 -> LargestTab(
                        largest, busy,
                        onScan = {
                            scope.launch {
                                busy = true
                                scanningLabel = "正在查找大文件…"
                                largest = analyzer.largestFiles()
                                busy = false
                            }
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OverviewTab(result: AnalysisResult?, busy: Boolean, scheme: androidx.compose.material3.ColorScheme) {
    if (busy || result == null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("正在扫描存储…", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            }
        }
        return
    }
    val sweep = remember { Animatable(0f) }
    val far = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    LaunchedEffect(Unit) { sweep.animateTo(1f, far) }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Text("存储占用", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Medium)
            Text(
                "已扫描 ${result.scannedFiles} 个文件 · 耗时 ${result.durationMs} ms",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
        item {
            Box(Modifier.fillMaxWidth().height(230.dp), Alignment.Center) {
                DonutChart(result.slices, sweep.value, result.usedBytes)
            }
        }
        item { Text("分类明细", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium) }
        items(result.slices) { slice ->
            CategoryRow(slice, result.usedBytes)
        }
        item {
            if (result.largest.isNotEmpty()) {
                Text("占用最大的文件", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp))
            }
        }
        items(result.largest.take(6)) { file -> FileRow(file) }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun DonutChart(slices: List<CategorySlice>, sweep: Float, total: Long) {
    val palette = MaterialTheme.colorScheme
    Canvas(modifier = Modifier.size(210.dp)) {
        val stroke = 26.dp.toPx()
        val inset = stroke / 2
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)
        val visible = slices.filter { it.kind != dev.cluvex.strata.core.util.FileKind.FOLDER && it.bytes > 0 }
        val sum = visible.sumOf { it.bytes }.coerceAtLeast(1)
        drawArc(palette.surfaceContainerHighest, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
        var start = -90f
        val gap = 2.5f
        val minAngle = 5f
        val raw = visible.map { 360f * it.bytes / sum }
        val boosted = raw.map { maxOf(it, minAngle) }
        val scale = (360f * sweep) / boosted.sum().coerceAtLeast(1f)
        visible.forEachIndexed { i, slice ->
            val angle = boosted[i] * minOf(1f, scale) * sweep
            if (angle > gap) {
                val color = KindPalette.colors(slice.kind, true, palette, false).container
                drawArc(color, start + gap / 2, angle - gap, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
            }
            start += angle
        }
    }
}

@Composable
private fun CategoryRow(slice: CategorySlice, total: Long) {
    val scheme = MaterialTheme.colorScheme
    val colors = KindPalette.colors(slice.kind, true, scheme, false)
    val label = androidx.compose.ui.res.stringResource(slice.kind.label)
    val pct = if (total > 0) slice.bytes * 100f / total else 0f
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Surface(shape = RoundedCornerShape(8.dp), color = colors.container, modifier = Modifier.size(38.dp)) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Icon(slice.kind.icon, contentDescription = null, tint = colors.content, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text("${slice.count} 个文件", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(Formatters.size(slice.bytes), style = MaterialTheme.typography.bodyMedium)
            Text("${pct.toInt()}%", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FileRow(file: ScannedFile) {
    val scheme = MaterialTheme.colorScheme
    val colors = KindPalette.colors(file.kind, true, scheme, false)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Icon(file.kind.icon, contentDescription = null, tint = colors.content, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text(file.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(Formatters.size(file.size), style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun DuplicatesTab(groups: List<DuplicateGroup>, busy: Boolean, onScan: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        androidx.compose.material3.FilledTonalButton(onClick = onScan, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text(if (groups.isEmpty()) "扫描重复文件" else "重新扫描")
        }
        Spacer(Modifier.height(12.dp))
        if (groups.isEmpty()) {
            Text(
                "重复文件会按大小 → 文件头哈希 → 完整 SHA-256 三个阶段查找，只读取真正可疑的文件。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            val totalWaste = groups.sumOf { it.wastedBytes }
            Text("发现 ${groups.size} 组重复，可释放 ${Formatters.size(totalWaste)}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(groups) { g ->
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text("${g.files.size} 个相同文件 · 每个 ${Formatters.size(g.size)}", style = MaterialTheme.typography.bodyLarge)
                            Text("可释放 ${Formatters.size(g.wastedBytes)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            g.files.take(4).forEach { Text(it.path, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LargestTab(files: List<ScannedFile>, busy: Boolean, onScan: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        androidx.compose.material3.FilledTonalButton(onClick = onScan, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text(if (files.isEmpty()) "查找大文件" else "重新扫描")
        }
        Spacer(Modifier.height(12.dp))
        if (files.isEmpty()) {
            Text("扫描并列出占用空间最大的 30 个文件。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(files) { FileRow(it) }
            }
        }
    }
}
