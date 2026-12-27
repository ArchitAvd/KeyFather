package com.keyfather.app.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/** The chosen settings. Each change is saved at once. */
class SettingsViewModel(
    private val store: SettingsStore,
) : ViewModel() {
    var settings by mutableStateOf(store.load())
        private set

    fun update(newSettings: AppSettings) {
        settings = newSettings
        store.save(newSettings)
    }
}
