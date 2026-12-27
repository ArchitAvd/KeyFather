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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.keyfather.app.R
import com.keyfather.app.ui.ActionIcon
import com.keyfather.app.ui.AppTextField
import com.keyfather.app.ui.ScreenHeader
import com.keyfather.app.ui.Spacing
import com.keyfather.app.ui.SupportingText

/** The form for typing in a login by hand. */
@Composable
fun AddEntryScreen(
    draft: Draft,
    passwordRules: PasswordRules,
    saveFailed: Boolean,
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
        // Screen readers skip the form while the popup covers it.
        Column(modifier = if (pickerOpen) Modifier.clearAndSetSemantics {} else Modifier) {
            ScreenHeader(title = "Add password", onBack = onCancel)
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(Spacing.large),
                verticalArrangement = Arrangement.spacedBy(Spacing.large),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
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
                    AppTextField(
                        value = draft.address,
                        onValueChange = { onDraftChange(draft.copy(address = it)) },
                        label = "Website address",
                        keyboardOptions =
                            KeyboardOptions(keyboardType = KeyboardType.Uri, autoCorrectEnabled = false),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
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
                            if (target != null) EntryIcon(target) else AddIcon()
                        }
                    } else {
                        if (target != null) EntryIcon(target) else LetterIcon("?")
                    }
                    AppTextField(
                        value = draft.username,
                        onValueChange = { onDraftChange(draft.copy(username = it)) },
                        label = "Account ID",
                        keyboardOptions =
                            KeyboardOptions(keyboardType = KeyboardType.Email, autoCorrectEnabled = false),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (draft.kind == EntryKind.APP) {
                    SupportingText(draft.app?.label ?: "Tap the icon to choose the app.")
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppTextField(
                        value = draft.password,
                        onValueChange = { onDraftChange(draft.copy(password = it)) },
                        label = "Password",
                        keyboardOptions =
                            KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
                        visualTransformation =
                            if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Row {
                                if (draft.password.isNotEmpty()) {
                                    ActionIcon(
                                        icon = R.drawable.ic_close,
                                        contentDescription = "Clear password",
                                        onClick = {
                                            onDraftChange(draft.copy(password = ""))
                                            // So the next password typed starts hidden.
                                            passwordVisible = false
                                        },
                                    )
                                }
                                RevealButton(passwordVisible, onToggle = { passwordVisible = !passwordVisible })
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = {
                            onDraftChange(draft.copy(password = generatePassword(passwordRules)))
                            // Shown, so the user can see what they are about to save.
                            passwordVisible = true
                        },
                    ) {
                        Text("Generate")
                    }
                }
                if (saveFailed) {
                    Text("Could not save. Please try again.", color = MaterialTheme.colorScheme.error)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    Button(onClick = onSave, enabled = draft.canSave) {
                        Text("Save")
                    }
                    TextButton(onClick = onCancel) {
                        Text("Cancel")
                    }
                }
            }
        }
        if (pickerOpen) {
            AppPickerDialog(onChoose = onChooseApp, onDismiss = onDismissPicker)
        }
    }
}
