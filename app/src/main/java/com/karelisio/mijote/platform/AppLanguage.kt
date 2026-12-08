package com.karelisio.mijote.platform

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.karelisio.mijote.data.settings.LanguagePref

/**
 * Per-app language (AppCompat: the system's per-app setting on Android 13+, AppCompat's own store
 * and activity recreation before). Must be called on the main thread.
 */
object AppLanguage {
    /** The language in use: "system" when none was chosen, or one the app does not offer. */
    fun current(): LanguagePref {
        val tag = AppCompatDelegate.getApplicationLocales()[0]?.language
        return LanguagePref.entries.firstOrNull { it != LanguagePref.System && it.key == tag } ?: LanguagePref.System
    }

    /** Applies [pref] (activities are recreated); nothing when it is already the one in use. */
    fun apply(pref: LanguagePref) {
        if (pref == current()) return
        AppCompatDelegate.setApplicationLocales(
            if (pref == LanguagePref.System) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(pref.key),
        )
    }
}
