package com.keyfather.app.autofill

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.architavd.designsystem.ui.AppPage
import com.architavd.designsystem.ui.AppTextField
import com.architavd.designsystem.ui.ConfirmPopup
import com.architavd.designsystem.ui.EmptyState
import com.architavd.designsystem.ui.GroupRow
import com.architavd.designsystem.ui.PageStyle
import com.architavd.designsystem.ui.RowPosition
import com.architavd.designsystem.ui.ScreenHeader
import com.architavd.designsystem.ui.SectionTitle
import com.architavd.designsystem.ui.Spacing
import com.architavd.designsystem.ui.SupportingText
import com.architavd.designsystem.ui.groupArrangement
import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.EntryIcon
import com.keyfather.app.vault.NO_ACCOUNT_ID
import com.keyfather.app.vault.VaultProblem

/**
 * Choosing a login for another app. Logins that belong to it are filled in with one tap. Any other has to be
 * confirmed first, because that is what a fake app or website would want.
 */
@Composable
fun ChooseLoginScreen(
    /** Null while the vault is locked. */
    logins: List<Credential>?,
    problem: VaultProblem?,
    target: FillTarget,
    name: String,
    onChoose: (login: Credential, isNew: Boolean) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var confirmingId by rememberSaveable { mutableStateOf<Long?>(null) }
    val confirming = logins?.find { it.id == confirmingId }
    val focusManager = LocalFocusManager.current
    BackHandler(enabled = confirming != null) { confirmingId = null }
    AppPage(PageStyle.LIST, modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Screen readers skip the list while the popup covers it.
            Column(modifier = if (confirming != null) Modifier.clearAndSetSemantics {} else Modifier) {
                ScreenHeader(title = "Fill in login", onBack = onCancel)
                SupportingText(
                    "For $name",
                    modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.small),
                )
                when {
                    logins == null -> {
                        if (problem != null) {
                            EmptyState(title = "Your vault could not be opened", hint = "Open Keyfather to see why.")
                        }
                    }

                    logins.isEmpty() -> {
                        EmptyState(title = "Nothing to fill in", hint = "Add your logins in Keyfather first.")
                    }

                    else -> {
                        AppTextField(
                            value = query,
                            onValueChange = { query = it },
                            label = "Search all logins",
                            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.large),
                        )
                        LoginList(
                            matching = logins.filter { it.matches(target) },
                            others = searchLogins(logins, query).filterNot { it.matches(target) },
                            onChooseMatching = { onChoose(it, false) },
                            onChooseOther = {
                                focusManager.clearFocus()
                                confirmingId = it.id
                            },
                        )
                    }
                }
            }
            confirming?.let { login ->
                ConfirmFillPopup(
                    login = login,
                    target = target,
                    name = name,
                    onConfirm = { onChoose(login, true) },
                    onDismiss = { confirmingId = null },
                )
            }
        }
    }
}

@Composable
private fun LoginList(
    matching: List<Credential>,
    others: List<Credential>,
    onChooseMatching: (Credential) -> Unit,
    onChooseOther: (Credential) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(Spacing.large), verticalArrangement = groupArrangement()) {
        if (matching.isNotEmpty()) {
            item { SectionTitle("Suggested") }
            itemsIndexed(matching, key = { _, login -> login.id }) { index, login ->
                LoginRow(login, RowPosition.of(index, matching.size), onClick = { onChooseMatching(login) })
            }
        }
        if (others.isNotEmpty()) {
            item {
                if (matching.isEmpty()) {
                    SectionTitle("Choose a login")
                } else {
                    SectionTitle("Other logins", modifier = Modifier.padding(top = Spacing.extraLarge))
                }
            }
            itemsIndexed(others, key = { _, login -> login.id }) { index, login ->
                LoginRow(login, RowPosition.of(index, others.size), onClick = { onChooseOther(login) })
            }
        } else if (matching.isEmpty()) {
            item { SupportingText("No logins found.") }
        }
    }
}

@Composable
private fun LoginRow(
    login: Credential,
    position: RowPosition,
    onClick: () -> Unit,
) {
    GroupRow(position, onClick = onClick) {
        EntryIcon(login.target)
        Column {
            Text(login.target.name, style = MaterialTheme.typography.bodyLarge)
            SupportingText(login.username.ifEmpty { NO_ACCOUNT_ID })
        }
    }
}

@Composable
private fun ConfirmFillPopup(
    login: Credential,
    target: FillTarget,
    name: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmPopup(title = "Use this login?", confirmLabel = "Fill in", onConfirm = onConfirm, onDismiss = onDismiss) {
        Text("Your ${login.target.name} login (${login.username.ifEmpty { NO_ACCOUNT_ID }}) will be given to $name.")
        if (target is FillTarget.App) {
            SupportingText("App: ${target.packageName}")
            target.claimedHost?.let {
                SupportingText("The app says this page is $it. Keyfather cannot check that.")
            }
        }
        if (target.toLink() == null) {
            Text(
                "Keyfather cannot check who made this app. Continue only if you trust it.",
                color = MaterialTheme.colorScheme.error,
            )
        } else {
            SupportingText("Continue only if this is where the login belongs. It is then suggested here next time.")
        }
    }
}

/** Every login whose name or account contains [query]. */
internal fun searchLogins(
    logins: List<Credential>,
    query: String,
): List<Credential> {
    val wanted = query.trim()
    return logins.filter {
        it.target.name.contains(wanted, ignoreCase = true) || it.username.contains(wanted, ignoreCase = true)
    }
}
