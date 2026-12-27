package com.keyfather.app.vault

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

enum class VaultPage { LIST, ADD, PICK_APP, SETTINGS, THEME }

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

/**
 * The saved logins and the add form. They survive rotation and locking, but are not written
 * to disk or to saved instance state, so they are lost when the app's process ends.
 */
class VaultViewModel : ViewModel() {
    private val saved = mutableStateListOf<Credential>()
    private var nextId = 0L

    val entries: List<Credential> get() = saved

    var page by mutableStateOf(VaultPage.LIST)
        private set

    var draft by mutableStateOf(Draft())
        private set

    fun startAdd() {
        draft = Draft()
        page = VaultPage.ADD
    }

    fun updateDraft(newDraft: Draft) {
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

    fun openTheme() {
        page = VaultPage.THEME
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

            VaultPage.THEME -> {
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
        saved.add(Credential(nextId++, target, draft.username.trim(), draft.password))
        draft = Draft()
        page = VaultPage.LIST
    }
}
