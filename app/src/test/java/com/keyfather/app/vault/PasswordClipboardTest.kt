package com.keyfather.app.vault

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordClipboardTest {
    private val events = mutableListOf<String>()
    private var jobAccepted = true

    private val clipboard =
        PasswordClipboard(
            scheduleJob = {
                events += "job $it"
                jobAccepted
            },
            startTimer = { events += "timer $it" },
            put = { events += "put $it" },
        )

    @Test
    fun clearingIsArrangedBothWaysBeforeCopying() {
        assertTrue(clipboard.copy("secret", clearAfterMillis = 30_000))
        assertEquals(listOf("job 30000", "timer 30000", "put secret"), events)
    }

    @Test
    fun nothingIsCopiedIfTheJobIsRefused() {
        jobAccepted = false
        assertFalse(clipboard.copy("secret", clearAfterMillis = 30_000))
        assertEquals(listOf("job 30000"), events)
    }
}
