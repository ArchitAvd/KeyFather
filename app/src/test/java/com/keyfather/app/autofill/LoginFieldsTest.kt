package com.keyfather.app.autofill

import android.text.InputType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val TEXT = InputType.TYPE_CLASS_TEXT
private const val PASSWORD = TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

class LoginFieldsTest {
    private val site = WebSite("https", "example.com")

    private fun find(vararg fields: ScreenField<String>) = findLoginFields(fields.toList())

    private fun assertFound(
        username: String?,
        password: String?,
        vararg fields: ScreenField<String>,
    ) {
        val found = find(*fields)
        assertEquals(username to password, found?.username to found?.password)
    }

    @Test
    fun hintsAreUsedHoweverTheyAreWritten() {
        assertFound("u", "p", ScreenField("u", hints = listOf("emailAddress")), ScreenField("p", hints = listOf("password")))
        assertFound(
            "u",
            "p",
            ScreenField("u", hints = listOf("username webauthn"), htmlType = "text"),
            ScreenField("p", hints = listOf("current-password"), htmlType = "password"),
        )
    }

    @Test
    fun appsWithoutHintsAreRecognisedByInputType() {
        assertFound("u", "p", ScreenField("u", inputType = TEXT), ScreenField("p", inputType = PASSWORD, isFocused = true))
    }

    @Test
    fun theNearestLikelyUsernameWins() {
        assertFound(
            "u",
            "p",
            ScreenField("city", inputType = TEXT),
            ScreenField("u", inputType = TEXT, names = listOf("user_name")),
            ScreenField("note", inputType = TEXT),
            ScreenField("p", inputType = PASSWORD),
        )
    }

    @Test
    fun aLoginInTwoStepsWorks() {
        assertFound("u", null, ScreenField("u", hints = listOf("username"), isFocused = true))
        assertFound(null, "p", ScreenField("p", hints = listOf("password"), isFocused = true))
    }

    @Test
    fun otherFormsAreLeftAlone() {
        assertNull(find())
        assertNull(find(ScreenField("a", inputType = TEXT, isFocused = true)))
        assertNull(find(ScreenField("a", htmlType = "search", names = listOf("user search"), isFocused = true)))
        assertNull(find(ScreenField("a", hints = listOf("one-time-code"), htmlType = "password", isFocused = true)))
        assertNull(find(ScreenField("a", hints = listOf("new-password"), htmlType = "password", isFocused = true)))
        assertNull(find(ScreenField("a", hints = listOf("cc-csc"), htmlType = "password", isFocused = true)))
    }

    @Test
    fun aSearchFieldWithAnEmailFieldElsewhereIsNotALogin() {
        assertNull(
            find(ScreenField("s", inputType = TEXT, isFocused = true), ScreenField("e", hints = listOf("email"))),
        )
    }

    @Test
    fun fieldsOfAnotherSiteInThePageAreNotFilled() {
        val other = WebSite("https", "ads.example.net")
        assertFound(
            "u",
            "p",
            ScreenField("evilUser", hints = listOf("username"), site = other),
            ScreenField("evilPassword", hints = listOf("password"), site = other),
            ScreenField("u", hints = listOf("username"), site = site),
            ScreenField("p", hints = listOf("password"), site = site, isFocused = true),
        )
        assertNull(
            find(
                ScreenField("text", inputType = TEXT, site = site, isFocused = true),
                ScreenField("evilPassword", hints = listOf("password"), site = other),
            ),
        )
    }
}
