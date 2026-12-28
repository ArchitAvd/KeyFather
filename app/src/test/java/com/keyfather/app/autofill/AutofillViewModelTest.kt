package com.keyfather.app.autofill

import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.EntryTarget
import com.keyfather.app.vault.VaultProblem
import com.keyfather.app.vault.storage.FakePhoneKey
import com.keyfather.app.vault.storage.FakeVaultFile
import com.keyfather.app.vault.storage.VaultStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutofillViewModelTest {
    private val file = FakeVaultFile()
    private val phoneKey = FakePhoneKey()
    private val target = FillTarget.App("com.app", AppSignature("aa"), null)
    private val logins =
        listOf(
            Credential(0, EntryTarget.App("GitHub", "github"), "alex", "secret"),
            Credential(1, EntryTarget.Website("example.com"), "sam", "other"),
        )

    private fun store() = VaultStore(file, phoneKey)

    private fun saveLogins() =
        store().run {
            open(prepareUnlock())
            save(logins)
            close()
        }

    @Test
    fun remembersWhereALoginWasUsed() {
        saveLogins()
        val viewModel = AutofillViewModel(store())
        viewModel.open(viewModel.prepareUnlock()!!)
        assertEquals(logins, viewModel.logins)
        viewModel.remember(logins[0], target)
        viewModel.close()
        assertNull(viewModel.logins)

        val again = AutofillViewModel(store())
        again.open(again.prepareUnlock()!!)
        assertEquals(listOf("alex"), again.logins!!.filter { it.matches(target) }.map { it.username })
        assertEquals(logins, again.logins!!.map { it.copy(links = emptyList()) })
    }

    @Test
    fun asksOnlyOnce() {
        saveLogins()
        val viewModel = AutofillViewModel(store())
        viewModel.prepareUnlock()!!
        assertNull(viewModel.prepareUnlock())
    }

    @Test
    fun neverMakesAVault() {
        val viewModel = AutofillViewModel(store())
        assertNull(viewModel.prepareUnlock())
        assertEquals(emptyList<Credential>(), viewModel.logins)
        assertNull(file.bytes)
    }

    @Test
    fun aDamagedVaultIsReported() {
        file.bytes = byteArrayOf(9)
        val viewModel = AutofillViewModel(store())
        assertNull(viewModel.prepareUnlock())
        assertEquals(VaultProblem.DAMAGED, viewModel.problem)
    }

    @Test
    fun anAnswerAfterLeavingOpensNothing() {
        saveLogins()
        val viewModel = AutofillViewModel(store())
        val request = viewModel.prepareUnlock()!!
        viewModel.close()
        viewModel.open(request)
        assertNull(viewModel.logins)
        assertTrue(viewModel.isDone)
    }

    @Test
    fun searchLooksAtNamesAndAccounts() {
        assertEquals(logins, searchLogins(logins, " "))
        assertEquals(listOf(logins[0]), searchLogins(logins, "git"))
        assertEquals(listOf(logins[1]), searchLogins(logins, "SAM"))
    }
}
