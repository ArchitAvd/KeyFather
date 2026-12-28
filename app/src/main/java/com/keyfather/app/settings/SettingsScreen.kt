package com.keyfather.app.settings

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
import com.architavd.designsystem.theme.ThemeSettings
import com.architavd.designsystem.ui.AppPage
import com.architavd.designsystem.ui.GroupRow
import com.architavd.designsystem.ui.PageStyle
import com.architavd.designsystem.ui.RowGroup
import com.architavd.designsystem.ui.RowPosition
import com.architavd.designsystem.ui.ScreenHeader
import com.architavd.designsystem.ui.SectionTitle
import com.architavd.designsystem.ui.Spacing
import com.architavd.designsystem.ui.SupportingText

/** The list of settings. Each one opens its own page. */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    theme: ThemeSettings,
    autofillOn: Boolean,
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
    SettingsPage(title = "Settings", style = PageStyle.LIST, onBack = onBack, modifier = modifier) {
        val nextSection = Modifier.padding(top = Spacing.extraLarge)
        SectionTitle("Security")
        RowGroup {
            SettingRow(RowPosition.ONLY, "Clear copied passwords", settings.clipboardDelay.label, onOpenClipboard)
        }
        SectionTitle("Passwords", modifier = nextSection)
        RowGroup {
            SettingRow(RowPosition.FIRST, "Password generator", "${settings.passwordRules.length} characters", onOpenGenerator)
            SettingRow(RowPosition.LAST, "Fill in other apps", if (autofillOn) "On" else "Off", onOpenAutofill)
        }
        SectionTitle("Backup", modifier = nextSection)
        RowGroup {
            SettingRow(RowPosition.FIRST, "Export logins", "To an encrypted file", onOpenExport)
            SettingRow(RowPosition.LAST, "Import logins", "From a file exported from Keyfather", onOpenImport)
        }
        SectionTitle("Appearance", modifier = nextSection)
        SettingRow(RowPosition.ONLY, "App theme", "${theme.mode.label}, ${theme.color.label}", onOpenTheme)
        SectionTitle("About", modifier = nextSection)
        SettingRow(RowPosition.ONLY, "About Keyfather", "Version and how your logins are protected", onOpenAbout)
    }
}

/** The name of a setting, with what it is set to underneath. */
@Composable
private fun SettingRow(
    position: RowPosition,
    title: String,
    detail: String,
    onClick: () -> Unit,
) {
    GroupRow(position, onClick = onClick) {
        Column {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            SupportingText(detail)
        }
    }
}

/** What every settings page shares: a header with a back arrow, above its scrolling content. */
@Composable
internal fun SettingsPage(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    style: PageStyle = PageStyle.DETAIL,
    content: @Composable ColumnScope.() -> Unit,
) {
    AppPage(style, modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = title, onBack = onBack)
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Spacing.large),
                content = content,
            )
        }
    }
}

/** A row that only explains something. */
@Composable
internal fun InfoRow(text: String) {
    GroupRow(RowPosition.ONLY) {
        SupportingText(text)
    }
}
