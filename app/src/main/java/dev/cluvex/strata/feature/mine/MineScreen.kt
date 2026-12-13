package dev.cluvex.strata.feature.mine

import android.app.Application
import android.os.Environment
import java.io.File
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.cluvex.strata.R
import dev.cluvex.strata.ui.nova.GlassCard
import dev.cluvex.strata.ui.nova.NovaBrand
import dev.cluvex.strata.ui.nova.NovaMotion

/**
 * Nova Files「我的」页面 —— 品牌展示 + 存储概览 + 设置与工具聚合入口。
 * 采用星云深空视觉，作为底部导航的第四极。
 */
@Composable
fun MineScreen(
    onOpenSettings: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenRecycleBin: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val context = LocalContext.current
    var used by remember { mutableStateOf(0L) }
    var total by remember { mutableStateOf(1L) }
    var appear by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // v5.12：外部存储在部分机型/无存储权限时可能返回 null 或抛异常，加防御避免进入本页就闪退
        runCatching {
            val path = Environment.getExternalStorageDirectory()
                ?: File("/storage/emulated/0")
            total = path.totalSpace.coerceAtLeast(1)
            used = (total - path.usableSpace).coerceIn(0L, total)
        }
        appear = true
    }

    val progress by animateFloatAsState(
        targetValue = if (total > 0) used.toFloat() / total.coerceAtLeast(1) else 0f,
        animationSpec = NovaMotion.slow(),
        label = "storage",
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(pad)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            // 品牌头图
            BrandHero()
            Spacer(Modifier.height(20.dp))

            // 存储概览卡
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = if (appear) 1f else 0f },
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Storage, null, tint = NovaBrand.Aurora, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(R.string.nova_storage_overview), style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(16.dp))
                    val usedGb = used / (1024f * 1024 * 1024)
                    val totalGb = total / (1024f * 1024 * 1024)
                    Text(
                        text = "%.1f GB".format(usedGb),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.nova_used_of_total, totalGb),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(progress.coerceIn(0f, 1f))
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(NovaBrand.Aurora),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // 工具分组
            SectionTitle(stringResource(R.string.nova_quick_tools))
            Spacer(Modifier.height(8.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), glowAlpha = 0.12f) {
                Column(Modifier.padding(vertical = 6.dp)) {
                    MineItem(Icons.Rounded.FolderSpecial, stringResource(R.string.nova_storage_analysis), stringResource(R.string.nova_storage_analysis_desc), NovaBrand.NebulaBright, onOpenAnalysis)
                    MineItem(Icons.Rounded.DeleteSweep, stringResource(R.string.nova_recycle_bin), stringResource(R.string.nova_recycle_bin_desc), NovaBrand.Rose, onOpenRecycleBin)
                    MineItem(Icons.Rounded.Apps, stringResource(R.string.nova_apps), stringResource(R.string.nova_apps_desc), NovaBrand.Stardust, onOpenApps)
                    MineItem(Icons.Rounded.Shield, stringResource(R.string.nova_vault), stringResource(R.string.nova_vault_desc), NovaBrand.Aurora, onOpenVault)
                }
            }
            Spacer(Modifier.height(12.dp))

            SectionTitle(stringResource(R.string.nova_personalize))
            Spacer(Modifier.height(8.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), glowAlpha = 0.12f) {
                Column(Modifier.padding(vertical = 6.dp)) {
                    MineItem(Icons.Rounded.Palette, stringResource(R.string.nova_appearance), stringResource(R.string.nova_appearance_desc), NovaBrand.NebulaBright, onOpenAppearance)
                    MineItem(Icons.Rounded.Settings, stringResource(R.string.nova_settings), stringResource(R.string.nova_settings_desc), NovaBrand.Stardust, onOpenSettings)
                    MineItem(Icons.Rounded.Info, stringResource(R.string.nova_about), stringResource(R.string.nova_about_desc), NovaBrand.Aurora, onOpenAbout)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.nova_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun BrandHero() {
    val lift by animateFloatAsState(targetValue = 1f, animationSpec = NovaMotion.medium(), label = "hero")
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .graphicsLayer { alpha = lift }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(NovaBrand.Nebula),
            contentAlignment = Alignment.Center,
        ) {
            Text("N", color = androidx.compose.ui.graphics.Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                "Nova Files",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(R.string.nova_slogan),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp),
    )
}

@Composable
private fun MineItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        color = androidx.compose.ui.graphics.Color.Transparent,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.Rounded.ArrowForwardIos,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
