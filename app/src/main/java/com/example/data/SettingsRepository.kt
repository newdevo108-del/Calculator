package com.example.data

import android.content.Context
import com.example.calculator.AngleMode

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hapticEnabled: Boolean = true,
    val angleMode: AngleMode = AngleMode.DEG,
    val scientificExpanded: Boolean = false,
)

class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): UserSettings {
        val themeStr = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)
        val themeMode = runCatching { ThemeMode.valueOf(themeStr ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
        val angleStr = prefs.getString(KEY_ANGLE, AngleMode.DEG.name)
        val angleMode = runCatching { AngleMode.valueOf(angleStr ?: AngleMode.DEG.name) }
            .getOrDefault(AngleMode.DEG)
        return UserSettings(
            themeMode = themeMode,
            hapticEnabled = prefs.getBoolean(KEY_HAPTIC, true),
            angleMode = angleMode,
            scientificExpanded = prefs.getBoolean(KEY_SCIENTIFIC, false),
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
    }

    fun setHapticEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTIC, enabled).apply()
    }

    fun setAngleMode(mode: AngleMode) {
        prefs.edit().putString(KEY_ANGLE, mode.name).apply()
    }

    fun setScientificExpanded(expanded: Boolean) {
        prefs.edit().putBoolean(KEY_SCIENTIFIC, expanded).apply()
    }

    companion object {
        private const val PREFS_NAME = "calcflow_settings"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_HAPTIC = "haptic_enabled"
        private const val KEY_ANGLE = "angle_mode"
        private const val KEY_SCIENTIFIC = "scientific_expanded"
    }
}
