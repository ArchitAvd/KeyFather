package com.keyfather.app.vault

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VaultViewModelTest {
    private val app = EntryTarget.App("GitHub", "github")

    @Test
    fun startsEmpty() {
        assertTrue(VaultViewModel().entries.isEmpty())
    }

    @Test
    fun savingAnAppEntryAddsItAndClearsTheForm() {
        val viewModel = VaultViewModel()
        viewModel.startAdd()
        viewModel.pickApp()
        viewModel.chooseApp(app)
        viewModel.updateDraft(viewModel.draft.copy(username = " alex ", password = " secret "))
        viewModel.save()

        val entry = viewModel.entries.single()
        assertEquals(app, entry.target)
        assertEquals("alex", entry.username)
        // Spaces can be part of a password, so it is kept as typed.
        assertEquals(" secret ", entry.password)
        assertEquals(VaultPage.LIST, viewModel.page)
        assertEquals(Draft(), viewModel.draft)
    }

    @Test
    fun websiteAddressIsTrimmed() {
        val viewModel = VaultViewModel()
        viewModel.startAdd()
        viewModel.updateDraft(Draft(kind = EntryKind.WEBSITE, address = " example.com ", password = "x"))
        viewModel.save()

        assertEquals(EntryTarget.Website("example.com"), viewModel.entries.single().target)
    }

    @Test
    fun cannotSaveWithoutATargetAndAPassword() {
        assertFalse(Draft(password = "x").canSave)
        assertFalse(Draft(app = app).canSave)
        assertFalse(Draft(kind = EntryKind.WEBSITE, address = "  ", password = "x").canSave)
        // An app chosen earlier does not count once the form is switched to Website.
        assertFalse(Draft(kind = EntryKind.WEBSITE, app = app, password = "x").canSave)

        val viewModel = VaultViewModel()
        viewModel.startAdd()
        viewModel.save()
        assertTrue(viewModel.entries.isEmpty())
        assertEquals(VaultPage.ADD, viewModel.page)
    }

    @Test
    fun backFromThePickerKeepsTheForm() {
        val viewModel = VaultViewModel()
        viewModel.startAdd()
        viewModel.updateDraft(Draft(password = "x"))
        viewModel.pickApp()
        viewModel.back()

        assertEquals(VaultPage.ADD, viewModel.page)
        assertEquals("x", viewModel.draft.password)
    }

    @Test
    fun cancelDiscardsTheForm() {
        val viewModel = VaultViewModel()
        viewModel.startAdd()
        viewModel.updateDraft(Draft(app = app, password = "x"))
        viewModel.back()

        assertEquals(VaultPage.LIST, viewModel.page)
        assertEquals(Draft(), viewModel.draft)
        assertTrue(viewModel.entries.isEmpty())
    }

    @Test
    fun backFromTheThemePageGoesThroughSettings() {
        val viewModel = VaultViewModel()
        viewModel.openSettings()
        assertEquals(VaultPage.SETTINGS, viewModel.page)
        viewModel.openTheme()
        assertEquals(VaultPage.THEME, viewModel.page)

        viewModel.back()
        assertEquals(VaultPage.SETTINGS, viewModel.page)
        viewModel.back()
        assertEquals(VaultPage.LIST, viewModel.page)
    }

    @Test
    fun websiteNameDropsTheSchemeAndWww() {
        assertEquals("example.com", EntryTarget.Website("https://www.example.com/").name)
        assertEquals("example.com/login", EntryTarget.Website("example.com/login").name)
    }
}
