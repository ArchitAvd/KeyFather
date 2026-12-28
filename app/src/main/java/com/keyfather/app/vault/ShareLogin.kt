package com.keyfather.app.vault

import android.content.Context
import android.content.Intent

/** What is sent when a login is shared. The note is left out, because it can hold anything. */
internal fun shareText(login: Credential): String =
    listOfNotNull(
        login.target.name,
        login.username.takeIf { it.isNotEmpty() }?.let { "Account ID: $it" },
        "Password: ${login.password}",
    ).joinToString("\n")

/** Opens Android's share menu. The login leaves Keyfather unencrypted, so ask the user first. */
fun shareLogin(
    context: Context,
    login: Credential,
) {
    val send =
        Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, shareText(login))
    context.startActivity(Intent.createChooser(send, null))
}
