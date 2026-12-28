package com.keyfather.app.autofill

import android.text.InputType

/** The website a field is on, as reported by the app that shows it. */
data class WebSite(
    val scheme: String?,
    val host: String,
)

/** What another app tells about one of its text fields. [Id] is Android's id for it. */
data class ScreenField<Id>(
    val id: Id,
    /** From the app's autofill hints, or a web page's `autocomplete`. */
    val hints: List<String> = emptyList(),
    val inputType: Int = 0,
    /** The `type` of a web page's field. */
    val htmlType: String? = null,
    /** Its names, label and placeholder, for guessing when there is nothing better. */
    val names: List<String> = emptyList(),
    val isFocused: Boolean = false,
    val site: WebSite? = null,
)

/** Where a login goes. At least one of the two is there, and both are on [site]. */
data class LoginFields<Id>(
    val username: Id?,
    val password: Id?,
    val site: WebSite?,
)

private enum class FieldKind {
    PASSWORD,
    USERNAME,

    /** Counts only next to a password. */
    MAYBE_USERNAME,
    TEXT,

    /** Never filled, such as one-time codes and passwords being chosen. */
    IGNORED,
}

private val PASSWORD_HINTS = setOf("password", "currentpassword")
private val USERNAME_HINTS = setOf("username", "email", "emailaddress")
private val IGNORED_HINTS = listOf("newpassword", "newusername", "onetimecode", "smsotp", "2fa", "cc", "creditcard")
private val IGNORED_NAMES = listOf("search", "otp", "captcha", "coupon")
private val USERNAME_NAMES = listOf("user", "login", "mail", "account", "phone", "mobile")

/** Finds the login form in [fields], which are in the order they are on screen. Null if there is none. */
fun <Id> findLoginFields(fields: List<ScreenField<Id>>): LoginFields<Id>? {
    val focused = fields.firstOrNull { it.isFocused }
    val anchor = focused ?: fields.firstOrNull { it.kind() == FieldKind.PASSWORD } ?: fields.firstOrNull() ?: return null
    // Another site embedded in the page must not get this site's login.
    val form = fields.filter { it.site == anchor.site }.map { it to it.kind() }
    val start = form.indexOfFirst { it.first === anchor }

    val passwords = form.indices.filter { form[it].second == FieldKind.PASSWORD }
    val password = passwords.firstOrNull { it >= start } ?: passwords.lastOrNull()
    val username =
        if (password == null) {
            form.indices.firstOrNull { form[it].second == FieldKind.USERNAME && (focused == null || it == start) }
        } else {
            usernameFor(form.map { it.second }, password, start)
        }
    if (password == null && username == null) return null
    return LoginFields(username?.let { form[it].first.id }, password?.let { form[it].first.id }, anchor.site)
}

private fun usernameFor(
    kinds: List<FieldKind>,
    password: Int,
    focused: Int,
): Int? {
    if (kinds[focused] == FieldKind.USERNAME || kinds[focused] == FieldKind.MAYBE_USERNAME) return focused
    val before = (0 until password).reversed()
    return before.firstOrNull { kinds[it] == FieldKind.USERNAME }
        ?: before.firstOrNull { kinds[it] == FieldKind.MAYBE_USERNAME }
        ?: (password - 1).takeIf { it >= 0 && kinds[it] == FieldKind.TEXT }
}

private fun ScreenField<*>.kind(): FieldKind {
    // Web pages can put several in one, such as "username webauthn".
    val said = hints.flatMap { it.split(' ', ',') }.map { it.simplified() }
    val type = htmlType?.lowercase()
    return when {
        said.any { hint -> IGNORED_HINTS.any(hint::startsWith) } -> FieldKind.IGNORED
        type == "password" || said.any { it in PASSWORD_HINTS } -> FieldKind.PASSWORD
        type == "email" || said.any { it in USERNAME_HINTS } -> FieldKind.USERNAME
        type != null && type !in setOf("", "text", "tel") -> FieldKind.IGNORED
        else -> kindFromInputType() ?: kindFromNames()
    }
}

private fun ScreenField<*>.kindFromInputType(): FieldKind? {
    val variation = inputType and InputType.TYPE_MASK_VARIATION
    return when (inputType and InputType.TYPE_MASK_CLASS) {
        InputType.TYPE_CLASS_TEXT -> {
            when (variation) {
                InputType.TYPE_TEXT_VARIATION_PASSWORD,
                InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
                -> FieldKind.PASSWORD

                // Also used for ordinary fields that only want to turn off typing suggestions.
                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD -> {
                    FieldKind.PASSWORD.takeIf { names.any { "password" in it.simplified() } }
                }

                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
                -> FieldKind.USERNAME

                else -> null
            }
        }

        InputType.TYPE_CLASS_NUMBER -> {
            FieldKind.PASSWORD.takeIf {
                variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD &&
                    names.none { name -> IGNORED_NAMES.any { it in name.simplified() } }
            }
        }

        else -> null
    }
}

private fun ScreenField<*>.kindFromNames(): FieldKind {
    val simple = names.map { it.simplified() }
    return when {
        simple.any { name -> IGNORED_NAMES.any { it in name } } -> FieldKind.IGNORED
        simple.any { name -> USERNAME_NAMES.any { it in name } } -> FieldKind.MAYBE_USERNAME
        else -> FieldKind.TEXT
    }
}

/** "current-password", "currentPassword" and "CURRENT_PASSWORD" are all the same. */
private fun String.simplified() = lowercase().filter { it.isLetterOrDigit() }
