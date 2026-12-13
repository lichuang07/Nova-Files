package dev.cluvex.strata.feature.home

import android.content.Context
import dev.cluvex.strata.core.analysis.CategorySlice
import dev.cluvex.strata.core.model.FileItem
import dev.cluvex.strata.core.util.FileKind
import org.json.JSONArray
import org.json.JSONObject

/**
 * 首页扫描结果的轻量磁盘快照（SharedPreferences + JSON）。
 *
 * 目的：进入首页时先瞬间显示上次结果，避免每次都等全盘遍历（大存储可达数秒）。
 * 只缓存很小的摘要——各类别计数/字节 + 最多 8 条最近文件，不缓存整棵文件树。
 */
internal object HomeCache {

    private const val PREFS = "nova_home_cache"
    private const val KEY = "snapshot_v1"
    private const val MAX_RECENT = 8

    class Snapshot(
        val slices: List<CategorySlice>,
        val scanned: Long,
        val recent: List<FileItem>,
        val savedAt: Long,
    )

    fun load(context: Context): Snapshot? {
        val raw = runCatching {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        }.getOrNull() ?: return null
        return runCatching { parse(raw) }.getOrNull()
    }

    fun save(context: Context, slices: List<CategorySlice>, scanned: Long, recent: List<FileItem>) {
        runCatching {
            val root = JSONObject()
            root.put("scanned", scanned)
            root.put("at", System.currentTimeMillis())

            val sliceArr = JSONArray()
            slices.forEach {
                sliceArr.put(
                    JSONObject()
                        .put("k", it.kind.name)
                        .put("b", it.bytes)
                        .put("c", it.count),
                )
            }
            root.put("slices", sliceArr)

            val recentArr = JSONArray()
            recent.take(MAX_RECENT).forEach {
                recentArr.put(
                    JSONObject()
                        .put("n", it.name)
                        .put("p", it.path)
                        .put("s", it.size)
                        .put("m", it.lastModified),
                )
            }
            root.put("recent", recentArr)

            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, root.toString())
                .apply()
        }
    }

    private fun parse(raw: String): Snapshot? {
        val root = JSONObject(raw)

        val sliceArr = root.optJSONArray("slices") ?: JSONArray()
        val slices = ArrayList<CategorySlice>(sliceArr.length())
        for (i in 0 until sliceArr.length()) {
            val o = sliceArr.optJSONObject(i) ?: continue
            val kind = runCatching { FileKind.valueOf(o.optString("k")) }.getOrNull() ?: continue
            slices.add(CategorySlice(kind, o.optLong("b"), o.optLong("c")))
        }

        val recentArr = root.optJSONArray("recent") ?: JSONArray()
        val recent = ArrayList<FileItem>(recentArr.length())
        for (i in 0 until recentArr.length()) {
            val o = recentArr.optJSONObject(i) ?: continue
            val path = o.optString("p")
            if (path.isEmpty()) continue
            recent.add(
                FileItem(
                    name = o.optString("n"),
                    path = path,
                    isDirectory = false,
                    size = o.optLong("s"),
                    lastModified = o.optLong("m"),
                    isHidden = false,
                    canRead = true,
                    canWrite = false,
                ),
            )
        }

        if (slices.isEmpty()) return null
        return Snapshot(slices, root.optLong("scanned"), recent, root.optLong("at"))
    }
}
