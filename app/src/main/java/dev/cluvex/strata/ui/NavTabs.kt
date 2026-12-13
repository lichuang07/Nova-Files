package dev.cluvex.strata.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

import dev.cluvex.strata.R

/** 首页伪标签的固定 id：与真实的本地/网络窗口标签平级存在，恒为第一个且不可关闭。 */
const val HOME_TAB_ID = -1L

data class NavTab(
    val id: Long,
    val label: String,
    val kind: Kind,
    val closable: Boolean = true,
) {
    enum class Kind { HOME, LOCAL, REMOVABLE, REMOTE }
}

/** 共享标签栏的渲染数据与回调；在 AppShell 中构造唯一一份，全局共用。 */
data class NavTabBarState(
    val tabs: List<NavTab>,
    val activeId: Long,
    val onSelect: (Long) -> Unit,
    val onClose: (Long) -> Unit,
)

/**
 * v5.7：首页 / 本地目录 / 网络存储同级的标签栏。
 * 首页固定在最左、不可关闭；点击标签直接切换。整屏左右滑动切页的手势在 AppShell 内容区统一处理，
 * 这里只负责渲染与点击。v5.7 去掉 + 按钮（新标签移到「更多」菜单），标签均分宽度。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NavTabBar(state: NavTabBarState) {
    val colors = MaterialTheme.colorScheme
    val canCloseAny = state.tabs.count { it.kind != NavTab.Kind.HOME } > 1
    Row(
        Modifier
            .fillMaxWidth()
            .height(46.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        state.tabs.forEach { tab ->
            // v6.10：按 id 分组，标签增删时动画状态不会错位
            key(tab.id) {
                val active = tab.id == state.activeId
                val motion = MaterialTheme.motionScheme
                // 选中态颜色平滑过渡，避免点击瞬间"跳色"
                val tint by animateColorAsState(
                    if (active) colors.primary else colors.onSurfaceVariant,
                    motion.fastEffectsSpec(),
                    label = "tabTint",
                )
                val indicatorColor by animateColorAsState(
                    if (active) colors.primary else Color.Transparent,
                    motion.fastEffectsSpec(),
                    label = "tabIndicatorColor",
                )
                // 指示条随选中变长、变透明，切换时有"生长"感而非突然出现
                val indicatorWidth by animateDpAsState(
                    if (active) 24.dp else 10.dp,
                    motion.fastSpatialSpec(),
                    label = "tabIndicatorWidth",
                )
                val icon: ImageVector = when (tab.kind) {
                    NavTab.Kind.HOME -> Icons.Rounded.Home
                    NavTab.Kind.REMOTE -> Icons.Rounded.Cloud
                    NavTab.Kind.REMOVABLE -> Icons.Rounded.Usb
                    NavTab.Kind.LOCAL -> Icons.Rounded.Folder
                }
                Column(
                    Modifier
                        .weight(1f, fill = false)
                        .clickable { state.onSelect(tab.id) }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = tint)
                        Spacer(Modifier.width(5.dp))
                        Text(
                            tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.sizeIn(maxWidth = 96.dp),
                        )
                        if (tab.closable && canCloseAny) {
                            IconButtonPlaceholder(onClick = { state.onClose(tab.id) }, tint = tint)
                        }
                    }
                    Box(
                        Modifier
                            .padding(top = 2.dp)
                            .size(width = indicatorWidth, height = 2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(indicatorColor),
                    )
                }
            }
        }
    }
}

/** 标签上的关闭小按钮（无涟漪的轻量点击区）。 */
@Composable
private fun IconButtonPlaceholder(onClick: () -> Unit, tint: Color) {
    Box(
        Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Rounded.Close,
            contentDescription = stringResource(R.string.nova_close_tab),
            modifier = Modifier.size(13.dp),
            tint = tint,
        )
    }
}
