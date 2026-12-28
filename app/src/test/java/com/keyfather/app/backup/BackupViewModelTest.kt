package com.keyfather.app.backup

import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.EntryTarget
import com.keyfather.app.vault.storage.openBackup
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import kotlin.coroutines.CoroutineContext

private const val PASSPHRASE = "correct horse battery"

private class FakeDocument(
    var bytes: ByteArray? = null,
    private val fails: Boolean = false,
) : BackupDocument {
    var cleanedUp = false

    override fun read() = bytes?.takeUnless { fails } ?: throw IOException("Unreadable")

    override fun write(bytes: ByteArray) {
        if (fails) throw IOException("Disk full")
        this.bytes = bytes
    }

    override fun deleteIfEmpty() {
        cleanedUp = true
    }
}

/** Holds background work back until [run] is called. */
private class WaitingDispatcher : CoroutineDispatcher() {
    private val waiting = mutableListOf<Runnable>()

    override fun dispatch(
        context: CoroutineContext,
        block: Runnable,
    ) {
        waiting += block
    }

    fun run() {
        while (waiting.isNotEmpty()) waiting.removeAt(0).run()
    }
}

class BackupViewModelTest {
    private val logins = listOf(Credential(3, EntryTarget.App("GitHub", "github"), "alex", "secret"))

    private fun newViewModel(background: CoroutineContext = Dispatchers.Unconfined) =
        BackupViewModel(background, CoroutineScope(Dispatchers.Unconfined))

    private fun BackupViewModel.export(document: BackupDocument?) {
        updatePassphrase(PASSPHRASE)
        updateRepeated(PASSPHRASE)
        startExport(logins)
        assertTrue(needsPlace)
        placeRequested()
        // Opening the file picker takes the app off the screen, which locks it.
        lock()
        finishExport(document)
    }

    private fun exported() = FakeDocument().also { newViewModel().export(it) }

    @Test
    fun exportingNeedsALongPassphraseTwice() {
        val viewModel = newViewModel()
        viewModel.updatePassphrase("too short")
        viewModel.updateRepeated("too short")
        assertFalse(viewModel.canExport)
        viewModel.updatePassphrase(PASSPHRASE)
        assertFalse(viewModel.canExport)
        viewModel.updateRepeated(PASSPHRASE)
        assertTrue(viewModel.canExport)
    }

    @Test
    fun anExportSurvivesTheLockWhileThePickerIsOpen() {
        val document = FakeDocument()
        val viewModel = newViewModel()
        viewModel.export(document)
        assertEquals(logins, openBackup(document.bytes!!, PASSPHRASE))
        assertFalse(viewModel.message!!.isError)
        assertFalse(viewModel.isBusy)
        assertEquals("", viewModel.passphrase)
        assertEquals("", viewModel.repeated)
    }

    @Test
    fun cancellingThePickerExportsNothing() {
        val viewModel = newViewModel()
        viewModel.export(null)
        assertNull(viewModel.message)
        assertFalse(viewModel.isBusy)
    }

    @Test
    fun aFailedExportSaysSo() {
        val viewModel = newViewModel()
        viewModel.export(FakeDocument(fails = true))
        assertTrue(viewModel.message!!.isError)
        assertFalse(viewModel.isBusy)
    }

    @Test
    fun aPlaceChosenAfterARestartIsCleanedUp() {
        val document = FakeDocument()
        val viewModel = newViewModel()
        viewModel.finishExport(document)
        assertTrue(document.cleanedUp)
        assertNull(document.bytes)
        assertTrue(viewModel.message!!.isError)
    }

    @Test
    fun lockingStopsAnExportThatIsStillEncrypting() {
        val background = WaitingDispatcher()
        val viewModel = newViewModel(background)
        viewModel.updatePassphrase(PASSPHRASE)
        viewModel.updateRepeated(PASSPHRASE)
        viewModel.startExport(logins)
        assertTrue(viewModel.isBusy)
        viewModel.lock()
        background.run()
        assertFalse(viewModel.needsPlace)
        assertFalse(viewModel.isBusy)
    }

    @Test
    fun importingAddsTheLogins() {
        val viewModel = newViewModel()
        viewModel.choose(exported())
        // Choosing the file locked the app as well.
        viewModel.lock()
        assertTrue(viewModel.hasFile)
        viewModel.updatePassphrase(PASSPHRASE)
        var received = emptyList<Credential>()
        viewModel.startImport {
            received = it
            it.size
        }
        assertEquals(logins, received)
        assertEquals("Added 1 login.", viewModel.message!!.text)
        assertFalse(viewModel.hasFile)
        assertEquals("", viewModel.passphrase)
    }

    @Test
    fun aWrongPassphraseAddsNothingAndCanBeCorrected() {
        val viewModel = newViewModel()
        viewModel.choose(exported())
        viewModel.updatePassphrase("something else")
        viewModel.startImport { throw AssertionError("Nothing should be added") }
        assertTrue(viewModel.message!!.isError)
        assertTrue(viewModel.hasFile)
        assertFalse(viewModel.isBusy)
    }

    @Test
    fun lockingStopsAnImport() {
        val background = WaitingDispatcher()
        val viewModel = newViewModel(background)
        viewModel.choose(exported())
        background.run()
        viewModel.updatePassphrase(PASSPHRASE)
        viewModel.startImport { throw AssertionError("The vault is locked") }
        viewModel.lock()
        background.run()
        assertFalse(viewModel.isBusy)
        assertTrue(viewModel.hasFile)
    }

    @Test
    fun otherFilesAreRefusedWhenChosen() {
        val viewModel = newViewModel()
        viewModel.choose(FakeDocument("just some text".encodeToByteArray()))
        assertFalse(viewModel.hasFile)
        assertTrue(viewModel.message!!.isError)
        viewModel.choose(FakeDocument(fails = true))
        assertFalse(viewModel.hasFile)
        assertTrue(viewModel.message!!.isError)
    }

    @Test
    fun theFileIsNeverPlainText() {
        val bytes = exported().bytes!!
        assertArrayEquals("KEYFATHER".encodeToByteArray(), bytes.copyOf(9))
        assertFalse("secret" in bytes.toString(Charsets.ISO_8859_1))
    }
}
