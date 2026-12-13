package dev.cluvex.strata.ui.drawer

import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.res.stringResource
import dev.cluvex.strata.R
import dev.cluvex.strata.core.vault.Vault
import dev.cluvex.strata.core.vault.VaultStore
import android.os.StatFs
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.materialkolor.hct.Hct
import com.materialkolor.ktx.toColor
import com.materialkolor.ktx.toHct
import com.materialkolor.temperature.TemperatureCache
import dev.cluvex.strata.core.bookmarks.Bookmark
import dev.cluvex.strata.core.fs.rememberRemovableVolumes
import dev.cluvex.strata.core.model.MotionStyle
import dev.cluvex.strata.core.remote.RemoteConnection
import dev.cluvex.strata.core.util.Formatters
import dev.cluvex.strata.ui.theme.LocalAppearance
import kotlin.math.roundToInt

class DrawerActions(
    val onShortcut: (String) -> Unit,
    val onBookmark: (Bookmark) -> Unit,
    val onRecycleBin: () -> Unit,
    val onApps: () -> Unit,
    val onNetwork: () -> Unit,
    val onStorage: (RemoteConnection) -> Unit,
    val onLanguages: () -> Unit,
    val onSettings: () -> Unit,
    val onShare: () -> Unit,
    val onColorPicker: () -> Unit,
    val onSigningKeys: () -> Unit,
    val onPlugins: () -> Unit,
    val onStorageAnalysis: () -> Unit = {},
    val onVault: () -> Unit = {},
    val onHome: () -> Unit = {},
    val onFiles: () -> Unit = {},
    val onMine: () -> Unit = {},
)

private class DrawerLink(val label: String, val icon: ImageVector, val onClick: () -> Unit)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StrataDrawerContent(
    root: String,
    rootMode: Boolean,
    bookmarks: List<Bookmark>,
    storages: List<RemoteConnection>,
    open: Boolean,
    closed: Boolean,
    actions: DrawerActions,
) {
    val reduced = LocalAppearance.current.motion == MotionStyle.REDUCED
    val entrance = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(open, closed, reduced) {
        when {
            reduced -> entrance.snapTo(1f)
            open -> entrance.animateTo(1f, tween(900, easing = LinearEasing))
            closed -> entrance.snapTo(0f)
        }
    }
    var section = 0
    fun Modifier.stagger(): Modifier {
        val index = section++
        return graphicsLayer {
            val local = ((entrance.value - index * 0.04f) / 0.4f).coerceIn(0f, 1f)
            alpha = local
            translationY = (1f - local) * 12.dp.toPx()
        }
    }

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp, bottom = 20.dp)
            .testTag("strata-drawer"),
    ) {
        val removableVolumes = rememberRemovableVolumes()
        Brand(reduced, Modifier.stagger())
        // v5.11：主导航三项压成横向一行；内部存储/位置首页已有，侧栏不再重复
        Row(
            Modifier
                .fillMaxWidth()
                .stagger()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                DrawerLink("文件", Icons.Rounded.Folder, actions.onFiles),
                DrawerLink("首页", Icons.Rounded.Home, actions.onHome),
                DrawerLink("我的", Icons.Rounded.Person, actions.onMine),
            ).forEach { link ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { link.onClick() },
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            link.icon,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            link.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        if (bookmarks.isNotEmpty()) {
            SectionTitle(stringResource(R.string.common_bookmarks), Modifier.stagger())
            LazyRow(
                modifier = Modifier.fillMaxWidth().stagger(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp),
            ) {
                items(bookmarks, key = { it.path }) { b -> BookmarkChip(b) { actions.onBookmark(b) } }
            }
        }

        // v6.6：已挂载的 U 盘 / SD 卡（有才显示），插拔由系统广播自动刷新
        if (removableVolumes.isNotEmpty()) {
            SectionTitle(stringResource(R.string.nova_storage_devices), Modifier.stagger())
            DrawerGroup(
                removableVolumes.map { volume ->
                    DrawerLink(volume.label, Icons.Rounded.Usb) { actions.onShortcut(volume.path) }
                },
                Modifier.stagger(),
            )
        }

        SectionTitle(stringResource(R.string.drawer_system), Modifier.stagger())
        val rootLabel = stringResource(R.string.drawer_root)
        val dataLabel = stringResource(R.string.drawer_data)
        val systemLabel = stringResource(R.string.drawer_system_folder)
        DrawerGroup(
            buildList {
                add(DrawerLink(rootLabel, Icons.Rounded.Folder) { actions.onShortcut("/") })
                if (rootMode) {
                    add(DrawerLink(dataLabel, Icons.Rounded.Storage) { actions.onShortcut("/data") })
                    add(DrawerLink(systemLabel, Icons.Rounded.Memory) { actions.onShortcut("/system") })
                }
            },
            Modifier.stagger(),
        )

        SectionTitle(stringResource(R.string.remote_title), Modifier.stagger())
        val manageLabel = stringResource(R.string.drawer_manage_storages)
        val sharingLabel = stringResource(R.string.drawer_wifi_sharing)
        DrawerGroup(
            buildList {
                add(DrawerLink(manageLabel, Icons.Rounded.Cloud, actions.onNetwork))
                // v5.1：具体连接已在顶部网络标签与首页直达，侧栏不再逐条平铺
                add(DrawerLink(sharingLabel, Icons.Rounded.Wifi, actions.onShare))
            },
            Modifier.stagger(),
        )

        SectionTitle(stringResource(R.string.common_tools), Modifier.stagger())
        // v5.1：侧栏不再平铺所有冷门工具，点「更多工具」才展开
        var showMoreTools by remember { mutableStateOf(false) }
        DrawerGroup(
            buildList {
                add(DrawerLink("存储分析", Icons.Rounded.Storage, actions.onStorageAnalysis))
                add(DrawerLink(stringResource(R.string.apps_title), Icons.Rounded.Apps, actions.onApps))
                add(DrawerLink(if (showMoreTools) "收起工具" else "更多工具", Icons.Rounded.Extension) { showMoreTools = !showMoreTools })
            },
            Modifier.stagger(),
        )
        if (showMoreTools) {
            DrawerGroup(
                listOf(
                    DrawerLink(stringResource(R.string.drawer_languages), Icons.Rounded.Terminal, actions.onLanguages),
                    DrawerLink(stringResource(R.string.color_picker_title), Icons.Rounded.Palette, actions.onColorPicker),
                    DrawerLink(stringResource(R.string.keys_title), Icons.Rounded.Key, actions.onSigningKeys),
                    DrawerLink(stringResource(R.string.plugin_title), Icons.Rounded.Extension, actions.onPlugins),
                ),
                Modifier.stagger(),
            )
        }

        VaultCard(actions.onVault, Modifier.stagger().padding(top = 22.dp))

        Row(
            Modifier.fillMaxWidth().stagger().padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            FooterButton(stringResource(R.string.common_recycle_bin), Icons.Rounded.DeleteSweep, leading = true, modifier = Modifier.weight(1f), onClick = actions.onRecycleBin)
            FooterButton(stringResource(R.string.common_settings), Icons.Rounded.Settings, leading = false, modifier = Modifier.weight(1f), onClick = actions.onSettings)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Brand(reduced: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        StrataMark(reduced, Modifier.size(40.dp))
        Column(Modifier.padding(start = 12.dp)) {
            Text("Nova Files", style = MaterialTheme.typography.headlineSmallEmphasized, color = colors.onSurface)
            Text(stringResource(R.string.drawer_tagline), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun StrataMark(reduced: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.clip(RoundedCornerShape(12.dp)).background(colors.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text("N", style = MaterialTheme.typography.titleLarge, color = colors.onPrimary)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StorageStrata(path: String, open: Boolean, reduced: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val usage = remember(path) { runCatching { StatFs(path).let { it.availableBytes to it.totalBytes } }.getOrNull() }
    val used = usage?.let { (free, total) -> if (total > 0) (1f - free.toFloat() / total).coerceIn(0f, 1f) else 0f } ?: 0f
    val fill by animateFloatAsState(if (open || reduced) used else 0f, if (reduced) snap() else spring(dampingRatio = 0.62f, stiffness = 90f))
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(30.dp),
        color = colors.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth().testTag("drawer-storage"),
    ) {
        Column(Modifier.padding(start = 18.dp, end = 14.dp, top = 16.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.model_start_home), style = MaterialTheme.typography.titleMediumEmphasized)
                    if (usage != null && usage.second > 0) {
                        Text(
                            stringResource(R.string.drawer_free_of, Formatters.size(usage.first), Formatters.size(usage.second)),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(stringResource(R.string.ui_percent, (used * 100).roundToInt()), style = MaterialTheme.typography.labelLarge, color = colors.onPrimaryContainer)
                }
            }
            androidx.compose.foundation.layout.Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.surfaceContainerHighest),
            ) {
                androidx.compose.foundation.layout.Box(
                    Modifier
                        .fillMaxWidth(fill.coerceIn(0f, 1f))
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.primary),
                )
            }
        }
    }
}

@Composable
private fun rememberPlacePalette(count: Int): List<Pair<Color, Color>> {
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < 0.5f
    val seed = colors.primary
    return remember(seed, dark, count) {
        val hues = runCatching { TemperatureCache(seed.toHct()).getAnalogousColors(count, 9) }.getOrNull()
            ?.map { it.hue }
            ?.takeIf { it.size == count }
            ?: List(count) { (seed.toHct().hue + it * 360.0 / count) % 360.0 }
        hues.map { hue ->
            val container = Hct.from(hue, 42.0, if (dark) 30.0 else 90.0).toColor()
            val content = Hct.from(hue, 48.0, if (dark) 90.0 else 25.0).toColor()
            container to content
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BookmarkChip(bookmark: Bookmark, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = onClick, shape = CircleShape, color = colors.surfaceContainerHigh) {
        Row(Modifier.padding(start = 6.dp, end = 16.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(colors.tertiaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    bookmark.name.take(1).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onTertiaryContainer,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(bookmark.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SectionTitle(text: String, modifier: Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 8.dp, top = 22.dp, bottom = 10.dp).semantics { heading() },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DrawerGroup(links: List<DrawerLink>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        links.forEachIndexed { i, link ->
            SegmentedListItem(
                onClick = link.onClick,
                shapes = ListItemDefaults.segmentedShapes(i, links.size),
                colors = ListItemDefaults.segmentedColors(containerColor = colors.surfaceBright),
                leadingContent = {
                    Box(
                        Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(colors.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(link.icon, contentDescription = null, tint = colors.onSecondaryContainer, modifier = Modifier.size(20.dp))
                    }
                },
            ) {
                Text(link.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VaultCard(onClick: () -> Unit, modifier: Modifier) {
    val state by remember { if (Vault.ready) Vault.store.state else kotlinx.coroutines.flow.MutableStateFlow(VaultStore.State.NONE) }.collectAsState()
    val open = state == VaultStore.State.UNLOCKED
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = modifier.fillMaxWidth().testTag("drawer-vault"),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.tertiary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (open) Icons.Rounded.LockOpen else Icons.Rounded.EnhancedEncryption,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.vault_drawer), style = MaterialTheme.typography.titleMediumEmphasized)
                Text(
                    stringResource(
                        when (state) {
                            VaultStore.State.NONE -> R.string.vault_drawer_none
                            VaultStore.State.LOCKED -> R.string.vault_status_locked
                            VaultStore.State.UNLOCKED -> R.string.vault_status_open
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FooterButton(label: String, icon: ImageVector, leading: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val outer = 28.dp
    val inner = 8.dp
    val shape = if (leading) {
        RoundedCornerShape(topStart = outer, bottomStart = outer, topEnd = inner, bottomEnd = inner)
    } else {
        RoundedCornerShape(topStart = inner, bottomStart = inner, topEnd = outer, bottomEnd = outer)
    }
    FilledTonalButton(
        onClick = onClick,
        shapes = ButtonShapes(shape = shape, pressedShape = RoundedCornerShape(16.dp)),
        modifier = modifier.heightIn(min = 60.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
