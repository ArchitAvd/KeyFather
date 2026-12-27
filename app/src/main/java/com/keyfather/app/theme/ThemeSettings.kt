package com.keyfather.app.theme

import android.content.Context
import androidx.core.content.edit

enum class ThemeMode(
    val label: String,
) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System default"),
}

enum class ThemeColor(
    val label: String,
) {
    /** Taken from the phone's wallpaper. */
    DYNAMIC("Dynamic"),
    PURPLE("Purple"),
    BLUE("Blue"),
    GREEN("Green"),
    ORANGE("Orange"),
    ROSE("Rose"),
}

data class ThemeSettings(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val color: ThemeColor = ThemeColor.BLUE,
) {
    companion object {
        /** Reads stored names. Anything missing or unknown gets the default. */
        fun fromNames(
            mode: String?,
            color: String?,
        ): ThemeSettings {
            val defaults = ThemeSettings()
            return ThemeSettings(
                mode = ThemeMode.entries.find { it.name == mode } ?: defaults.mode,
                color = ThemeColor.entries.find { it.name == color } ?: defaults.color,
            )
        }
    }
}

interface ThemeStore {
    fun load(): ThemeSettings

    fun save(settings: ThemeSettings)
}

/** Keeps the theme choice on the phone. Nothing secret belongs in here: it is not encrypted. */
class PreferencesThemeStore(
    context: Context,
) : ThemeStore {
    private val preferences = context.applicationContext.getSharedPreferences("theme", Context.MODE_PRIVATE)

    override fun load() =
        ThemeSettings.fromNames(
            mode = preferences.getString(KEY_MODE, null),
            color = preferences.getString(KEY_COLOR, null),
        )

    override fun save(settings: ThemeSettings) =
        preferences.edit {
            putString(KEY_MODE, settings.mode.name)
            putString(KEY_COLOR, settings.color.name)
        }

    private companion object {
        const val KEY_MODE = "mode"
        const val KEY_COLOR = "color"
    }
}
