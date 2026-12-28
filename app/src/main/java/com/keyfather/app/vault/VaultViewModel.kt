package com.keyfather.app.vault

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.keyfather.app.vault.storage.PhoneKeyLostException
import com.keyfather.app.vault.storage.UnlockRequest
import com.keyfather.app.vault.storage.VaultDamagedException
import com.keyfather.app.vault.storage.VaultStore
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.ProviderException

enum class VaultPage {
    LIST,
    ADD,
    PICK_APP,
    SETTINGS,
    LOCK_DELAY,
    CLIPBOARD,
    GENERATOR,
    AUTOFILL,
    EXPORT,
    IMPORT,
    THEME,
    ABOUT,
}

enum class EntryKind { APP, WEBSITE }

/** What has been filled in on the add form so far. */
data class Draft(
    val kind: EntryKind = EntryKind.APP,
    val app: EntryTarget.App? = null,
    val address: String = "",
    val username: String = "",
    val password: String = "",
) {
    /** The chosen app or typed address, or null if there is none yet. */
    val target: EntryTarget?
        get() =
            when (kind) {
                EntryKind.APP -> app
                EntryKind.WEBSITE -> address.trim().takeIf { it.isNotEmpty() }?.let(EntryTarget::Website)
            }

    val canSave: Boolean get() = target != null && password.isNotEmpty()
}

/** Why the vault could not be opened. */
enum class VaultProblem {
    /** The phone key is gone, so the logins can never be read again. */
    KEY_LOST,
    DAMAGED,

    /** Possibly temporary, so worth trying again. */
    FAILED,
}

/**
 * The saved logins and the add form. The logins are here only while the vault is open.
 * An unfinished form survives rotation, but loses its password on locking. It is never written to disk.
 */
class VaultViewModel(
    private val store: VaultStore,
) : ViewModel() {
    private val saved = mutableStateListOf<Credential>()
    private var nextId = 0L

    val entries: List<Credential> get() = saved

    var page by mutableStateOf(VaultPage.LIST)
        private set

    var draft by mutableStateOf(Draft())
        private set

    /** True after a save failed, until the form changes. */
    var saveFailed by mutableStateOf(false)
        private set

    var problem by mutableStateOf<VaultProblem?>(null)
        private set

    /** The first half of unlocking. Null if it failed, and then [problem] says why. */
    fun prepareUnlock(): UnlockRequest? = attempt { store.prepareUnlock() }

    /** Call once the user has authenticated for [request]. True if the logins were decrypted. */
    fun open(request: UnlockRequest): Boolean {
        val logins = attempt { store.open(request) } ?: return false
        saved.clear()
        saved.addAll(logins)
        nextId = (logins.maxOfOrNull { it.id } ?: -1) + 1
        return true
    }

    /** Forgets the logins and the key, and a password that was not saved yet. */
    fun close() {
        saved.clear()
        draft = draft.copy(password = "")
        store.close()
    }

    /** Deletes every saved login for good, so that a new vault can be made. */
    fun startOver() {
        saved.clear()
        attempt { store.deleteAll() }
    }

    override fun onCleared() = close()

    private fun <T> attempt(action: () -> T): T? {
        problem = null
        try {
            return action()
        } catch (e: Exception) {
            problem = e.toVaultProblem()
        }
        return null
    }

    fun startAdd() {
        saveFailed = false
        draft = Draft()
        page = VaultPage.ADD
    }

    fun updateDraft(newDraft: Draft) {
        saveFailed = false
        draft = newDraft
    }

    fun pickApp() {
        page = VaultPage.PICK_APP
    }

    fun chooseApp(app: EntryTarget.App) {
        draft = draft.copy(app = app)
        page = VaultPage.ADD
    }

    fun openSettings() {
        page = VaultPage.SETTINGS
    }

    fun openLockDelay() {
        page = VaultPage.LOCK_DELAY
    }

    fun openClipboard() {
        page = VaultPage.CLIPBOARD
    }

    fun openGenerator() {
        page = VaultPage.GENERATOR
    }

    fun openAutofill() {
        page = VaultPage.AUTOFILL
    }

    fun openExport() {
        page = VaultPage.EXPORT
    }

    fun openImport() {
        page = VaultPage.IMPORT
    }

    fun openTheme() {
        page = VaultPage.THEME
    }

    fun openAbout() {
        page = VaultPage.ABOUT
    }

    /** Goes back one page. Leaving the add form discards what was typed. */
    fun back() {
        when (page) {
            VaultPage.PICK_APP -> {
                page = VaultPage.ADD
            }

            VaultPage.ADD -> {
                draft = Draft()
                page = VaultPage.LIST
            }

            VaultPage.LOCK_DELAY,
            VaultPage.CLIPBOARD,
            VaultPage.GENERATOR,
            VaultPage.AUTOFILL,
            VaultPage.EXPORT,
            VaultPage.IMPORT,
            VaultPage.THEME,
            VaultPage.ABOUT,
            -> {
                page = VaultPage.SETTINGS
            }

            VaultPage.SETTINGS -> {
                page = VaultPage.LIST
            }

            VaultPage.LIST -> {}
        }
    }

    fun save() {
        val target = draft.target ?: return
        if (!draft.canSave) return
        val login = Credential(nextId, target, draft.username.trim(), draft.password)
        try {
            store.save(saved + login)
        } catch (e: Exception) {
            if (!e.isStorageFailure()) throw e
            saveFailed = true
            return
        }
        saveFailed = false
        nextId++
        saved.add(login)
        draft = Draft()
        page = VaultPage.LIST
    }

    /** Adds the logins that are not here yet. Returns how many that were, or null if they could not be saved. */
    fun addImported(logins: List<Credential>): Int? {
        val added = newLogins(saved, logins, firstId = nextId)
        if (added.isEmpty()) return 0
        try {
            store.save(saved + added)
        } catch (e: Exception) {
            if (!e.isStorageFailure()) throw e
            return null
        }
        nextId += added.size
        saved.addAll(added)
        return added.size
    }
}

/** What an error while opening the vault means for the user. */
internal fun Exception.toVaultProblem(): VaultProblem =
    when {
        this is PhoneKeyLostException -> VaultProblem.KEY_LOST
        this is VaultDamagedException -> VaultProblem.DAMAGED
        isStorageFailure() -> VaultProblem.FAILED
        else -> throw this
    }

/** Disk and Keystore errors. Anything else is a bug and should not be hidden. */
private fun Exception.isStorageFailure() = this is IOException || this is GeneralSecurityException || this is ProviderException
