package com.keyfather.app.vault

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.architavd.designsystem.ui.ActionIcon
import com.architavd.designsystem.ui.AppPage
import com.architavd.designsystem.ui.AppTextField
import com.architavd.designsystem.ui.GroupRow
import com.architavd.designsystem.ui.MainButton
import com.architavd.designsystem.ui.PageStyle
import com.architavd.designsystem.ui.RowGroup
import com.architavd.designsystem.ui.RowPosition
import com.architavd.designsystem.ui.ScreenHeader
import com.architavd.designsystem.ui.SecondaryButton
import com.architavd.designsystem.ui.Spacing
import com.architavd.designsystem.ui.SupportingText
import com.keyfather.app.R

/** The form for a new login, or for changing a saved one. */
@Composable
fun AddEntryScreen(
    draft: Draft,
    isNew: Boolean,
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
    val focusManager = LocalFocusManager.current
    AppPage(PageStyle.DETAIL, modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Screen readers skip the form while the popup covers it.
            Column(modifier = if (pickerOpen) Modifier.clearAndSetSemantics {} else Modifier) {
                ScreenHeader(title = if (isNew) "Add password" else "Edit password", onBack = onCancel)
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(Spacing.large),
                    verticalArrangement = Arrangement.spacedBy(Spacing.large),
                ) {
                    KindChips(draft.kind, onChange = { onDraftChange(draft.copy(kind = it)) })
                    when (draft.kind) {
                        EntryKind.APP -> {
                            AppRow(
                                app = draft.app,
                                onClick = {
                                    // So that typing does not go into a field hidden behind the popup.
                                    focusManager.clearFocus()
                                    onPickApp()
                                },
                            )
                            LoginFields(draft, passwordRules, onDraftChange)
                        }

                        EntryKind.WEBSITE -> {
                            AppTextField(
                                value = draft.address,
                                onValueChange = { onDraftChange(draft.copy(address = it)) },
                                label = "Website address",
                                keyboardOptions =
                                    KeyboardOptions(keyboardType = KeyboardType.Uri, autoCorrectEnabled = false),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            LoginFields(draft, passwordRules, onDraftChange)
                        }
                    }
                    AppTextField(
                        value = draft.note,
                        onValueChange = { onDraftChange(draft.copy(note = it)) },
                        label = "Note",
                        singleLine = false,
                        // Notes can be secret too, so the keyboard should not learn from them.
                        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (saveFailed) {
                        Text("Could not save. Please try again.", color = MaterialTheme.colorScheme.error)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.small, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = onCancel) {
                            Text("Cancel")
                        }
                        MainButton(onClick = onSave, enabled = draft.canSave) {
                            Text("Save")
                        }
                    }
                }
            }
            if (pickerOpen) {
                AppPickerDialog(onChoose = onChooseApp, onDismiss = onDismissPicker)
            }
        }
    }
}

@Composable
private fun KindChips(
    selected: EntryKind,
    onChange: (EntryKind) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
        FilterChip(
            selected = selected == EntryKind.APP,
            onClick = { onChange(EntryKind.APP) },
            label = { Text("App") },
        )
        FilterChip(
            selected = selected == EntryKind.WEBSITE,
            onClick = { onChange(EntryKind.WEBSITE) },
            label = { Text("Website") },
        )
    }
}

@Composable
private fun AppRow(
    app: EntryTarget.App?,
    onClick: () -> Unit,
) {
    GroupRow(RowPosition.ONLY, onClick = onClick) {
        if (app != null) EntryIcon(app) else AddIcon()
        Column(modifier = Modifier.weight(1f)) {
            Text(app?.label ?: "Choose app", style = MaterialTheme.typography.bodyLarge)
            if (app != null) SupportingText("Tap to change")
        }
    }
}

/** The account ID and password as one group, with the generator underneath. */
@Composable
private fun LoginFields(
    draft: Draft,
    passwordRules: PasswordRules,
    onDraftChange: (Draft) -> Unit,
) {
    var passwordVisible by remember { mutableStateOf(false) }
    RowGroup {
        AppTextField(
            value = draft.username,
            onValueChange = { onDraftChange(draft.copy(username = it)) },
            label = "Account ID",
            position = RowPosition.FIRST,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth(),
        )
        PasswordField(
            draft = draft,
            onDraftChange = onDraftChange,
            visible = passwordVisible,
            onVisibleChange = { passwordVisible = it },
        )
    }
    SecondaryButton(
        onClick = {
            onDraftChange(draft.copy(password = generatePassword(passwordRules)))
            // Shown, so the user can see what they are about to save.
            passwordVisible = true
        },
    ) {
        Text("Generate password")
    }
}

/** The last row of a group. */
@Composable
private fun PasswordField(
    draft: Draft,
    onDraftChange: (Draft) -> Unit,
    visible: Boolean,
    onVisibleChange: (Boolean) -> Unit,
) {
    AppTextField(
        value = draft.password,
        onValueChange = { onDraftChange(draft.copy(password = it)) },
        label = "Password",
        position = RowPosition.LAST,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            Row {
                if (draft.password.isNotEmpty()) {
                    ActionIcon(
                        icon = R.drawable.ic_close,
                        contentDescription = "Clear password",
                        onClick = {
                            onDraftChange(draft.copy(password = ""))
                            // So the next password typed starts hidden.
                            onVisibleChange(false)
                        },
                    )
                }
                RevealButton(visible, onToggle = { onVisibleChange(!visible) })
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}
