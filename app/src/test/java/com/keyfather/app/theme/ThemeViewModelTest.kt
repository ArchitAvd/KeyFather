package com.keyfather.app.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeViewModelTest {
    private class FakeStore(
        var saved: ThemeSettings = ThemeSettings(),
    ) : ThemeStore {
        override fun load() = saved

        override fun save(settings: ThemeSettings) {
            saved = settings
        }
    }

    @Test
    fun startsOnSystemDefaultAndBlue() {
        assertEquals(ThemeSettings(ThemeMode.SYSTEM, ThemeColor.BLUE), ThemeSettings.fromNames(null, null))
    }

    @Test
    fun changesAreSavedAndLoadedAgain() {
        val store = FakeStore()
        val chosen = ThemeSettings(ThemeMode.DARK, ThemeColor.ROSE)
        val viewModel = ThemeViewModel(store)
        viewModel.update(chosen)

        assertEquals(chosen, viewModel.settings)
        assertEquals(chosen, store.saved)
        assertEquals(chosen, ThemeViewModel(store).settings)
    }

    @Test
    fun everyChoiceCanBeReadBackFromItsName() {
        for (mode in ThemeMode.entries) {
            for (color in ThemeColor.entries) {
                assertEquals(ThemeSettings(mode, color), ThemeSettings.fromNames(mode.name, color.name))
            }
        }
    }

    @Test
    fun anUnknownNameFallsBackWithoutLosingTheOther() {
        assertEquals(ThemeSettings(ThemeMode.DARK, ThemeColor.BLUE), ThemeSettings.fromNames("DARK", "PLAID"))
        assertEquals(ThemeSettings(ThemeMode.SYSTEM, ThemeColor.ROSE), ThemeSettings.fromNames("DIM", "ROSE"))
    }
}
