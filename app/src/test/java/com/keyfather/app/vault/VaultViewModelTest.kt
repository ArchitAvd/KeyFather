package com.keyfather.app.vault

import com.keyfather.app.vault.storage.FakePhoneKey
import com.keyfather.app.vault.storage.FakeVaultFile
import com.keyfather.app.vault.storage.VaultStore
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VaultViewModelTest {
    private val app = EntryTarget.App("GitHub", "github")
    private val file = FakeVaultFile()
    private val phoneKey = FakePhoneKey()

    private fun newViewModel() = VaultViewModel(VaultStore(file, phoneKey))

    private fun VaultViewModel.unlock() = open(prepareUnlock()!!)

    private fun openViewModel() = newViewModel().also { assertTrue(it.unlock()) }

    private fun VaultViewModel.add(password: String) {
        startAdd()
        updateDraft(Draft(app = app, password = password))
        save()
    }

    @Test
    fun startsEmpty() {
        assertTrue(openViewModel().entries.isEmpty())
    }

    @Test
    fun savingAnAppEntryAddsItAndClearsTheForm() {
        val viewModel = openViewModel()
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
        val viewModel = openViewModel()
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

        val viewModel = openViewModel()
        viewModel.startAdd()
        viewModel.save()
        assertTrue(viewModel.entries.isEmpty())
        assertEquals(VaultPage.ADD, viewModel.page)
    }

    @Test
    fun backFromThePickerKeepsTheForm() {
        val viewModel = openViewModel()
        viewModel.startAdd()
        viewModel.updateDraft(Draft(password = "x"))
        viewModel.pickApp()
        viewModel.back()

        assertEquals(VaultPage.ADD, viewModel.page)
        assertEquals("x", viewModel.draft.password)
    }

    @Test
    fun cancelDiscardsTheForm() {
        val viewModel = openViewModel()
        viewModel.startAdd()
        viewModel.updateDraft(Draft(app = app, password = "x"))
        viewModel.back()

        assertEquals(VaultPage.LIST, viewModel.page)
        assertEquals(Draft(), viewModel.draft)
        assertTrue(viewModel.entries.isEmpty())
    }

    @Test
    fun backFromTheThemePageGoesThroughSettings() {
        val viewModel = openViewModel()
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

    @Test
    fun closingForgetsTheLoginsAndOpeningBringsThemBack() {
        val viewModel = openViewModel()
        viewModel.add("one")
        viewModel.close()
        assertTrue(viewModel.entries.isEmpty())

        assertTrue(viewModel.unlock())
        assertEquals("one", viewModel.entries.single().password)
    }

    @Test
    fun lockingKeepsAnUnfinishedFormButNotItsPassword() {
        val viewModel = openViewModel()
        viewModel.startAdd()
        viewModel.updateDraft(Draft(app = app, username = "alex", password = "x"))
        viewModel.close()
        assertEquals("", viewModel.draft.password)
        viewModel.unlock()

        assertEquals(VaultPage.ADD, viewModel.page)
        assertEquals(Draft(app = app, username = "alex"), viewModel.draft)
    }

    @Test
    fun idsStayUniqueAfterARestart() {
        openViewModel().apply {
            add("one")
            add("two")
        }
        val viewModel = openViewModel()
        viewModel.add("three")

        assertEquals(listOf("one", "two", "three"), viewModel.entries.map { it.password })
        assertEquals(3, viewModel.entries.distinctBy { it.id }.size)
    }

    @Test
    fun aFailedSaveKeepsTheForm() {
        val viewModel = openViewModel()
        file.failWrites = true
        viewModel.add("one")

        assertTrue(viewModel.saveFailed)
        assertTrue(viewModel.entries.isEmpty())
        assertEquals(VaultPage.ADD, viewModel.page)
        assertEquals("one", viewModel.draft.password)

        file.failWrites = false
        viewModel.save()
        assertFalse(viewModel.saveFailed)
        assertEquals("one", viewModel.entries.single().password)
    }

    @Test
    fun aLostKeyIsExplainedUntilStartingOver() {
        openViewModel().add("one")
        phoneKey.key = null
        val viewModel = newViewModel()
        assertNull(viewModel.prepareUnlock())
        assertEquals(VaultProblem.KEY_LOST, viewModel.problem)

        viewModel.startOver()
        assertNull(viewModel.problem)
        assertTrue(viewModel.unlock())
        assertTrue(viewModel.entries.isEmpty())
    }

    @Test
    fun aDamagedFileIsReportedAndKept() {
        file.bytes = byteArrayOf(1, 2, 3)
        val viewModel = newViewModel()
        assertNull(viewModel.prepareUnlock())
        assertEquals(VaultProblem.DAMAGED, viewModel.problem)
        assertArrayEquals(byteArrayOf(1, 2, 3), file.bytes)
    }

    @Test
    fun backFromEachSettingGoesToSettings() {
        val viewModel = openViewModel()
        val pages =
            mapOf(
                VaultPage.CLIPBOARD to viewModel::openClipboard,
                VaultPage.GENERATOR to viewModel::openGenerator,
                VaultPage.THEME to viewModel::openTheme,
                VaultPage.ABOUT to viewModel::openAbout,
            )
        for ((page, open) in pages) {
            viewModel.openSettings()
            open()
            assertEquals(page, viewModel.page)
            viewModel.back()
            assertEquals(VaultPage.SETTINGS, viewModel.page)
        }
    }

    @Test
    fun importedLoginsAreAddedWithoutCopies() {
        val viewModel = openViewModel()
        viewModel.add("one")
        val known = viewModel.entries.single()
        val new = Credential(0, app, "sam", "two")
        // The same id as an existing login, and one login twice.
        assertEquals(1, viewModel.addImported(listOf(known.copy(id = 7), new, new.copy(id = 8))))
        assertEquals(listOf(known, new.copy(id = 1)), viewModel.entries)
        viewModel.add("three")
        assertEquals(listOf(0L, 1L, 2L), viewModel.entries.map { it.id })
        assertEquals(viewModel.entries.toList(), openViewModel().entries.toList())
    }

    @Test
    fun aFailedImportAddsNothing() {
        val viewModel = openViewModel()
        file.failWrites = true
        assertNull(viewModel.addImported(listOf(Credential(0, app, "sam", "two"))))
        assertTrue(viewModel.entries.isEmpty())
    }

    @Test
    fun backFromTheBackupAndAutofillPagesGoesToSettings() {
        val viewModel = openViewModel()
        listOf(viewModel::openExport, viewModel::openImport, viewModel::openAutofill).forEach { open ->
            open()
            viewModel.back()
            assertEquals(VaultPage.SETTINGS, viewModel.page)
        }
    }

    private fun VaultViewModel.edit(
        login: Credential,
        change: (Draft) -> Draft,
    ) {
        openDetails(login)
        startEdit(login)
        updateDraft(change(draft))
        save()
    }

    @Test
    fun editingChangesOnlyThatLogin() {
        val viewModel = openViewModel()
        viewModel.add("one")
        viewModel.add("two")
        val (first, second) = viewModel.entries.toList()
        viewModel.edit(first) { it.copy(username = " sam ", password = "new", note = " hello ") }

        val changed = first.copy(username = "sam", password = "new", note = "hello")
        assertEquals(listOf(changed, second), viewModel.entries.toList())
        assertEquals(VaultPage.DETAILS, viewModel.page)
        assertEquals(listOf(changed, second), viewModel.openGroup?.accounts)
        assertEquals(viewModel.entries.toList(), openViewModel().entries.toList())
    }

    @Test
    fun theFormStartsWithTheSavedLogin() {
        val website = Credential(0, EntryTarget.Website("https://example.com"), "alex", "x", note = "n")
        assertEquals(website.target, Draft.of(website).target)
        assertEquals("n", Draft.of(website).note)
        assertEquals(app, Draft.of(website.copy(target = app)).target)
    }

    @Test
    fun movingALoginToAnotherAppFollowsItAndForgetsWhereItWasUsed() {
        val viewModel = openViewModel()
        val linked = Credential(0, app, "alex", "x", links = listOf(LoginLink.Website("github.com")))
        viewModel.addImported(listOf(linked, linked.copy(username = "sam")))
        val (first, second) = viewModel.entries.toList()

        viewModel.edit(first) { it.copy(password = "y") }
        assertEquals(first.links, viewModel.entries.first().links)

        val other = EntryTarget.App("GitLab", "gitlab")
        viewModel.edit(second) { it.copy(app = other) }
        assertEquals(other, viewModel.openGroup?.target)
        assertTrue(
            viewModel.entries
                .last()
                .links
                .isEmpty(),
        )
    }

    @Test
    fun cancellingAnEditChangesNothing() {
        val viewModel = openViewModel()
        viewModel.add("one")
        val login = viewModel.entries.single()
        viewModel.openDetails(login)
        viewModel.startEdit(login)
        viewModel.updateDraft(viewModel.draft.copy(password = "two"))
        viewModel.back()

        assertEquals(VaultPage.DETAILS, viewModel.page)
        assertEquals(login, viewModel.entries.single())
        viewModel.startAdd()
        assertNull(viewModel.editingId)
        assertEquals(Draft(), viewModel.draft)
    }

    @Test
    fun aFailedEditKeepsTheFormAndTheOldLogin() {
        val viewModel = openViewModel()
        viewModel.add("one")
        val login = viewModel.entries.single()
        file.failWrites = true
        viewModel.edit(login) { it.copy(password = "two") }

        assertTrue(viewModel.saveFailed)
        assertEquals("two", viewModel.draft.password)
        assertEquals(login, viewModel.entries.single())
    }

    @Test
    fun lockingDropsAnUnfinishedEdit() {
        val viewModel = openViewModel()
        viewModel.add("one")
        val login = viewModel.entries.single()
        viewModel.openDetails(login)
        viewModel.startEdit(login)
        viewModel.pickApp()
        viewModel.close()
        assertEquals(Draft(), viewModel.draft)
        assertNull(viewModel.editingId)
        viewModel.unlock()

        assertEquals(VaultPage.DETAILS, viewModel.page)
        assertEquals(login, viewModel.openGroup?.accounts?.single())
    }

    @Test
    fun lockingForgetsTheNoteOfANewLogin() {
        val viewModel = openViewModel()
        viewModel.startAdd()
        viewModel.updateDraft(Draft(app = app, note = "secret"))
        viewModel.close()
        assertEquals("", viewModel.draft.note)
    }

    @Test
    fun deletingStaysOnTheDetailsUntilTheLastAccountIsGone() {
        val viewModel = openViewModel()
        viewModel.add("one")
        viewModel.add("two")
        val (first, second) = viewModel.entries.toList()
        viewModel.openDetails(first)

        viewModel.delete(first)
        assertEquals(VaultPage.DETAILS, viewModel.page)
        assertEquals(listOf(second), viewModel.openGroup?.accounts)
        viewModel.delete(second)
        assertEquals(VaultPage.LIST, viewModel.page)
        assertTrue(openViewModel().entries.isEmpty())
    }

    @Test
    fun aFailedDeleteKeepsTheLogin() {
        val viewModel = openViewModel()
        viewModel.add("one")
        val login = viewModel.entries.single()
        viewModel.openDetails(login)
        file.failWrites = true
        viewModel.delete(login)

        assertTrue(viewModel.deleteFailed)
        assertEquals(login, viewModel.entries.single())
        assertEquals(VaultPage.DETAILS, viewModel.page)
    }

    @Test
    fun startingOverLeavesTheDetailsPage() {
        val viewModel = openViewModel()
        viewModel.add("one")
        viewModel.openDetails(viewModel.entries.single())
        viewModel.close()
        viewModel.startOver()
        viewModel.unlock()
        assertEquals(VaultPage.LIST, viewModel.page)
    }
}
