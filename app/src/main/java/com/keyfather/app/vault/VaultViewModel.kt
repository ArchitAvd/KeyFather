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
    DETAILS,

    /** The form, for a new login or for changing one. */
    ADD,
    PICK_APP,
    SETTINGS,
    CLIPBOARD,
    GENERATOR,
    AUTOFILL,
    EXPORT,
    IMPORT,
    THEME,
    ABOUT,
}

enum class EntryKind { APP, WEBSITE }

/** What has been filled in on the form so far. */
data class Draft(
    val kind: EntryKind = EntryKind.APP,
    val app: EntryTarget.App? = null,
    val address: String = "",
    val username: String = "",
    val password: String = "",
    val note: String = "",
) {
    /** The chosen app or typed address, or null if there is none yet. */
    val target: EntryTarget?
        get() =
            when (kind) {
                EntryKind.APP -> app
                EntryKind.WEBSITE -> address.trim().takeIf { it.isNotEmpty() }?.let(EntryTarget::Website)
            }

    val canSave: Boolean get() = target != null && password.isNotEmpty()

    companion object {
        fun of(login: Credential): Draft {
            val draft = Draft(username = login.username, password = login.password, note = login.note)
            return when (val target = login.target) {
                is EntryTarget.App -> draft.copy(kind = EntryKind.APP, app = target)
                is EntryTarget.Website -> draft.copy(kind = EntryKind.WEBSITE, address = target.address)
            }
        }
    }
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
 * The saved logins and the form. The logins are here only while the vault is open.
 * An unfinished new login survives rotation, but loses its password and note on locking. Unfinished changes to
 * a saved login are dropped then. Neither is ever written to disk.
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

    /** The saved login being changed on the form, or null for a new one. */
    var editingId by mutableStateOf<Long?>(null)
        private set

    /** One of the logins on the details page. An id, because a changed name would move it to another group. */
    private var openId by mutableStateOf<Long?>(null)

    /** What the details page shows. */
    val openGroup: EntryGroup?
        get() = groupByTarget(saved).find { group -> group.accounts.any { it.id == openId } }

    /** True after deleting failed, until something else is done. */
    var deleteFailed by mutableStateOf(false)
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
        if (page == VaultPage.DETAILS && openGroup == null) page = VaultPage.LIST
        return true
    }

    /** Forgets the logins and the key, and a password that was not saved yet. */
    fun close() {
        saved.clear()
        if (editingId != null) {
            // Without its password the form could not be finished, so the saved login is shown again instead.
            leaveForm(VaultPage.DETAILS)
        } else {
            draft = draft.copy(password = "", note = "")
        }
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
        editingId = null
        draft = Draft()
        page = VaultPage.ADD
    }

    fun openDetails(login: Credential) {
        deleteFailed = false
        openId = login.id
        page = VaultPage.DETAILS
    }

    fun startEdit(login: Credential) {
        saveFailed = false
        deleteFailed = false
        editingId = login.id
        openId = login.id
        draft = Draft.of(login)
        page = VaultPage.ADD
    }

    /** Deletes one login for good. The details page stays open while the app or website has other accounts. */
    fun delete(login: Credential) {
        deleteFailed = false
        val remaining = saved.filter { it.id != login.id }
        val other = openGroup?.accounts?.find { it.id != login.id }
        if (!replaceSaved(remaining)) {
            deleteFailed = true
            return
        }
        openId = other?.id
        if (other == null) page = VaultPage.LIST
    }

    private fun leaveForm(next: VaultPage) {
        draft = Draft()
        editingId = null
        page = next
    }

    /** Writes [logins] in place of the saved ones. False, with nothing changed, if that failed. */
    private fun replaceSaved(logins: List<Credential>): Boolean {
        try {
            store.save(logins)
        } catch (e: Exception) {
            if (!e.isStorageFailure()) throw e
            return false
        }
        saved.clear()
        saved.addAll(logins)
        return true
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

    /** Goes back one page. Leaving the form discards what was typed. */
    fun back() {
        when (page) {
            VaultPage.PICK_APP -> {
                page = VaultPage.ADD
            }

            VaultPage.ADD -> {
                leaveForm(if (editingId != null) VaultPage.DETAILS else VaultPage.LIST)
            }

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

            VaultPage.DETAILS, VaultPage.SETTINGS -> {
                page = VaultPage.LIST
            }

            VaultPage.LIST -> {}
        }
    }

    fun save() {
        val target = draft.target ?: return
        if (!draft.canSave) return
        val old = saved.find { it.id == editingId }
        val login =
            Credential(
                id = old?.id ?: nextId,
                target = target,
                username = draft.username.trim(),
                password = draft.password,
                // Where it was used before says nothing about another app or website.
                links = old?.links?.takeIf { old.target == target }.orEmpty(),
                note = draft.note.trim(),
            )
        saveFailed = !replaceSaved(if (old != null) saved.map { if (it.id == old.id) login else it } else saved + login)
        if (saveFailed) return
        if (old == null) nextId++
        leaveForm(if (old != null) VaultPage.DETAILS else VaultPage.LIST)
    }

    /** Adds the logins that are not here yet. Returns how many that were, or null if they could not be saved. */
    fun addImported(logins: List<Credential>): Int? {
        val added = newLogins(saved, logins, firstId = nextId)
        if (added.isEmpty()) return 0
        if (!replaceSaved(saved + added)) return null
        nextId += added.size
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
