package com.videomerger.tablet

import android.app.Activity
import android.app.Application
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.annotation.StringRes

class VideoMergerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Keep an Android 12 selection when upgrading to Android 13.
        val preferences = getSharedPreferences(LANGUAGE_PREFS, MODE_PRIVATE)
        if (Build.VERSION.SDK_INT >= 33 && preferences.contains(LANGUAGE_KEY)) {
            val manager = requireNotNull(getSystemService(LocaleManager::class.java))
            val saved = preferences.getString(LANGUAGE_KEY, "").orEmpty()
            if (manager.applicationLocales.isEmpty && saved.isNotEmpty()) {
                manager.applicationLocales = LocaleList.forLanguageTags(saved)
            }
            preferences.edit().remove(LANGUAGE_KEY).apply()
        }
        appText = withAppLanguage().resources
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        appText = withAppLanguage().resources
    }
}

private const val LANGUAGE_PREFS = "language"
private const val LANGUAGE_KEY = "tag"

// Services, scanners and the merge engine also need the selected language.
@Volatile private lateinit var appText: Resources

internal fun localized(@StringRes id: Int, vararg args: Any?): String =
    if (args.isEmpty()) appText.getString(id) else appText.getString(id, *args)

internal fun Context.languageTag(): String = if (Build.VERSION.SDK_INT >= 33) {
    requireNotNull(getSystemService(LocaleManager::class.java)).applicationLocales.toLanguageTags()
        .substringBefore(',')
} else {
    getSharedPreferences(LANGUAGE_PREFS, Context.MODE_PRIVATE).getString(LANGUAGE_KEY, "").orEmpty()
}

internal fun Context.withAppLanguage(): Context {
    if (Build.VERSION.SDK_INT >= 33) return this
    val tag = languageTag()
    if (tag.isEmpty()) return this
    return createConfigurationContext(Configuration().apply { setLocales(LocaleList.forLanguageTags(tag)) })
}

internal fun Activity.chooseLanguage(tag: String) {
    if (tag == languageTag()) return
    if (Build.VERSION.SDK_INT >= 33) {
        requireNotNull(getSystemService(LocaleManager::class.java)).applicationLocales =
            LocaleList.forLanguageTags(tag)
    } else {
        getSharedPreferences(LANGUAGE_PREFS, Context.MODE_PRIVATE).edit().putString(LANGUAGE_KEY, tag).apply()
        appText = application.withAppLanguage().resources
        recreate()
    }
}
