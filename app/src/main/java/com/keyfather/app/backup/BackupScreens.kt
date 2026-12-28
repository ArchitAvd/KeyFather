package com.keyfather.app.backup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.architavd.designsystem.ui.AppTextField
import com.architavd.designsystem.ui.MainButton
import com.architavd.designsystem.ui.RowGroup
import com.architavd.designsystem.ui.RowPosition
import com.architavd.designsystem.ui.SecondaryButton
import com.architavd.designsystem.ui.Spacing
import com.architavd.designsystem.ui.SupportingText
import com.keyfather.app.settings.SettingsPage
import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.RevealButton

@Composable
fun ExportScreen(
    viewModel: BackupViewModel,
    logins: List<Credential>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsPage(title = "Export logins", onBack = onBack, modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
            SupportingText(
                "Saves all your logins to one encrypted file, wherever you choose. Only this passphrase opens it, " +
                    "on this phone or another one. Keyfather does not store the passphrase, and without it the file " +
                    "cannot be opened by anyone.",
            )
            if (logins.isEmpty()) {
                Text("There are no logins to export yet.")
            } else {
                RowGroup {
                    PassphraseField(viewModel.passphrase, viewModel::updatePassphrase, "Passphrase", RowPosition.FIRST)
                    PassphraseField(viewModel.repeated, viewModel::updateRepeated, "Repeat passphrase", RowPosition.LAST)
                }
                SupportingText(
                    if (viewModel.repeated.isNotEmpty() && viewModel.passphrase != viewModel.repeated) {
                        "The two passphrases are different."
                    } else {
                        "At least $MIN_PASSPHRASE_LENGTH characters. Several random words work well."
                    },
                )
                MainButton(onClick = { viewModel.startExport(logins.toList()) }, enabled = viewModel.canExport) {
                    Text(if (viewModel.isBusy) "Please wait…" else "Export")
                }
            }
            Message(viewModel.message)
        }
    }
}

@Composable
fun ImportScreen(
    viewModel: BackupViewModel,
    onChooseFile: () -> Unit,
    onImport: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsPage(title = "Import logins", onBack = onBack, modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
            SupportingText(
                "Adds the logins from a file exported from Keyfather. Logins you already have stay as they are, and " +
                    "exact copies are skipped.",
            )
            SecondaryButton(onClick = onChooseFile, enabled = !viewModel.isBusy) {
                Text(if (viewModel.hasFile) "Choose another file" else "Choose file")
            }
            if (viewModel.hasFile) {
                PassphraseField(viewModel.passphrase, viewModel::updatePassphrase, "Passphrase of the file")
                MainButton(onClick = onImport, enabled = viewModel.canImport) {
                    Text(if (viewModel.isBusy) "Please wait…" else "Import")
                }
            }
            Message(viewModel.message)
        }
    }
}

@Composable
private fun PassphraseField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    position: RowPosition = RowPosition.ONLY,
) {
    var visible by remember { mutableStateOf(false) }
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        position = position,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = { RevealButton(visible, onToggle = { visible = !visible }) },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun Message(message: BackupMessage?) {
    if (message == null) return
    Text(message.text, color = if (message.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
}
