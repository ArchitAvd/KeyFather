package com.keyfather.app.settings

import android.content.Context
import androidx.core.content.edit
import com.keyfather.app.vault.PasswordRules
import com.keyfather.app.vault.SortOrder

/** How long a copied password stays on the clipboard. */
enum class ClipboardDelay(
    val label: String,
    val millis: Long,
) {
    THIRTY_SECONDS("After 30 seconds", 30_000),
    ONE_MINUTE("After 1 minute", 60_000),
}

/** Every setting except the theme, which has its own store. */
data class AppSettings(
    val clipboardDelay: ClipboardDelay = ClipboardDelay.THIRTY_SECONDS,
    val passwordRules: PasswordRules = PasswordRules(),
    val sortOrder: SortOrder = SortOrder.DATE_ADDED,
) {
    companion object {
        /** Reads stored values. Anything missing or unknown gets the default. */
        fun fromStored(
            clipboardDelay: String? = null,
            passwordLength: Int? = null,
            characterTypes: Set<String>? = null,
            sortOrder: String? = null,
        ): AppSettings {
            val defaults = AppSettings()
            return AppSettings(
                clipboardDelay = ClipboardDelay.entries.find { it.name == clipboardDelay } ?: defaults.clipboardDelay,
                passwordRules = PasswordRules.fromStored(passwordLength, characterTypes),
                sortOrder = SortOrder.entries.find { it.name == sortOrder } ?: defaults.sortOrder,
            )
        }
    }
}

interface SettingsStore {
    fun load(): AppSettings

    fun save(settings: AppSettings)
}

/** Keeps the settings on the phone. Nothing secret belongs in here: it is not encrypted. */
class PreferencesSettingsStore(
    context: Context,
) : SettingsStore {
    private val preferences = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    override fun load() =
        AppSettings.fromStored(
            clipboardDelay = preferences.getString(KEY_CLIPBOARD_DELAY, null),
            // 0 is not an allowed length, so it becomes the default.
            passwordLength = preferences.getInt(KEY_PASSWORD_LENGTH, 0),
            characterTypes = preferences.getStringSet(KEY_CHARACTER_TYPES, null),
            sortOrder = preferences.getString(KEY_SORT_ORDER, null),
        )

    override fun save(settings: AppSettings) =
        preferences.edit {
            putString(KEY_CLIPBOARD_DELAY, settings.clipboardDelay.name)
            putInt(KEY_PASSWORD_LENGTH, settings.passwordRules.length)
            putStringSet(
                KEY_CHARACTER_TYPES,
                settings.passwordRules.types
                    .map { it.name }
                    .toSet(),
            )
            putString(KEY_SORT_ORDER, settings.sortOrder.name)
        }

    private companion object {
        const val KEY_CLIPBOARD_DELAY = "clipboard_delay"
        const val KEY_PASSWORD_LENGTH = "password_length"
        const val KEY_CHARACTER_TYPES = "character_types"
        const val KEY_SORT_ORDER = "sort_order"
    }
}
