package com.keyfather.app.vault.storage

import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.EntryTarget
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class VaultStoreTest {
    private val file = FakeVaultFile()
    private val phoneKey = FakePhoneKey()
    private val logins =
        listOf(
            Credential(0, EntryTarget.App("GitHub", "github"), "alex", " secret "),
            Credential(1, EntryTarget.App("My own app"), "", "\"quoted\"\n"),
            Credential(5, EntryTarget.Website("https://example.com"), "zoë", "pässwörd🔑"),
        )

    private fun newStore() = VaultStore(file, phoneKey)

    private fun VaultStore.unlock() = open(prepareUnlock())

    private fun saveLogins() {
        val store = newStore()
        store.unlock()
        store.save(logins)
        store.close()
    }

    @Test
    fun aNewVaultIsEmptyAndWrittenAtOnce() {
        assertTrue(newStore().unlock().isEmpty())
        assertTrue(newStore().unlock().isEmpty())
    }

    @Test
    fun loginsSurviveARestart() {
        saveLogins()
        assertEquals(logins, newStore().unlock())
    }

    @Test
    fun theFileShowsNothingReadable() {
        saveLogins()
        val text = file.bytes!!.toString(Charsets.ISO_8859_1)
        listOf("GitHub", "alex", "secret", "example.com", "logins").forEach {
            assertFalse(it, text.contains(it))
        }
    }

    @Test
    fun everySaveIsEncryptedDifferently() {
        val store = newStore()
        store.unlock()
        store.save(logins)
        val first = file.bytes!!
        store.save(logins)
        assertFalse(first.contentEquals(file.bytes))
    }

    @Test
    fun anyChangedByteIsRejected() {
        saveLogins()
        val good = file.bytes!!
        good.indices.forEach { index ->
            file.bytes = good.copyOf().also { it[index] = (it[index].toInt() xor 1).toByte() }
            assertThrows("byte $index", VaultDamagedException::class.java) { newStore().unlock() }
        }
    }

    @Test
    fun aFileCutShortIsRejected() {
        saveLogins()
        val good = file.bytes!!
        good.indices.forEach { size ->
            file.bytes = good.copyOf(size)
            assertThrows("size $size", VaultDamagedException::class.java) { newStore().unlock() }
        }
    }

    @Test
    fun anotherPhoneKeyCannotOpenIt() {
        saveLogins()
        phoneKey.key = FakePhoneKey.newKey()
        assertThrows(VaultDamagedException::class.java) { newStore().unlock() }
    }

    @Test
    fun aLostKeyIsReportedAndTheFileIsKept() {
        saveLogins()
        val before = file.bytes!!
        phoneKey.key = null
        assertThrows(PhoneKeyLostException::class.java) { newStore().prepareUnlock() }
        assertArrayEquals(before, file.bytes)
    }

    @Test
    fun creatingNeverReplacesAVault() {
        val store = newStore()
        val request = store.prepareUnlock()
        saveLogins()
        assertThrows(IOException::class.java) { store.open(request) }
        assertEquals(logins, newStore().unlock())
    }

    @Test
    fun cannotSaveOnceClosed() {
        val store = newStore()
        store.unlock()
        store.close()
        assertThrows(IllegalStateException::class.java) { store.save(logins) }
    }
}
