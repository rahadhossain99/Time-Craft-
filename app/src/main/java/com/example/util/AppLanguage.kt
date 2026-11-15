package com.example.util

import android.content.Context
import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage {
    ENGLISH,
    BENGALI
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

object AppLanguageManager {
    private const val PREFS_NAME = "timecraft_ui_prefs"
    private const val KEY_APP_LANGUAGE = "selected_app_language_v2"

    fun readLanguage(context: Context): AppLanguage {
        return try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val saved = prefs.getString(KEY_APP_LANGUAGE, AppLanguage.ENGLISH.name)
            if (saved == AppLanguage.BENGALI.name) AppLanguage.BENGALI else AppLanguage.ENGLISH
        } catch (_: Throwable) {
            AppLanguage.ENGLISH
        }
    }

    fun saveLanguage(context: Context, language: AppLanguage) {
        try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_APP_LANGUAGE, language.name).apply()
        } catch (_: Throwable) {
        }
    }
}
