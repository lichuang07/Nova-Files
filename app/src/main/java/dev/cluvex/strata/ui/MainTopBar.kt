package dev.cluvex.strata.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.cluvex.strata.R

/**
 * 文件页「更多」菜单的动作桥。ExplorerScreen 在组合时填入当前状态与回调，
 * AppShell 顶栏在用户点击时读取——这样菜单逻辑仍留在文件页，无需把 dialog 状态整体上移。
 * 普通属性即可：菜单是在点击时读取，不依赖重组传播。
 */
class ExplorerMenuController {
    var canBack: Boolean = false
    var canForward: Boolean = false
    var gridMode: Boolean = false
    var canPaste: Boolean = false
    var tabCount: Int = 0
    // 真实文案由 ExplorerScreen 在组合时写入（stringResource），这里只做空兜底
    var showHiddenLabel: String = ""
    var mountLabel: String? = null
    var sshLabel: String? = null

    var onHome: () -> Unit = {}
    var onBack: () -> Unit = {}
    var onForward: () -> Unit = {}
    var onUp: () -> Unit = {}
    var onToggleView: () -> Unit = {}
    var onWindows: () -> Unit = {}
    var onNewTab: () -> Unit = {}
    var onNewFolder: () -> Unit = {}
    var onNewFile: () -> Unit = {}
    var onSort: () -> Unit = {}
    var onBookmarks: () -> Unit = {}
    var onPaste: () -> Unit = {}
    var onRefresh: () -> Unit = {}
    var onJump: () -> Unit = {}
    var onToggleHidden: () -> Unit = {}
    var onAdvancedSearch: () -> Unit = {}
    var onToggleMount: () -> Unit = {}
    var onSsh: () -> Unit = {}
}

/**
 * v5.7 统一顶栏：左侧菜单按钮 + 中间标签栏 + 右侧搜索与更多。
 * 更多菜单常用项直接列出，冷门项收进二级「更多操作」。
 */
@Composable
fun MainTopBar(
    tabs: NavTabBarState,
    controller: ExplorerMenuController?,
    onOpenDrawer: () -> Unit,
    onSearch: () -> Unit,
    showMore: Boolean = true,
) {
    var moreExpanded by remember { mutableStateOf(false) }
    var submenu by remember { mutableStateOf(false) }

    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(MaterialTheme.colorScheme.surface),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Rounded.Menu, contentDescription = stringResource(R.string.explorer_menu))
        }
        Box(Modifier.weight(1f)) { NavTabBar(tabs) }
        IconButton(onClick = onSearch) {
            Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.explorer_filter))
        }
        if (showMore && controller != null) {
            Box {
                IconButton(onClick = { submenu = false; moreExpanded = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.explorer_options))
                }
                DropdownMenu(
                    expanded = moreExpanded,
                    // 关闭菜单时一并复位二级状态，否则下次打开会直接停在二级菜单
                    onDismissRequest = { moreExpanded = false; submenu = false },
                ) {
                    if (submenu) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.nova_menu_back)) },
                            onClick = { submenu = false },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null) },
                        )
                        HorizontalDivider()
                        DropdownMenuItem(text = { Text(stringResource(R.string.nova_home)) }, onClick = { moreExpanded = false; controller.onHome() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.nova_back)) }, enabled = controller.canBack, onClick = { moreExpanded = false; controller.onBack() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.nova_forward)) }, enabled = controller.canForward, onClick = { moreExpanded = false; controller.onForward() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.nova_windows_manage, controller.tabCount)) }, onClick = { moreExpanded = false; controller.onWindows() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.nova_new_tab)) }, onClick = { moreExpanded = false; controller.onNewTab() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.common_new_file)) }, onClick = { moreExpanded = false; controller.onNewFile() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.common_bookmarks)) }, onClick = { moreExpanded = false; controller.onBookmarks() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.explorer_jump_to_path_more)) }, onClick = { moreExpanded = false; controller.onJump() })
                        DropdownMenuItem(text = { Text(controller.showHiddenLabel) }, onClick = { moreExpanded = false; controller.onToggleHidden() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.explorer_advanced_search)) }, onClick = { moreExpanded = false; controller.onAdvancedSearch() })
                        controller.mountLabel?.let { label ->
                            DropdownMenuItem(text = { Text(label) }, onClick = { moreExpanded = false; controller.onToggleMount() })
                        }
                        controller.sshLabel?.let { label ->
                            DropdownMenuItem(text = { Text(label) }, onClick = { moreExpanded = false; controller.onSsh() })
                        }
                    } else {
                        DropdownMenuItem(
                            text = { Text(stringResource(if (controller.gridMode) R.string.nova_list_view else R.string.nova_grid_view)) },
                            onClick = { moreExpanded = false; controller.onToggleView() },
                        )
                        DropdownMenuItem(text = { Text(stringResource(R.string.common_sort)) }, onClick = { moreExpanded = false; controller.onSort() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.common_new_folder)) }, onClick = { moreExpanded = false; controller.onNewFolder() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.nova_up_level)) }, onClick = { moreExpanded = false; controller.onUp() })
                        if (controller.canPaste) {
                            DropdownMenuItem(text = { Text(stringResource(R.string.explorer_paste_here)) }, onClick = { moreExpanded = false; controller.onPaste() })
                        }
                        DropdownMenuItem(text = { Text(stringResource(R.string.common_refresh)) }, onClick = { moreExpanded = false; controller.onRefresh() })
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.nova_more_actions)) },
                            trailingIcon = { Text("›") },
                            onClick = { submenu = true },
                        )
                    }
                }
            }
        }
    }
}
