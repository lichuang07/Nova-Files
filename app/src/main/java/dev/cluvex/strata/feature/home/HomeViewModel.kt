package dev.cluvex.strata.feature.home

import android.app.Application
import android.os.Environment
import android.os.StatFs
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.cluvex.strata.core.analysis.CategorySlice
import dev.cluvex.strata.core.analysis.StorageAnalyzer
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.core.util.FileKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class HomeState(
    val loading: Boolean = true,
    val totalBytes: Long = 0L,
    val freeBytes: Long = 0L,
    val slices: List<CategorySlice> = emptyList(),
    val scannedFiles: Long = 0L,
    val recentFiles: List<FileItem> = emptyList(),
    val categorySamples: Map<FileKind, FileItem> = emptyMap(),
)

/**
 * Backing data for the Nova home dashboard. Runs all filesystem work on IO and
 * reuses [StorageAnalyzer] so home and the full analysis screen stay consistent.
 */
class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val root: File = Environment.getExternalStorageDirectory()
        ?: File("/storage/emulated/0")

    private var refreshJob: Job? = null

    init {
        // v6.5：先秒显上次扫描的缓存，再在后台静默刷新——
        // 大存储上全盘遍历要好几秒，不该让用户每次进首页都盯着"正在读取…"。
        restoreFromCache()
        refresh()
    }

    /** 用上次的磁盘快照填充界面；容量是即时的，每次现读。 */
    private fun restoreFromCache() {
        val snap = HomeCache.load(getApplication<Application>()) ?: return
        if (snap.slices.isEmpty()) return
        val (free, total) = readStorage()
        _state.value = HomeState(
            loading = false,
            totalBytes = total,
            freeBytes = free,
            slices = snap.slices,
            scannedFiles = snap.scanned,
            recentFiles = snap.recent,
            categorySamples = emptyMap(),
        )
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            // 没有缓存时才显示加载态；有缓存就静默刷新，避免闪一下"正在读取…"
            if (_state.value.slices.isEmpty()) _state.value = _state.value.copy(loading = true)
            val data = withContext(Dispatchers.IO) { collect() }
            _state.value = data.copy(loading = false)
            withContext(Dispatchers.IO) {
                HomeCache.save(getApplication<Application>(), data.slices, data.scannedFiles, data.recentFiles)
            }
        }
    }

    private fun readStorage(): Pair<Long, Long> = try {
        val stat = StatFs(root.path)
        // totalBytes / availableBytes 本身就是字节数（API 18+），不能再乘 blockSize。
        // 旧代码多乘了一次 blockSize（通常 4096），把 128GB 显示成了几百 PB。
        stat.availableBytes to stat.totalBytes
    } catch (_: Throwable) {
        0L to 0L
    }

    private suspend fun collect(): HomeState {
        val (free, total) = readStorage()

        val cutoff = System.currentTimeMillis() - 1000L * 60 * 60 * 24 * 30 // 最近 30 天
        // v6.4：改由 StorageAnalyzer.dashboard 一次全盘遍历统计各类别计数/字节与最近文件。
        // 与「点分类进入的全盘筛选」共用同一套 walk 排除规则，首页角标和筛选页计数不再两套口径。
        val dash = try {
            StorageAnalyzer(root).dashboard(recentSince = cutoff)
        } catch (_: Throwable) {
            null
        }

        return HomeState(
            totalBytes = total,
            freeBytes = free,
            slices = dash?.tallies?.map { CategorySlice(it.kind, it.bytes, it.count) } ?: emptyList(),
            scannedFiles = dash?.scanned ?: 0L,
            recentFiles = dash?.recent ?: emptyList(),
            categorySamples = emptyMap(),
        )
    }

    companion object {
        fun factory(app: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                    HomeViewModel(app) as T
            }
    }

}
