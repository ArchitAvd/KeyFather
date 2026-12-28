package com.keyfather.app.backup

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.storage.BackupException
import com.keyfather.app.vault.storage.BackupProblem
import com.keyfather.app.vault.storage.checkBackup
import com.keyfather.app.vault.storage.openBackup
import com.keyfather.app.vault.storage.sealBackup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.coroutines.CoroutineContext

const val MIN_PASSPHRASE_LENGTH = 12

data class BackupMessage(
    val text: String,
    val isError: Boolean = false,
)

/**
 * Exporting and importing. Android's file picker takes the app off the screen, which locks the vault, so
 * only encrypted bytes are kept while it is open. The passphrases are forgotten on locking and never stored.
 */
class BackupViewModel(
    private val background: CoroutineContext = Dispatchers.IO,
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) : ViewModel(scope) {
    var passphrase by mutableStateOf("")
        private set

    /** The passphrase a second time, when exporting. */
    var repeated by mutableStateOf("")
        private set

    var isBusy by mutableStateOf(false)
        private set

    var message by mutableStateOf<BackupMessage?>(null)
        private set

    /** True once the encrypted file is ready and the user has to choose where to save it. */
    var needsPlace by mutableStateOf(false)
        private set

    /** The encrypted file to import, once one has been chosen. */
    private var chosen by mutableStateOf<ByteArray?>(null)
    val hasFile: Boolean get() = chosen != null

    private var sealed: ByteArray? = null

    /** Work that needs the vault to stay open. Reading and writing files does not. */
    private var vaultJob: Job? = null

    val canExport: Boolean
        get() = !isBusy && passphrase.length >= MIN_PASSPHRASE_LENGTH && passphrase == repeated

    val canImport: Boolean get() = !isBusy && hasFile && passphrase.isNotEmpty()

    fun updatePassphrase(value: String) {
        passphrase = value
        message = null
    }

    fun updateRepeated(value: String) {
        repeated = value
        message = null
    }

    /** Encrypts [logins]. Then [needsPlace] turns true. */
    fun startExport(logins: List<Credential>) {
        if (!canExport) return
        val secret = passphrase
        isBusy = true
        message = null
        vaultJob =
            viewModelScope.launch {
                sealed = withContext(background) { sealBackup(logins, secret) }
                needsPlace = true
            }
    }

    /** The file picker is on its way, so the vault may lock without stopping the export. */
    fun placeRequested() {
        needsPlace = false
        clearPassphrases()
    }

    /** Saves the export to [document], or drops it if none was chosen. */
    fun finishExport(document: BackupDocument?) {
        val bytes = sealed
        sealed = null
        isBusy = false
        if (document == null) return
        if (bytes == null) {
            // Android closed the app while the picker was open, and the encrypted bytes went with it.
            message = SAVE_FAILED
            viewModelScope.launch(background) { document.deleteIfEmpty() }
            return
        }
        isBusy = true
        viewModelScope.launch {
            val saved = withContext(background) { attempt { document.write(bytes) } } != null
            isBusy = false
            message = if (saved) BackupMessage("Exported. Keep the file and its passphrase safe.") else SAVE_FAILED
        }
    }

    fun pickerMissing() {
        sealed = null
        needsPlace = false
        isBusy = false
        message = BackupMessage("This phone has no app for choosing files.", isError = true)
    }

    /** Reads [document], or keeps things as they are if none was chosen. */
    fun choose(document: BackupDocument?) {
        if (document == null || isBusy) return
        chosen = null
        message = null
        isBusy = true
        viewModelScope.launch {
            val bytes = withContext(background) { attempt { document.read() } }
            isBusy = false
            if (bytes == null) {
                message = BackupMessage("The file could not be read.", isError = true)
                return@launch
            }
            try {
                checkBackup(bytes)
                chosen = bytes
            } catch (e: BackupException) {
                message = BackupMessage(e.problem.text, isError = true)
            }
        }
    }

    /** Decrypts the chosen file and passes its logins to [add], which returns how many were new, or null if it failed. */
    fun startImport(add: (List<Credential>) -> Int?) {
        val file = chosen
        if (!canImport || file == null) return
        val secret = passphrase
        isBusy = true
        message = null
        vaultJob =
            viewModelScope.launch {
                message =
                    try {
                        val logins = withContext(background) { openBackup(file, secret) }
                        val added = add(logins)
                        if (added != null) {
                            chosen = null
                            clearPassphrases()
                        }
                        importResult(total = logins.size, added = added)
                    } catch (e: BackupException) {
                        BackupMessage(e.problem.text, isError = true)
                    }
                isBusy = false
            }
    }

    /** The vault was locked. A file that is being chosen or saved is encrypted, so it is left alone. */
    fun lock() {
        clearPassphrases()
        if (vaultJob?.isActive == true || needsPlace) {
            vaultJob?.cancel()
            sealed = null
            needsPlace = false
            isBusy = false
        }
        vaultJob = null
    }

    /** The user left the page. */
    fun reset() {
        lock()
        chosen = null
        message = null
    }

    private fun clearPassphrases() {
        passphrase = ""
        repeated = ""
    }

    private fun <T> attempt(action: () -> T): T? =
        try {
            action()
        } catch (_: IOException) {
            null
        }

    private companion object {
        val SAVE_FAILED = BackupMessage("The file could not be saved. Nothing was exported.", isError = true)
    }
}

private fun importResult(
    total: Int,
    added: Int?,
): BackupMessage {
    if (added == null) return BackupMessage("The logins could not be saved. Nothing was imported.", isError = true)
    val known = total - added
    val skipped = if (known > 0) " ${logins(known)} already in your vault." else ""
    return BackupMessage("Added ${logins(added)}.$skipped")
}

private fun logins(count: Int) = if (count == 1) "1 login" else "$count logins"

private val BackupProblem.text: String
    get() =
        when (this) {
            BackupProblem.NOT_A_BACKUP -> "This is not a file exported from Keyfather."
            BackupProblem.NEWER_VERSION -> "This file was made by a newer version of Keyfather."
            BackupProblem.WRONG_PASSPHRASE_OR_DAMAGED -> "Wrong passphrase, or the file is damaged."
        }
