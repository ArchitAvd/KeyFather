package com.keyfather.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.architavd.designsystem.theme.AppTheme
import com.architavd.designsystem.theme.ThemeSettings
import com.architavd.designsystem.ui.Spacing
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
import com.keyfather.app.settings.SettingsScreen
import com.keyfather.app.settings.ThemeScreen
import com.keyfather.app.vault.AddEntryScreen
import com.keyfather.app.vault.AddIcon
import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.Draft
import com.keyfather.app.vault.EntryIcon
import com.keyfather.app.vault.EntryTarget
import com.keyfather.app.vault.LoginDetailsScreen
import com.keyfather.app.vault.PasswordRules
import com.keyfather.app.vault.groupByTarget

// Open this file in Android Studio and choose Split or Design to see everything without running the app.
// It is in the debug source set, so it is never part of a release build.

@Composable
private fun PreviewTheme(content: @Composable () -> Unit) {
    AppTheme(ThemeSettings()) {
        Surface(content = content)
    }
}

@PreviewLightDark
@Composable
private fun IconsPreview() =
    PreviewTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
            EntryIcon(EntryTarget.App("GitHub", "github"))
            EntryIcon(EntryTarget.Website("example.com"))
            AddIcon()
        }
    }

@PreviewLightDark
@Composable
private fun LoginDetailsPreview() =
    PreviewTheme {
        LoginDetailsScreen(
            group = groupByTarget(listOf(previewLogin, previewLogin.copy(id = 1, username = "sam", note = "Work"))).single(),
            deleteFailed = false,
            onCopyUsername = {},
            onCopyPassword = { true },
            onShare = {},
            onEdit = {},
            onDelete = {},
            onBack = {},
        )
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
            isNew = true,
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
        AutofillSettingsScreen(isOn = false, onChange = {}, onBack = {})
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
