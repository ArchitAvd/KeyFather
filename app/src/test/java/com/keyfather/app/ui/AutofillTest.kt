package com.keyfather.app.ui

import androidx.compose.ui.autofill.ContentDataType
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AutofillTest {
    // Unit tests run from the app module's folder.
    private val source = File("src/main/java/com/keyfather/app")

    @Test
    fun optingOutReplacesTheFieldsOwnType() {
        val field = SemanticsConfiguration()
        field[SemanticsProperties.ContentDataType] = ContentDataType.Text
        field.notForAutofill()
        assertEquals(ContentDataType.None, field[SemanticsProperties.ContentDataType])
    }

    /** Needs a phone to run for real, so this checks that the source still has both halves. */
    @Test
    fun theWindowAndEveryTextFieldOptOut() {
        val window = "window.decorView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS"
        assertTrue(window in File(source, "MainActivity.kt").readText())
        assertTrue("semantics { notForAutofill() }" in File(source, "ui/AppTextField.kt").readText())

        val otherFields =
            source
                .walk()
                .filter { it.extension == "kt" && it.name != "AppTextField.kt" }
                .filter { Regex("""\b(Basic|Outlined|Secure|OutlinedSecure)?TextField\(""") in it.readText() }
                .map { it.name }
                .toList()
        assertEquals(emptyList<String>(), otherFields)
    }
}
