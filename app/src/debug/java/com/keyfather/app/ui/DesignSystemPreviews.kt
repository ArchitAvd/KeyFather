package com.keyfather.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.keyfather.app.R
import com.keyfather.app.autofill.AutofillSettingsScreen
import com.keyfather.app.autofill.ChooseLoginScreen
import com.keyfather.app.autofill.FillTarget
import com.keyfather.app.backup.BackupViewModel
import com.keyfather.app.backup.ExportScreen
import com.keyfather.app.backup.ImportScreen
import com.keyfather.app.lock.LockScreen
import com.keyfather.app.settings.AboutScreen
import com.keyfather.app.settings.AppSettings
import com.keyfather.app.settings.ClipboardScreen
import com.keyfather.app.settings.GeneratorScreen
import com.keyfather.app.settings.LockDelayScreen
import com.keyfather.app.settings.SettingsScreen
import com.keyfather.app.settings.ThemeScreen
import com.keyfather.app.theme.KeyfatherTheme
import com.keyfather.app.theme.ThemeSettings
import com.keyfather.app.vault.AddEntryScreen
import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.Draft
import com.keyfather.app.vault.EntryIcon
import com.keyfather.app.vault.EntryTarget
import com.keyfather.app.vault.PasswordRules

// Open this file in Android Studio and choose Split or Design to see everything without running the app.
// It is in the debug source set, so it is never part of a release build.

@Composable
private fun PreviewTheme(content: @Composable () -> Unit) {
    KeyfatherTheme(ThemeSettings()) {
        Surface(content = content)
    }
}

@PreviewLightDark
@Composable
private fun PartsPreview() =
    PreviewTheme {
        Column {
            ScreenHeader(title = "Header", onBack = {}, actions = {
                OutlinedActionIcon(icon = R.drawable.ic_settings, contentDescription = "Settings", onClick = {})
            })
            Column(
                modifier = Modifier.padding(Spacing.large),
                verticalArrangement = Arrangement.spacedBy(Spacing.large),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    Button(onClick = {}) { Text("Main") }
                    OutlinedButton(onClick = {}) { Text("Secondary") }
                    TextButton(onClick = {}) { Text("Cancel") }
                }
                AppCard(onClick = {}) {
                    EntryIcon(EntryTarget.Website("example.com"))
                    SupportingText("Supporting text")
                }
                AppTextField(value = "", onValueChange = {}, label = "Field")
                Column(modifier = Modifier.selectableGroup()) {
                    SectionTitle("Section title")
                    RadioRow(label = "Selected", selected = true, onClick = {})
                    RadioRow(label = "Not selected", selected = false, onClick = {})
                }
                Column {
                    SwitchRow(label = "On", checked = true, onCheckedChange = {})
                    SwitchRow(label = "Off", checked = false, onCheckedChange = {})
                }
            }
        }
    }

@PreviewLightDark
@Composable
private fun PopupPreview() =
    PreviewTheme {
        PopupOverlay(title = "Popup", onDismiss = {}) { SupportingText("Content") }
    }

@PreviewLightDark
@Composable
private fun EmptyStatePreview() =
    PreviewTheme {
        EmptyState(title = "Nothing saved yet", hint = "Tap + to add your first password.")
    }

@PreviewLightDark
@Composable
private fun LockPreview() =
    PreviewTheme {
        LockScreen(
            hasScreenLock = true,
            problem = null,
            onSetUpScreenLock = {},
            onStartOver = {},
        )
    }

@PreviewLightDark
@Composable
private fun AddEntryPreview() =
    PreviewTheme {
        AddEntryScreen(
            draft = Draft(),
            passwordRules = PasswordRules(),
            saveFailed = false,
            pickerOpen = false,
            onDraftChange = {},
            onPickApp = {},
            onChooseApp = {},
            onDismissPicker = {},
            onSave = {},
            onCancel = {},
        )
    }

@PreviewLightDark
@Composable
private fun SettingsPreview() =
    PreviewTheme {
        SettingsScreen(
            settings = AppSettings(),
            theme = ThemeSettings(),
            autofillOn = false,
            onOpenLockDelay = {},
            onOpenClipboard = {},
            onOpenGenerator = {},
            onOpenAutofill = {},
            onOpenExport = {},
            onOpenImport = {},
            onOpenTheme = {},
            onOpenAbout = {},
            onBack = {},
        )
    }

@PreviewLightDark
@Composable
private fun LockDelayPreview() =
    PreviewTheme {
        LockDelayScreen(settings = AppSettings(), onChange = {}, onBack = {})
    }

@PreviewLightDark
@Composable
private fun ClipboardPreview() =
    PreviewTheme {
        ClipboardScreen(settings = AppSettings(), onChange = {}, onBack = {})
    }

@PreviewLightDark
@Composable
private fun GeneratorPreview() =
    PreviewTheme {
        GeneratorScreen(rules = PasswordRules(), onChange = {}, onBack = {})
    }

@PreviewLightDark
@Composable
private fun AboutPreview() =
    PreviewTheme {
        AboutScreen(version = "0.1.0", onBack = {})
    }

@PreviewLightDark
@Composable
private fun ThemePreview() =
    PreviewTheme {
        ThemeScreen(settings = ThemeSettings(), onChange = {}, onBack = {})
    }

private val previewLogin = Credential(0, EntryTarget.App("GitHub", "github"), "alex", "secret")

@PreviewLightDark
@Composable
private fun AutofillSettingsPreview() =
    PreviewTheme {
        AutofillSettingsScreen(isOn = false, onTurnOn = {}, onBack = {})
    }

@PreviewLightDark
@Composable
private fun ChooseLoginPreview() =
    PreviewTheme {
        ChooseLoginScreen(
            logins = listOf(previewLogin),
            problem = null,
            target = FillTarget.Website("github.com"),
            name = "github.com",
            onChoose = { _, _ -> },
            onCancel = {},
        )
    }

@PreviewLightDark
@Composable
private fun ExportPreview() =
    PreviewTheme {
        ExportScreen(viewModel = remember { BackupViewModel() }, logins = listOf(previewLogin), onBack = {})
    }

@PreviewLightDark
@Composable
private fun ImportPreview() =
    PreviewTheme {
        ImportScreen(viewModel = remember { BackupViewModel() }, onChooseFile = {}, onImport = {}, onBack = {})
    }
