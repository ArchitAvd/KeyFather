package com.keyfather.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AutofillTest {
    // Unit tests run from the app module's folder.
    private val source = File("src/main/java/com/keyfather/app")

    /**
     * Needs a phone to run for real, so this checks that the source still has both halves. The design system's AppTextField opts out
     * by default, which has a test there, so no other field may be used and none may ask for autofill.
     */
    @Test
    fun theWindowAndEveryTextFieldOptOut() {
        val window = "window.decorView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS"
        assertTrue(window in File(source, "MainActivity.kt").readText())

        val otherFields =
            source
                .walk()
                .filter { it.extension == "kt" }
                .filter { Regex("""\b(Basic|Outlined|Secure|OutlinedSecure)?TextField\(|\ballowAutofill\b""") in it.readText() }
                .map { it.name }
                .toList()
        assertEquals(emptyList<String>(), otherFields)
    }
}
