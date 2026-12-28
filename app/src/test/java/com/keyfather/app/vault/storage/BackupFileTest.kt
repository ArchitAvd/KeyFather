package com.keyfather.app.vault.storage

import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.EntryTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

// Far below what real files use, so that hundreds of them can be tried.
private const val FEW = 10
private const val PASSPHRASE = "correct horse battery"

class BackupFileTest {
    private val logins =
        listOf(
            Credential(0, EntryTarget.App("GitHub", "github"), "alex", " secret "),
            Credential(5, EntryTarget.Website("https://example.com"), "zoë", "pässwörd🔑"),
        )

    private fun seal(passphrase: String = PASSPHRASE) = sealBackup(logins, passphrase, FEW)

    private fun problemOf(
        file: ByteArray,
        passphrase: String = PASSPHRASE,
    ) = assertThrows(BackupException::class.java) { openBackup(file, passphrase, FEW) }.problem

    @Test
    fun opensAgainAtFullStrength() {
        val file = sealBackup(logins, PASSPHRASE)
        assertEquals(logins, openBackup(file, PASSPHRASE))
    }

    @Test
    fun aWeakenedFileIsRefused() {
        val file = seal()
        assertThrows(BackupException::class.java) { openBackup(file, PASSPHRASE) }
    }

    @Test
    fun anotherPassphraseDoesNotOpenIt() {
        assertEquals(BackupProblem.WRONG_PASSPHRASE_OR_DAMAGED, problemOf(seal(), "correct horse batterY"))
        assertEquals(BackupProblem.WRONG_PASSPHRASE_OR_DAMAGED, problemOf(seal(), "$PASSPHRASE "))
    }

    @Test
    fun accentsWrittenInTwoWaysAreTheSame() {
        assertEquals(logins, openBackup(seal("caf\u00e9"), "cafe\u0301", FEW))
    }

    @Test
    fun theFileShowsNothingReadable() {
        val text = seal().toString(Charsets.ISO_8859_1)
        listOf("GitHub", "alex", "secret", "example.com", "logins", PASSPHRASE).forEach { assertFalse(it, it in text) }
    }

    @Test
    fun everyExportIsEncryptedDifferently() {
        assertFalse(seal().contentEquals(seal()))
    }

    @Test
    fun anyChangedByteIsRejected() {
        val good = seal()
        good.indices.forEach { index ->
            problemOf(good.copyOf().also { it[index] = (it[index].toInt() xor 1).toByte() })
        }
    }

    @Test
    fun aFileCutShortIsRejected() {
        val good = seal()
        good.indices.forEach { size -> problemOf(good.copyOf(size)) }
    }

    @Test
    fun otherFilesAreRecognised() {
        assertEquals(BackupProblem.NOT_A_BACKUP, problemOf(ByteArray(0)))
        assertEquals(BackupProblem.NOT_A_BACKUP, problemOf(ByteArray(500)))
        val newer = seal().also { it["KEYFATHER".length] = 2 }
        assertEquals(BackupProblem.NEWER_VERSION, problemOf(newer))
    }

    @Test
    fun aHugeRoundCountIsRefusedAtOnce() {
        val file = seal()
        repeat(4) { file["KEYFATHER".length + 1 + it] = 0x7f }
        val start = System.nanoTime()
        problemOf(file)
        assertTrue(System.nanoTime() - start < 1_000_000_000)
    }
}
