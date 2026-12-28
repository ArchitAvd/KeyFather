package com.keyfather.app.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.keyfather.app.theme.ThemeSettings
import com.keyfather.app.ui.AppCard
import com.keyfather.app.ui.ScreenHeader
import com.keyfather.app.ui.SectionTitle
import com.keyfather.app.ui.Spacing
import com.keyfather.app.ui.SupportingText

/** The list of settings. Each one opens its own page. */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    theme: ThemeSettings,
    autofillOn: Boolean,
    onOpenLockDelay: () -> Unit,
    onOpenClipboard: () -> Unit,
    onOpenGenerator: () -> Unit,
    onOpenAutofill: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsPage(title = "Settings", onBack = onBack, modifier = modifier) {
        val nextSection = Modifier.padding(top = Spacing.extraLarge)
        SectionTitle("Security")
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
            SettingCard("Lock after leaving", settings.lockDelay.label, onOpenLockDelay)
            SettingCard("Clear copied passwords", settings.clipboardDelay.label, onOpenClipboard)
        }
        SectionTitle("Passwords", modifier = nextSection)
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
            SettingCard("Password generator", "${settings.passwordRules.length} characters", onOpenGenerator)
            SettingCard("Fill in other apps", if (autofillOn) "On" else "Off", onOpenAutofill)
        }
        SectionTitle("Backup", modifier = nextSection)
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
            SettingCard("Export logins", "To an encrypted file", onOpenExport)
            SettingCard("Import logins", "From a file exported from Keyfather", onOpenImport)
        }
        SectionTitle("Appearance", modifier = nextSection)
        SettingCard("App theme", "${theme.mode.label}, ${theme.color.label}", onOpenTheme)
        SectionTitle("About", modifier = nextSection)
        SettingCard("About Keyfather", "Version and how your logins are protected", onOpenAbout)
    }
}

/** The name of a setting, with what it is set to underneath. */
@Composable
private fun SettingCard(
    title: String,
    detail: String,
    onClick: () -> Unit,
) {
    AppCard(onClick = onClick) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        SupportingText(detail)
    }
}

/** What every settings page shares: a header with a back arrow, above its scrolling content. */
@Composable
internal fun SettingsPage(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(title = title, onBack = onBack)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Spacing.large),
            content = content,
        )
    }
}
