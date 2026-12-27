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

    /** When the app left the screen while unlocked, or null if it is on screen or locked. */
    private var leftAt: Long? = null

    /** Call only after the vault has been decrypted. This just switches the screen. */
    fun unlock() {
        leftAt = null
        isLocked = false
    }

    fun lock() {
        leftAt = null
        isLocked = true
    }

    /** Locks because the app left the screen, so the next return asks to unlock again. */
    fun lockOnLeave() {
        lock()
        unlockPromptPending = true
    }

    /** The phone's screen went off, which locks the app even within the delay. */
    fun screenWentOff() {
        if (!isLocked) lockOnLeave()
    }

    /** The app left the screen at [now]. Locks at once, or if there is a delay, notes the time for [comeBack]. */
    fun leave(
        now: Long,
        delayMillis: Long,
    ) {
        if (isLocked || delayMillis <= 0) lockOnLeave() else leftAt = now
    }

    /** The app is on screen again at [now]. Locks if it was away for the whole delay. */
    fun comeBack(
        now: Long,
        delayMillis: Long,
    ) {
        val left = leftAt ?: return
        leftAt = null
        if (now - left >= delayMillis) lockOnLeave()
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
