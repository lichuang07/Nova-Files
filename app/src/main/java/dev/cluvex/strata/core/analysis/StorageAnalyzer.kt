package dev.cluvex.strata.core.analysis

import dev.cluvex.strata.core.util.FileKind
import dev.cluvex.strata.core.util.FileKinds
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import java.io.File
import java.security.MessageDigest
import java.util.PriorityQueue

/** One category slice of the storage pie. */
data class CategorySlice(val kind: FileKind, val bytes: Long, val count: Long)

/** 首页仪表盘的单个类别计数（与全盘筛选同口径）。 */
data class KindTally(val kind: FileKind, val count: Long, val bytes: Long)

/** 首页仪表盘一次遍历的结果：类别计数 + 扫描文件数 + 最近文件。 */
data class Dashboard(
    val tallies: List<KindTally>,
    val scanned: Long,
    val recent: List<dev.cluvex.strata.core.model.FileItem>,
)

/** Result of a full storage scan. */
data class AnalysisResult(
    val totalBytes: Long,
    val usedBytes: Long,
    val slices: List<CategorySlice>,
    val scannedFiles: Long,
    val largest: List<ScannedFile>,
    val durationMs: Long,
)

/** A file surfaced by analysis tools. */
data class ScannedFile(val path: String, val name: String, val size: Long, val kind: FileKind)

/** A set of byte-identical files. */
data class DuplicateGroup(val size: Long, val hash: String, val files: List<ScannedFile>) {
    val wastedBytes: Long get() = size * (files.size - 1L).coerceAtLeast(0)
}

/** Cleanable junk grouped by reason. */
data class JunkGroup(val type: JunkType, val files: List<ScannedFile>) {
    val bytes: Long get() = files.sumOf { it.size }
}

enum class JunkType { TEMP_FILES, EMPTY_FOLDERS, ZERO_BYTE_FILES, APK_FILES, THUMBNAILS }

/**
 * Read-only storage analysis over primary external storage.
 *
 * Ported in spirit from Findex (Apache-2.0) and adapted to Strata's [FileKind] model.
 * All heavy work runs on [Dispatchers.IO] and honours coroutine cancellation.
 */
class StorageAnalyzer(private val root: File = android.os.Environment.getExternalStorageDirectory()) {

    private data class RawFile(val file: File, val size: Long, val kind: FileKind)

    /** Walk primary storage, skipping private app data, recycle bin and the encrypted vault. */
    private fun walk(): Sequence<File> {
        val dataDir = File(root, "Android/data").absolutePath
        val obbDir = File(root, "Android/obb").absolutePath
        fun excluded(f: File): Boolean {
            val p = f.absolutePath
            return f.name == ".nova" ||
                f.name == ".FindexVault" || f.name == ".FindexTrash" ||
                p.startsWith(dataDir) || p.startsWith(obbDir)
        }
        return root.walkTopDown().onEnter { !excluded(it) }.filterNot(::excluded)
    }

    private fun kindOf(file: File): FileKind = when {
        file.isDirectory -> FileKind.FOLDER
        else -> FileKinds.of(dev.cluvex.strata.core.model.FileItem.of(file))
    }

    /**
     * v6.4 首页仪表盘：一次全盘遍历同时得到各类别计数/字节与最近文件。
     * 复用 [walk] 的排除规则，因此首页角标与「点分类进入的全盘筛选」计数完全同源，
     * 不会再出现首页显示 128 项、筛选页显示 3412 项的两套口径。
     * [limit] 防止超大存储一次性扫描过久（默认 6 万文件）。
     */
    suspend fun dashboard(recentSince: Long, recentLimit: Int = 8, limit: Int = 60000): Dashboard =
        withContext(Dispatchers.IO) {
            val counts = HashMap<FileKind, Long>()
            val bytes = HashMap<FileKind, Long>()
            val recent = ArrayList<dev.cluvex.strata.core.model.FileItem>()
            var scanned = 0L
            for (f in walk()) {
                if (scanned >= limit) break
                currentCoroutineContext().ensureActive()
                if (!f.isFile) continue
                val item = dev.cluvex.strata.core.model.FileItem.of(f)
                val kind = kindOf(f)
                scanned++
                counts[kind] = (counts[kind] ?: 0L) + 1
                bytes[kind] = (bytes[kind] ?: 0L) + item.size
                if (item.lastModified >= recentSince && !item.isHidden) recent.add(item)
            }
            val tallies = counts.entries
                .filter { it.key != FileKind.FOLDER && it.key != FileKind.ENCRYPTED }
                .map { KindTally(it.key, it.value, bytes[it.key] ?: 0L) }
                .sortedByDescending { it.bytes }
            Dashboard(
                tallies = tallies,
                scanned = scanned,
                recent = recent.sortedByDescending { it.lastModified }.take(recentLimit),
            )
        }

    /** Full pie-chart style scan: category totals plus the top files by size. */
    suspend fun analyze(topN: Int = 12): AnalysisResult = withContext(Dispatchers.IO) {
        val started = System.currentTimeMillis()
        val totals = LinkedHashMap<FileKind, Long>()
        val counts = LinkedHashMap<FileKind, Long>()
        val heap = PriorityQueue<RawFile>(topN + 1, compareBy { it.size })
        var files = 0L
        for (f in walk()) {
            currentCoroutineContext().ensureActive()
            if (!f.isFile) continue
            val size = runCatching { f.length() }.getOrDefault(0L)
            val kind = kindOf(f)
            totals[kind] = (totals[kind] ?: 0L) + size
            counts[kind] = (counts[kind] ?: 0L) + 1
            files++
            heap.add(RawFile(f, size, kind))
            if (heap.size > topN) heap.poll()
        }
        val slices = totals.entries
            .sortedByDescending { it.value }
            .map { CategorySlice(it.key, it.value, counts[it.key] ?: 0L) }
        val used = slices.filter { it.kind != FileKind.FOLDER }.sumOf { it.bytes }
        val stat = android.os.StatFs(root.path)
        // totalBytes 已是字节数（API 18+），不能再乘 blockSize，否则容量被放大约 4096 倍。
        val total = stat.totalBytes
        val largest = heap.toList().sortedByDescending { it.size }.map { it.scanned() }
        AnalysisResult(total, used, slices, files, largest, System.currentTimeMillis() - started)
    }

    /**
     * v6.1：全盘筛选——返回内部存储中所有属于 [kind] 的文件（跨目录）。
     * 复用 [walk] 的排除规则（跳过私有数据/回收站/保险箱），按修改时间倒序。
     * [limit] 防止超大库一次性占满内存。
     */
    suspend fun filesOfKind(kind: FileKind, limit: Int = 20000): List<dev.cluvex.strata.core.model.FileItem> =
        withContext(Dispatchers.IO) {
            val out = ArrayList<dev.cluvex.strata.core.model.FileItem>()
            for (f in walk()) {
                currentCoroutineContext().ensureActive()
                if (!f.isFile) continue
                val item = dev.cluvex.strata.core.model.FileItem.of(f)
                if (kindOf(f) == kind) {
                    out += item
                    if (out.size >= limit) break
                }
            }
            out.sortByDescending { it.lastModified }
            out
        }

    /** Top-N largest files. */
    suspend fun largestFiles(limit: Int = 30): List<ScannedFile> = withContext(Dispatchers.IO) {
        val heap = PriorityQueue<RawFile>(limit + 1, compareBy { it.size })
        for (f in walk()) {
            currentCoroutineContext().ensureActive()
            if (!f.isFile) continue
            val size = runCatching { f.length() }.getOrDefault(0L)
            heap.add(RawFile(f, size, kindOf(f)))
            if (heap.size > limit) heap.poll()
        }
        heap.toList().sortedByDescending { it.size }.map { it.scanned() }
    }

    /**
     * Byte-identical duplicate groups: group by size, then hash a 64 KB head,
     * then confirm with a full SHA-256 only for remaining candidates.
     */
    suspend fun findDuplicates(minSize: Long = 1024L): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        val bySize = HashMap<Long, MutableList<File>>()
        for (f in walk()) {
            currentCoroutineContext().ensureActive()
            if (!f.isFile) continue
            val size = runCatching { f.length() }.getOrDefault(0L)
            if (size >= minSize) bySize.getOrPut(size) { mutableListOf() } += f
        }
        val headBytes = 64L * 1024L
        val candidates = bySize.values.filter { it.size > 1 }
        val result = mutableListOf<DuplicateGroup>()
        for (sameSize in candidates) {
            currentCoroutineContext().ensureActive()
            val byHead = HashMap<String, MutableList<File>>()
            for (f in sameSize) {
                val h = digest(f, headBytes)
                if (h.isNotEmpty()) byHead.getOrPut(h) { mutableListOf() } += f
            }
            for ((_, group) in byHead) {
                if (group.size < 2) continue
                val byFull = HashMap<String, MutableList<File>>()
                for (f in group) {
                    val h = digest(f, Long.MAX_VALUE)
                    if (h.isNotEmpty()) byFull.getOrPut(h) { mutableListOf() } += f
                }
                for ((hash, identical) in byFull) {
                    if (identical.size < 2) continue
                    val size = identical.first().length()
                    result += DuplicateGroup(
                        size, hash,
                        identical.sortedBy { it.lastModified() }.map { it.scanned() },
                    )
                }
            }
        }
        result.sortedByDescending { it.wastedBytes }
    }

    /** Scan for cleanable junk. */
    suspend fun scanJunk(): List<JunkGroup> = withContext(Dispatchers.IO) {
        val temp = mutableListOf<File>()
        val zips = mutableListOf<File>() // apk files
        val zero = mutableListOf<File>()
        val thumbs = mutableListOf<File>()
        val dirs = mutableListOf<File>()
        val holdsFiles = HashSet<File>()
        val tempExt = setOf("tmp", "temp", "log", "bak", "old", "crdownload", "part")
        for (f in walk()) {
            currentCoroutineContext().ensureActive()
            if (f.isDirectory) {
                if (f.name == ".thumbnails") thumbs += f
                else if (f.parentFile != root && f.name != "Android") dirs += f
                continue
            }
            var parent = f.parentFile
            while (parent != null && holdsFiles.add(parent)) parent = parent.parentFile
            val ext = f.extension.lowercase()
            val size = runCatching { f.length() }.getOrDefault(0L)
            when {
                ext in tempExt -> temp += f
                ext == "apk" -> zips += f
                size == 0L && !f.name.startsWith(".") -> zero += f
            }
        }
        val emptyTrees = dirs.filterTo(HashSet()) { it !in holdsFiles }
        val empty = emptyTrees.filter { it.parentFile !in emptyTrees && it.walkTopDown().none { x -> x.isFile } }

        fun List<File>.groups(type: JunkType) = JunkGroup(type, map { it.scanned() })

        listOf(
            temp.groups(JunkType.TEMP_FILES),
            zips.groups(JunkType.APK_FILES),
            zero.groups(JunkType.ZERO_BYTE_FILES),
            empty.groups(JunkType.EMPTY_FOLDERS),
            thumbs.groups(JunkType.THUMBNAILS),
        ).filter { it.files.isNotEmpty() }
    }

    private suspend fun digest(file: File, limit: Long): String {
        val md = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(64 * 1024)
        return try {
            file.inputStream().use { input ->
                var remaining = limit
                while (remaining > 0) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buf, 0, minOf(buf.size.toLong(), remaining).toInt())
                    if (read < 0) break
                    md.update(buf, 0, read)
                    remaining -= read
                }
            }
            md.digest().joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            ""
        }
    }

    private fun RawFile.scanned() = ScannedFile(file.absolutePath, file.name, size, kind)
    private fun File.scanned() = ScannedFile(
        absolutePath, name,
        if (isDirectory) 0L else runCatching { length() }.getOrDefault(0L),
        kindOf(this),
    )

    companion object {
        const val MIN_DUPLICATE_SIZE = 1024L
    }
}
