package com.keyfather.app.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/** The chosen theme. Each change is saved at once. */
class ThemeViewModel(
    private val store: ThemeStore,
) : ViewModel() {
    var settings by mutableStateOf(store.load())
        private set

    fun update(newSettings: ThemeSettings) {
        settings = newSettings
        store.save(newSettings)
    }
}
