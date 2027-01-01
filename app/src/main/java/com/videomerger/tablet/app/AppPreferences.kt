package com.videomerger.tablet.app

import android.content.Context
import android.net.Uri
import com.videomerger.tablet.media.NameRule
import com.videomerger.tablet.media.NamingOptions
import org.json.JSONArray
import org.json.JSONObject

class AppPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)

    var naming: NamingOptions
        get() = runCatching {
            val json = JSONObject(preferences.getString("naming", null) ?: return NamingOptions())
            val rules = json.getJSONArray("rules")
            NamingOptions(json.getBoolean("custom"), json.getBoolean("embedded"), json.getBoolean("modified"),
                json.getBoolean("customEmbedded"), json.getBoolean("customModified"),
                List(rules.length()) { i ->
                    val rule = rules.getJSONObject(i)
                    NameRule(rule.getString("title"), rule.getString("pattern"), rule.getBoolean("enabled"))
                })
        }.getOrDefault(NamingOptions())
        set(value) {
            val json = JSONObject().put("custom", value.custom).put("embedded", value.embedded)
                .put("modified", value.modified).put("customEmbedded", value.customEmbedded)
                .put("customModified", value.customModified).put("rules", JSONArray().apply {
                    value.rules.forEach { put(JSONObject().put("title", it.title)
                        .put("pattern", it.pattern).put("enabled", it.enabled)) }
                })
            preferences.edit().putString("naming", json.toString()).apply()
        }

    var sourceTreeUri: Uri?
        get() = preferences.getString(KEY_SOURCE_URI, null)?.let(Uri::parse)
        set(value) = preferences.edit().putString(KEY_SOURCE_URI, value?.toString()).apply()

    var darkTheme: Boolean
        get() = preferences.getBoolean(KEY_DARK_THEME, false)
        set(value) = preferences.edit().putBoolean(KEY_DARK_THEME, value).apply()

    var soundEnabled: Boolean
        get() = preferences.getBoolean(KEY_SOUND, false)
        set(value) = preferences.edit().putBoolean(KEY_SOUND, value).apply()

    var soundCount: Int
        get() = preferences.getInt("sound_count", 2).coerceIn(feedbackCounts)
        set(value) = preferences.edit().putInt("sound_count", value.coerceIn(feedbackCounts)).apply()

    var vibrationCount: Int
        get() = preferences.getInt("vibration_count", 3).coerceIn(feedbackCounts)
        set(value) = preferences.edit().putInt("vibration_count", value.coerceIn(feedbackCounts)).apply()

    var vibrationEnabled: Boolean
        get() = preferences.getBoolean(KEY_VIBRATION, false)
        set(value) = preferences.edit().putBoolean(KEY_VIBRATION, value).apply()

    companion object {
        private const val KEY_SOURCE_URI = "source_tree_uri"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_VIBRATION = "vibration_enabled"
    }
}
