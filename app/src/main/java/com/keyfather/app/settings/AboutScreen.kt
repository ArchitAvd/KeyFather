package com.keyfather.app.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.keyfather.app.ui.SectionTitle
import com.keyfather.app.ui.Spacing
import com.keyfather.app.ui.SupportingText

@Composable
fun AboutScreen(
    version: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nextSection = Modifier.padding(top = Spacing.extraLarge)
    SettingsPage(title = "About Keyfather", onBack = onBack, modifier = modifier) {
        SectionTitle("Version")
        SupportingText(version)
        SectionTitle("How your logins are protected", modifier = nextSection)
        SupportingText(
            "They are encrypted and saved only on this phone. The key is released only after you unlock with your " +
                "fingerprint, face or screen lock. Keyfather has no internet access.",
        )
        SectionTitle("Backup", modifier = nextSection)
        SupportingText(
            "If you lose this phone, uninstall Keyfather or remove the phone's screen lock, the logins on it are " +
                "gone. Only a file you exported before can bring them back, together with its passphrase. Export " +
                "again after adding logins, because the file does not update itself.",
        )
    }
}
