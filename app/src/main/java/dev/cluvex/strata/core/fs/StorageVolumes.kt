package dev.cluvex.strata.core.fs

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import android.os.storage.StorageVolume
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** 一个已挂载的可移动存储卷（U 盘 / SD 卡）。 */
data class RemovableVolume(
    val id: String,
    val label: String,
    val path: String,
) {
    fun totalBytes(): Long = runCatching { StatFs(path).totalBytes }.getOrDefault(0L)

    fun freeBytes(): Long = runCatching { StatFs(path).availableBytes }.getOrDefault(0L)
}

/**
 * 枚举系统已挂载的可移动存储卷（U 盘 / SD 卡）。
 *
 * 优先走 StorageManager.storageVolumes（能拿到系统给的名称与可移除标记）；
 * 某些 ROM 的卷不返回挂载路径，再用扫描 /storage 目录兜底。
 */
object StorageVolumes {

    fun list(context: Context): List<RemovableVolume> {
        val found = LinkedHashMap<String, RemovableVolume>()

        val manager = runCatching {
            context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager
        }.getOrNull()

        if (manager != null) {
            runCatching {
                for (volume in manager.storageVolumes) {
                    if (!volume.isRemovable) continue
                    if (volume.state != Environment.MEDIA_MOUNTED &&
                        volume.state != Environment.MEDIA_MOUNTED_READ_ONLY
                    ) {
                        continue
                    }
                    val path = volumePath(volume) ?: continue
                    val description = runCatching { volume.getDescription(context) }
                        .getOrNull()
                        .orEmpty()
                    val fallback = path.substringAfterLast('/')
                    val label = description.ifBlank { fallback }.trim()
                    val id = runCatching { volume.uuid }.getOrNull() ?: fallback
                    found[path] = RemovableVolume(id = id, label = label, path = path)
                }
            }
        }

        // 兜底：直接用 /storage 下除 emulated/self 之外的挂载点
        runCatching {
            File("/storage").listFiles()?.forEach { dir ->
                if (!dir.isDirectory) return@forEach
                val name = dir.name
                if (name == "emulated" || name == "self" || name == "enc_emulated") return@forEach
                if (!dir.canRead()) return@forEach
                val path = dir.absolutePath
                if (found.containsKey(path)) return@forEach
                found[path] = RemovableVolume(id = name, label = name, path = path)
            }
        }

        return found.values.sortedBy { it.label.lowercase() }
    }

    @Suppress("DEPRECATION")
    private fun volumePath(volume: StorageVolume): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return runCatching { volume.directory?.absolutePath }.getOrNull()
        }
        return runCatching {
            StorageVolume::class.java.getMethod("getPath").invoke(volume) as? String
        }.getOrNull()
    }
}

/**
 * Compose 侧的可移动卷列表：首次枚举 + 监听系统挂载/卸载广播，插拔即时刷新。
 */
@Composable
fun rememberRemovableVolumes(): List<RemovableVolume> {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // v6.12：枚举卷要读 StorageManager 再扫一遍 /storage，是真正的 IO。
    // 放在组合期同步做会卡住首帧（首页/邻页滑进来时最明显，表现为页面闪一下），
    // 这里统一挪到后台线程，先给出空列表，读完再补上。
    var volumes by remember { mutableStateOf<List<RemovableVolume>>(emptyList()) }

    DisposableEffect(context) {
        fun reload() {
            scope.launch {
                volumes = withContext(Dispatchers.IO) { StorageVolumes.list(context) }
            }
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) = reload()
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_MEDIA_MOUNTED)
            addAction(Intent.ACTION_MEDIA_UNMOUNTED)
            addAction(Intent.ACTION_MEDIA_EJECT)
            addAction(Intent.ACTION_MEDIA_REMOVED)
            addAction(Intent.ACTION_MEDIA_BAD_REMOVAL)
            addDataScheme("file")
        }
        val registered = runCatching {
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED,
            )
        }.isSuccess
        // 注册后立即读一次，避免错过刚插入的卷
        reload()
        onDispose {
            if (registered) runCatching { context.unregisterReceiver(receiver) }
        }
    }

    return volumes
}
