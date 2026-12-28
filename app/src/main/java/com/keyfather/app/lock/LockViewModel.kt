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

    /** True once the user cancelled unlocking. The app then closes. */
    var shouldClose by mutableStateOf(false)
        private set

    private var unlockPromptPending = true

    /** Call only after the vault has been decrypted. This just switches the screen. */
    fun unlock() {
        isLocked = false
    }

    /** Locks because the app left the screen, so the next return asks to unlock again. */
    fun lockOnLeave() {
        isLocked = true
        unlockPromptPending = true
    }

    /**
     * The prompt closed without unlocking. If [byUser], the app closes too. Otherwise the phone took the prompt
     * away, for example because its screen went off, and it opens again on the next return.
     */
    fun promptClosed(byUser: Boolean) {
        if (byUser) shouldClose = true else unlockPromptPending = true
    }

    /**
     * True once each time the prompt has to open: on launch, on return, and after the phone took it away.
     * It stays false while the prompt is open, so there is never a second one.
     */
    fun consumeUnlockPrompt(): Boolean {
        val shouldPrompt = isLocked && unlockPromptPending
        unlockPromptPending = false
        return shouldPrompt
    }
}
