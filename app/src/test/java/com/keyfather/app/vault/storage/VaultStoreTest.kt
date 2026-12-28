package com.keyfather.app.vault.storage

import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.EntryTarget
import com.keyfather.app.vault.LoginLink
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

    @Test
    fun linksSurviveARestart() {
        val linked =
            logins[0].copy(
                links =
                    listOf(
                        LoginLink.App("com.app", "aa"),
                        LoginLink.App("com.app", "aa", "example.com"),
                        LoginLink.Website("example.com"),
                    ),
            )
        val store = newStore()
        store.unlock()
        store.save(listOf(linked))
        assertEquals(listOf(linked), newStore().unlock())
    }

    @Test
    fun vaultsFromBeforeLinksStillOpen() {
        val old = """{"logins":[{"id":0,"kind":"website","target":"a.com","username":"u","password":"p"}]}"""
        val login = Credential(0, EntryTarget.Website("a.com"), "u", "p")
        assertEquals(listOf(login), decodeLogins(old.encodeToByteArray()))
        // Without links, an earlier version can still read the file too.
        assertEquals(old, encodeLogins(listOf(login)).decodeToString())
    }

    @Test
    fun outdatedLoginsDoNotReplaceNewerOnes() {
        val first = newStore()
        first.unlock()
        saveLogins()
        assertThrows(IOException::class.java) { first.save(emptyList()) }
        assertEquals(logins, newStore().unlock())
    }

    @Test
    fun savingWorksAgainAfterAFailure() {
        val store = newStore()
        store.unlock()
        file.failWrites = true
        assertThrows(IOException::class.java) { store.save(logins) }
        file.failWrites = false
        store.save(logins)
        store.save(logins)
        assertEquals(logins, newStore().unlock())
    }

    @Test
    fun notesSurviveARestart() {
        val noted = logins.map { it.copy(note = "two\nlines") }
        val store = newStore()
        store.unlock()
        store.save(noted)
        assertEquals(noted, newStore().unlock())
    }

    @Test
    fun wifiNetworksFromATestVersionAreSkipped() {
        val login = """{"id":0,"kind":"website","target":"a.com","username":"u","password":"p"}"""
        val wifi =
            """{"id":1,"kind":"wifi","target":"Home","username":"","password":"x","wifi":{"security":"wpa","hidden":true}}"""
        val logins = decodeLogins("""{"logins":[$login,$wifi]}""".encodeToByteArray())
        assertEquals(listOf(Credential(0, EntryTarget.Website("a.com"), "u", "p")), logins)
    }
}
