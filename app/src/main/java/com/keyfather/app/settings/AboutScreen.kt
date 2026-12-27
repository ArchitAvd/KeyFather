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
        SectionTitle("No backup yet", modifier = nextSection)
        SupportingText(
            "If you lose this phone, uninstall Keyfather or remove the phone's screen lock, your logins are gone " +
                "and cannot be recovered.",
        )
    }
}
