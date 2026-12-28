package com.keyfather.app.settings

import com.keyfather.app.vault.CharacterType
import com.keyfather.app.vault.PasswordRules
import com.keyfather.app.vault.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsViewModelTest {
    private class FakeStore(
        var saved: AppSettings = AppSettings(),
    ) : SettingsStore {
        override fun load() = saved

        override fun save(settings: AppSettings) {
            saved = settings
        }
    }

    @Test
    fun missingOrUnknownValuesGetTheDefault() {
        val defaults =
            AppSettings(ClipboardDelay.THIRTY_SECONDS, PasswordRules(), SortOrder.DATE_ADDED)
        assertEquals(defaults, AppSettings.fromStored())
        assertEquals(defaults, AppSettings.fromStored("NEVER", 0, setOf("EMOJI"), "COLOUR"))
    }

    @Test
    fun changesAreSavedAndLoadedAgain() {
        val store = FakeStore()
        val chosen =
            AppSettings(
                clipboardDelay = ClipboardDelay.ONE_MINUTE,
                passwordRules = PasswordRules(24, setOf(CharacterType.NUMBERS)),
                sortOrder = SortOrder.NAME,
            )
        SettingsViewModel(store).update(chosen)

        assertEquals(chosen, store.saved)
        assertEquals(chosen, SettingsViewModel(store).settings)
    }

    @Test
    fun everyChoiceCanBeReadBackFromItsName() {
        for (delay in ClipboardDelay.entries) {
            assertEquals(delay, AppSettings.fromStored(clipboardDelay = delay.name).clipboardDelay)
        }
        for (order in SortOrder.entries) {
            assertEquals(order, AppSettings.fromStored(sortOrder = order.name).sortOrder)
        }
    }
}
