package com.keyfather.app.vault

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.keyfather.app.R

/** The form for typing in a login by hand. */
@Composable
fun AddEntryScreen(
    draft: Draft,
    pickerOpen: Boolean,
    onDraftChange: (Draft) -> Unit,
    onPickApp: () -> Unit,
    onChooseApp: (EntryTarget.App) -> Unit,
    onDismissPicker: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier
                    // Screen readers skip the form while the popup covers it.
                    .then(if (pickerOpen) Modifier.clearAndSetSemantics {} else Modifier)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Add password", style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = draft.kind == EntryKind.APP,
                    onClick = { onDraftChange(draft.copy(kind = EntryKind.APP)) },
                    label = { Text("App") },
                )
                FilterChip(
                    selected = draft.kind == EntryKind.WEBSITE,
                    onClick = { onDraftChange(draft.copy(kind = EntryKind.WEBSITE)) },
                    label = { Text("Website") },
                )
            }
            if (draft.kind == EntryKind.WEBSITE) {
                OutlinedTextField(
                    value = draft.address,
                    onValueChange = { onDraftChange(draft.copy(address = it)) },
                    label = { Text("Website address") },
                    singleLine = true,
                    keyboardOptions =
                        KeyboardOptions(keyboardType = KeyboardType.Uri, autoCorrectEnabled = false),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val target = draft.target
                if (draft.kind == EntryKind.APP) {
                    IconButton(
                        onClick = {
                            // So that typing does not go into a field hidden behind the popup.
                            focusManager.clearFocus()
                            onPickApp()
                        },
                        modifier =
                            Modifier
                                .size(56.dp)
                                .semantics { contentDescription = "Choose app: ${target?.name ?: "none"}" },
                    ) {
                        if (target != null) EntryIcon(target) else LetterIcon("+")
                    }
                } else {
                    if (target != null) EntryIcon(target) else LetterIcon("?")
                }
                OutlinedTextField(
                    value = draft.username,
                    onValueChange = { onDraftChange(draft.copy(username = it)) },
                    label = { Text("Account ID") },
                    singleLine = true,
                    keyboardOptions =
                        KeyboardOptions(keyboardType = KeyboardType.Email, autoCorrectEnabled = false),
                    modifier = Modifier.weight(1f),
                )
            }
            if (draft.kind == EntryKind.APP) {
                Text(
                    draft.app?.label ?: "Tap the icon to choose the app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = draft.password,
                    onValueChange = { onDraftChange(draft.copy(password = it)) },
                    label = { Text("Password") },
                    singleLine = true,
                    keyboardOptions =
                        KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
                    visualTransformation =
                        if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Row {
                            if (draft.password.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        onDraftChange(draft.copy(password = ""))
                                        // So the next password typed starts hidden.
                                        passwordVisible = false
                                    },
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_close),
                                        contentDescription = "Clear password",
                                    )
                                }
                            }
                            RevealButton(passwordVisible, onToggle = { passwordVisible = !passwordVisible })
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = {
                        onDraftChange(draft.copy(password = generatePassword()))
                        // Shown, so the user can see what they are about to save.
                        passwordVisible = true
                    },
                ) {
                    Text("Generate")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSave, enabled = draft.canSave) {
                    Text("Save")
                }
                TextButton(onClick = onCancel) {
                    Text("Cancel")
                }
            }
        }
        if (pickerOpen) {
            AppPickerDialog(onChoose = onChooseApp, onDismiss = onDismissPicker)
        }
    }
}
