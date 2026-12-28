package com.keyfather.app.autofill

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.VaultOwner
import com.keyfather.app.vault.VaultProblem
import com.keyfather.app.vault.storage.UnlockRequest
import com.keyfather.app.vault.storage.VaultStore
import com.keyfather.app.vault.toVaultProblem

/** The vault while a login is being chosen for another app. */
class AutofillViewModel(
    private val store: VaultStore,
) : ViewModel() {
    /** Null until the vault is open. */
    var logins by mutableStateOf<List<Credential>?>(null)
        private set

    var problem by mutableStateOf<VaultProblem?>(null)
        private set

    /** True once the user gave up, or the vault was closed. The screen then goes away. */
    var isDone by mutableStateOf(false)
        private set

    private var hasAsked = false

    /** The first half of unlocking, once. Null if it was done before, or failed with a [problem]. */
    fun prepareUnlock(): UnlockRequest? {
        if (hasAsked) return null
        hasAsked = true
        // Only the app itself makes new vaults.
        if (!attempt(false) { store.exists() }) {
            if (problem == null) logins = emptyList()
            return null
        }
        return attempt(null) { store.prepareUnlock() }
    }

    /** Call once the user has authenticated for [request]. */
    fun open(request: UnlockRequest) {
        if (isDone) return
        VaultOwner.take(this, ::close)
        logins = attempt(null) { store.open(request) }
    }

    /** Remembers that [login] belongs to [target]. If that fails, the user is just asked again next time. */
    fun remember(
        login: Credential,
        target: FillTarget,
    ) {
        val link = target.toLink() ?: return
        val all = logins ?: return
        attempt(Unit) { store.save(all.map { if (it.id == login.id) it.copy(links = it.links + link) else it }) }
    }

    fun close() {
        isDone = true
        logins = null
        store.close()
    }

    override fun onCleared() = close()

    private fun <T> attempt(
        otherwise: T,
        action: () -> T,
    ): T =
        try {
            action()
        } catch (e: Exception) {
            problem = e.toVaultProblem()
            otherwise
        }
}
