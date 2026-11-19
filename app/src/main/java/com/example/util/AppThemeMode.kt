package com.example.util

import android.content.Context
import androidx.compose.runtime.compositionLocalOf

enum class AppThemeMode {
    LIGHT,
    BLACK,
    MONOCHROME
}

val LocalAppThemeMode = compositionLocalOf { AppThemeMode.LIGHT }

object AppThemeManager {
    private const val PREFS_NAME = "timecraft_ui_prefs"
    private const val KEY_APP_THEME_MODE = "selected_app_theme_mode_v1"

    fun readThemeMode(context: Context): AppThemeMode {
        return try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val saved = prefs.getString(KEY_APP_THEME_MODE, AppThemeMode.LIGHT.name)
            when (saved) {
                AppThemeMode.BLACK.name -> AppThemeMode.BLACK
                AppThemeMode.MONOCHROME.name -> AppThemeMode.MONOCHROME
                else -> AppThemeMode.LIGHT
            }
        } catch (_: Throwable) {
            AppThemeMode.LIGHT
        }
    }

    fun saveThemeMode(context: Context, mode: AppThemeMode) {
        try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_APP_THEME_MODE, mode.name).apply()
        } catch (_: Throwable) {
        }
    }
}
