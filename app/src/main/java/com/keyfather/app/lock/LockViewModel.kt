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

    private var unlockPromptPending = true

    /**
     * Call only after the phone has confirmed who the user is.
     * PLACEHOLDER: this only opens the screen. There is no key to release yet.
     */
    fun unlock() {
        isLocked = false
    }

    fun lock() {
        isLocked = true
    }

    /** Locks because the app left the screen, so the next return asks to unlock again. */
    fun lockOnLeave() {
        lock()
        unlockPromptPending = true
    }

    /**
     * True once per app launch or return, while locked. It stays false after the user
     * dismisses the prompt or taps Lock, so the prompt does not reopen by itself.
     */
    fun consumeUnlockPrompt(): Boolean {
        val shouldPrompt = isLocked && unlockPromptPending
        unlockPromptPending = false
        return shouldPrompt
    }
}
