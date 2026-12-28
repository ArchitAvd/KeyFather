package com.keyfather.app.lock

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.keyfather.app.ui.BrandLayout
import com.keyfather.app.ui.SupportingText
import com.keyfather.app.vault.VaultProblem

/**
 * Shown while locked. The phone's own prompt opens by itself on top of this screen and does the checking.
 * Cancelling it closes the app, so there is no button for trying again.
 */
@Composable
fun LockScreen(
    hasScreenLock: Boolean,
    problem: VaultProblem?,
    onSetUpScreenLock: () -> Unit,
    onStartOver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BrandLayout(modifier = modifier) {
        if (hasScreenLock) {
            problem?.let { Text(it.message, textAlign = TextAlign.Center) }
            if (problem == VaultProblem.KEY_LOST || problem == VaultProblem.DAMAGED) {
                StartOver(onStartOver)
            }
        } else {
            SupportingText("Set a screen lock on your phone to use Keyfather.", textAlign = TextAlign.Center)
            Button(onClick = onSetUpScreenLock) {
                Text("Open security settings")
            }
        }
    }
}

/** Asks a second time in place. A dialog would take the focus and bring up the privacy cover. */
@Composable
private fun StartOver(onStartOver: () -> Unit) {
    var confirming by remember { mutableStateOf(false) }
    if (confirming) {
        Text(
            "This permanently deletes every login saved in Keyfather.",
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        TextButton(onClick = onStartOver) {
            Text("Delete everything", color = MaterialTheme.colorScheme.error)
        }
        TextButton(onClick = { confirming = false }) {
            Text("Cancel")
        }
    } else {
        TextButton(onClick = { confirming = true }) {
            Text("Start over")
        }
    }
}

private val VaultProblem.message: String
    get() =
        when (this) {
            VaultProblem.KEY_LOST ->
                "Your saved logins can no longer be opened. This happens when the phone's screen lock is removed. " +
                    "Start over, and then import them if you have an exported file."

            VaultProblem.DAMAGED -> "The file with your saved logins is damaged or from a newer version of Keyfather."

            VaultProblem.FAILED -> "Something went wrong. Close Keyfather and open it again."
        }
