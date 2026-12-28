package com.keyfather.app.vault

import org.junit.Assert.assertEquals
import org.junit.Test

class VaultOwnerTest {
    @Test
    fun onlyAnotherOwnerClosesTheVault() {
        val closed = mutableListOf<String>()
        val app = Any()
        val autofill = Any()
        VaultOwner.take(app) { closed += "app" }
        // Unlocking the same screen again must not close what it is about to open.
        VaultOwner.take(app) { closed += "app" }
        assertEquals(emptyList<String>(), closed)
        VaultOwner.take(autofill) { closed += "autofill" }
        assertEquals(listOf("app"), closed)
        VaultOwner.take(app) { closed += "app" }
        assertEquals(listOf("app", "autofill"), closed)
    }
}
