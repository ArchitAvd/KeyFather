package com.keyfather.app.autofill

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.keyfather.app.settings.SettingsPage
import com.keyfather.app.ui.SectionTitle
import com.keyfather.app.ui.Spacing
import com.keyfather.app.ui.SupportingText

/** Android itself has to turn autofill on, so this explains it and leads there. */
@Composable
fun AutofillSettingsScreen(
    isOn: Boolean,
    onTurnOn: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nextSection = Modifier.padding(top = Spacing.extraLarge)
    SettingsPage(title = "Fill in other apps", onBack = onBack, modifier = modifier) {
        Text(if (isOn) "On" else "Off", style = MaterialTheme.typography.titleMedium)
        SupportingText(
            "When you tap a login field in another app, Android offers \"Fill from Keyfather\". You unlock, choose the " +
                "login, and it is filled in. The other app gets only the login you choose.",
        )
        if (!isOn) {
            Button(onClick = onTurnOn, modifier = Modifier.padding(top = Spacing.large)) {
                Text("Turn on")
            }
        }
        SectionTitle("In Chrome", modifier = nextSection)
        SupportingText(
            "Chrome has its own switch. In Chrome, open Settings, then Autofill services, and choose Autofill using " +
                "another service.",
        )
        SectionTitle("The first time", modifier = nextSection)
        SupportingText(
            "Keyfather does not know yet which login belongs to an app, so you choose it from your list and confirm. " +
                "After that it is suggested first. Saved websites are recognised by their address.",
        )
        SectionTitle("Where it does not work", modifier = nextSection)
        SupportingText("Some apps do not allow autofill, and web pages without encryption (http) are left out.")
    }
}
