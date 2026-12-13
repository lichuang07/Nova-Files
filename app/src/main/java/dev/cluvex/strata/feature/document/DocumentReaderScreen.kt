package dev.cluvex.strata.feature.document

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mjrfusion.docxion.bridge.DocxionWebViewApi
import com.mjrfusion.docxion.bridge.Theme
import com.mjrfusion.docxion.callback.DocxionCallbacks
import com.mjrfusion.docxion.ui.compose.DocxionViewer
import dev.cluvex.strata.R
import dev.cluvex.strata.ui.isolated
import java.io.File

/**
 * v6.0：Office 文档预览页（docx/xlsx/pptx）。
 * 基于 Docxion（Apache 2.0，底层 Flyfish 渲染引擎），支持翻页、缩放、搜索、文字选择。
 * 在 WebView viewer 就绪后打开本地绝对路径；主题跟随系统；错误时提供「用其他应用打开」兜底。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DocumentReaderScreen(
    path: String,
    darkTheme: Boolean,
    onBack: () -> Unit,
    onOpenWith: () -> Unit,
) {
    val file = remember(path) { File(path) }
    var api by remember { mutableStateOf<DocxionWebViewApi?>(null) }
    var ready by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var dark by remember(darkTheme) { mutableStateOf(darkTheme) }

    BackHandler(onBack = onBack)

    // viewer 就绪后打开文档；onError 时展示兜底页
    val callbacks = remember {
        object : DocxionCallbacks {
            override fun onReady(timestamp: Long) {
                // 只置就绪标记；真正的打开交给下面的 DisposableEffect。
                // 旧代码此处也 openFile，与 DisposableEffect 同时触发会把同一文档打开两次
                // （表现为闪一下、滚动位置被重置）。
                ready = true
            }

            override fun onError(message: String, code: String?) {
                if (message.isNotBlank()) errorMessage = message
            }
        }
    }

    // 唯一的打开入口：api 与 ready 就绪后应用主题、打开文档并适应宽度。
    // 同时覆盖「api 晚于 ready 到达」与「ready 晚于 api 到达」两种时序。
    DisposableEffect(api, ready) {
        if (api != null && ready) {
            api?.setTheme(if (dark) Theme.DARK else Theme.LIGHT)
            api?.openFile(path)
            api?.fitToWidth()
        }
        onDispose { }
    }

    Scaffold(
        modifier = Modifier.testTag("document-reader"),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
                title = {
                    Text(remember(path) { file.name }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                actions = {
                    IconButton(onClick = {
                        dark = !dark
                        api?.setTheme(if (dark) Theme.DARK else Theme.LIGHT)
                    }) {
                        Icon(
                            if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(R.string.nova_toggle_theme),
                        )
                    }
                    IconButton(onClick = onOpenWith) {
                        Icon(
                            Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.common_open_with),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            DocxionViewer(
                modifier = Modifier.fillMaxSize(),
                callbacks = callbacks,
                onApiCreated = { created -> api = created },
            )

            if (!ready && errorMessage == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(Modifier.size(44.dp), strokeWidth = 3.dp)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            stringResource(R.string.nova_document_loading),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            errorMessage?.let { msg ->
                DocumentError(file.name, msg, onOpenWith)
            }
        }
    }
}

@Composable
private fun DocumentError(name: String, message: String, onOpenWith: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(
            12.dp,
            Alignment.CenterVertically,
        ),
    ) {
        Icon(
            Icons.Rounded.Description,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(stringResource(R.string.document_preview_failed), style = MaterialTheme.typography.titleMedium)
        Text(
            isolated(message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Button(onClick = onOpenWith) {
            Text(stringResource(R.string.document_open_other_app))
        }
    }
}
