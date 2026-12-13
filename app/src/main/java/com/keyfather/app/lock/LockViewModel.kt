package com.keyfather.app.lock

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * Remembers whether the app is locked. It survives screen rotation, but not the app
 * process being killed, so a fresh start is always locked.
 */
class LockViewModel : ViewModel() {
    var isLocked by mutableStateOf(true)
        private set

    /**
     * PLACEHOLDER: any non-blank password unlocks. Nothing is checked or saved yet.
     * Real verification arrives with the crypto step.
     */
    fun unlock(password: String) {
        if (password.isNotBlank()) {
            isLocked = false
        }
    }

    fun lock() {
        isLocked = true
    }
}
