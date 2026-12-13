package dev.cluvex.strata.core.data

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import dev.cluvex.strata.R
import dev.cluvex.strata.core.i18n.tr
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull

object SettingsBackup {

    const val FORMAT = "nova-settings"
    const val VERSION = 1

    /** 老版本的 settings 文件 format 字段，读的时候一并认，别让用户旧备份失效。 */
    private const val FORMAT_LEGACY = "strata-settings"

    private val pretty = Json { prettyPrint = true }

    fun encode(values: Map<String, Any>): String {
        val settings = values.toSortedMap().mapNotNull { (name, value) ->
            when (value) {
                is Boolean -> name to JsonPrimitive(value)
                is Int -> name to JsonPrimitive(value)
                is Long -> name to JsonPrimitive(value)
                is Float -> name to JsonPrimitive(value)
                is Double -> name to JsonPrimitive(value)
                is String -> name to JsonPrimitive(value)
                else -> null
            }
        }.toMap()
        val root = JsonObject(
            mapOf(
                "format" to JsonPrimitive(FORMAT),
                "version" to JsonPrimitive(VERSION),
                "settings" to JsonObject(settings),
            ),
        )
        return pretty.encodeToString(JsonObject.serializer(), root)
    }

    fun decode(text: String): Map<String, JsonElement> {
        val root = runCatching { Json.parseToJsonElement(text).jsonObject }.getOrNull()
            ?: throw IllegalArgumentException(tr(R.string.settings_backup_not_strata))
        val format = (root["format"] as? JsonPrimitive)?.takeIf { it.isString }?.content
        require(format == FORMAT || format == FORMAT_LEGACY) { tr(R.string.settings_backup_not_strata) }
        val version = (root["version"] as? JsonPrimitive)?.intOrNull ?: 0
        require(version in 1..VERSION) { tr(R.string.settings_backup_newer, version) }
        val settings = root["settings"] as? JsonObject ?: throw IllegalArgumentException(tr(R.string.settings_backup_empty))
        return settings
    }

    fun put(p: MutablePreferences, name: String, value: JsonElement): Boolean {
        val primitive = value as? JsonPrimitive ?: return false
        val keys = SettingsRepository.Keys
        keys.BOOLEANS.firstOrNull { it.name == name }?.let { key ->
            val v = primitive.takeUnless { it.isString }?.booleanOrNull ?: return false
            p[key] = v
            return true
        }
        keys.INTS.firstOrNull { it.name == name }?.let { key ->
            val v = primitive.takeUnless { it.isString }?.longOrNull?.takeIf { it in Int.MIN_VALUE..Int.MAX_VALUE } ?: return false
            p[key] = v.toInt()
            return true
        }
        keys.FLOATS.firstOrNull { it.name == name }?.let { key ->
            val v = primitive.takeUnless { it.isString }?.doubleOrNull?.takeIf { it.isFinite() } ?: return false
            p[key] = v.toFloat()
            return true
        }
        keys.STRINGS.firstOrNull { it.name == name }?.let { key ->
            if (!primitive.isString) return false
            p[key] = primitive.content
            return true
        }
        return false
    }

    fun known(name: String): Preferences.Key<*>? = SettingsRepository.Keys.let { k ->
        (k.BOOLEANS + k.INTS + k.FLOATS + k.STRINGS).firstOrNull { it.name == name }
    }

    fun fileName(epochMillis: Long): String =
        "nova-settings-" + java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.ROOT).format(java.util.Date(epochMillis)) + ".json"
}
