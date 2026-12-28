package com.keyfather.app.autofill

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.architavd.designsystem.ui.RowPosition
import com.architavd.designsystem.ui.SectionTitle
import com.architavd.designsystem.ui.Spacing
import com.architavd.designsystem.ui.SupportingText
import com.architavd.designsystem.ui.SwitchRow
import com.keyfather.app.settings.InfoRow
import com.keyfather.app.settings.SettingsPage

/** Android itself has to turn autofill on, so this explains it and leads there. */
@Composable
fun AutofillSettingsScreen(
    isOn: Boolean,
    onChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nextSection = Modifier.padding(top = Spacing.extraLarge)
    SettingsPage(title = "Fill in other apps", onBack = onBack, modifier = modifier) {
        SwitchRow("Fill in other apps", checked = isOn, onCheckedChange = onChange, position = RowPosition.ONLY)
        SupportingText(
            "When you tap a login field in another app, Android offers \"Fill from Keyfather\". You unlock, choose the " +
                "login, and it is filled in. The other app gets only the login you choose. Android asks you to confirm " +
                "when you turn this on.",
            modifier = Modifier.padding(top = Spacing.large),
        )
        SectionTitle("In Chrome", modifier = nextSection)
        InfoRow(
            "Chrome has its own switch. In Chrome, open Settings, then Autofill services, and choose Autofill using " +
                "another service.",
        )
        SectionTitle("The first time", modifier = nextSection)
        InfoRow(
            "Keyfather does not know yet which login belongs to an app, so you choose it from your list and confirm. " +
                "After that it is suggested first. Saved websites are recognised by their address.",
        )
        SectionTitle("Where it does not work", modifier = nextSection)
        InfoRow("Some apps do not allow autofill, and web pages without encryption (http) are left out.")
    }
}
