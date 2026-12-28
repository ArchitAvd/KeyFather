package com.keyfather.app.vault

/**
 * Lets only one screen at a time have the vault open: the app itself or the autofill screen. Otherwise one
 * could overwrite what the other just saved. Use it from the main thread only.
 */
object VaultOwner {
    private var owner: Any? = null
    private var closeCurrent: (() -> Unit)? = null

    /** Call before opening the vault. Closes it if another owner has it. [close] is called when it is taken away. */
    fun take(
        newOwner: Any,
        close: () -> Unit,
    ) {
        if (owner !== newOwner) closeCurrent?.invoke()
        owner = newOwner
        closeCurrent = close
    }
}
