package com.keyfather.app.vault

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.architavd.designsystem.ui.ActionIcon
import com.architavd.designsystem.ui.AppPage
import com.architavd.designsystem.ui.ConfirmPopup
import com.architavd.designsystem.ui.DetailHeader
import com.architavd.designsystem.ui.GroupRow
import com.architavd.designsystem.ui.MainButton
import com.architavd.designsystem.ui.PageStyle
import com.architavd.designsystem.ui.RowGroup
import com.architavd.designsystem.ui.RowPosition
import com.architavd.designsystem.ui.Spacing
import com.architavd.designsystem.ui.SupportingText
import com.keyfather.app.R
import com.keyfather.app.autofill.hostOf

private const val HIDDEN_PASSWORD = "••••••••"

/** One app or website with all of its accounts. Sharing and deleting ask first. */
@Composable
fun LoginDetailsScreen(
    group: EntryGroup,
    deleteFailed: Boolean,
    onCopyUsername: (String) -> Unit,
    onCopyPassword: (String) -> Boolean,
    onShare: (Credential) -> Unit,
    onEdit: (Credential) -> Unit,
    onDelete: (Credential) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Forgotten when the app locks, because this page leaves the screen then.
    var sharingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    val sharing = group.accounts.find { it.id == sharingId }
    val deleting = group.accounts.find { it.id == deletingId }
    val popupOpen = sharing != null || deleting != null
    BackHandler(enabled = popupOpen) {
        sharingId = null
        deletingId = null
    }
    AppPage(PageStyle.DETAIL, modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                // Screen readers skip the page while the popup covers it.
                modifier =
                    (if (popupOpen) Modifier.clearAndSetSemantics {} else Modifier)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = Spacing.large),
            ) {
                DetailHeader(title = group.target.name, onBack = onBack) {
                    EntryIcon(group.target, size = 40.dp)
                }
                Column(
                    modifier = Modifier.padding(horizontal = Spacing.large),
                    verticalArrangement = Arrangement.spacedBy(Spacing.large),
                ) {
                    websitesOf(group).forEach { SupportingText(it) }
                    if (deleteFailed) {
                        Text("Could not delete. Please try again.", color = MaterialTheme.colorScheme.error)
                    }
                    group.accounts.forEachIndexed { index, account ->
                        // By id, so that a revealed password does not carry over to the next account.
                        key(account.id) {
                            AccountDetails(
                                account = account,
                                onCopyUsername = { onCopyUsername(account.username) },
                                onCopyPassword = { onCopyPassword(account.password) },
                                onShare = { sharingId = account.id },
                                onEdit = { onEdit(account) },
                                onDelete = { deletingId = account.id },
                                modifier = if (index > 0) Modifier.padding(top = Spacing.large) else Modifier,
                            )
                        }
                    }
                }
            }
            sharing?.let { login ->
                SharePopup(
                    login = login,
                    onConfirm = {
                        sharingId = null
                        onShare(login)
                    },
                    onDismiss = { sharingId = null },
                )
            }
            deleting?.let { login ->
                DeletePopup(
                    login = login,
                    onConfirm = {
                        deletingId = null
                        onDelete(login)
                    },
                    onDismiss = { deletingId = null },
                )
            }
        }
    }
}

@Composable
private fun AccountDetails(
    account: Credential,
    onCopyUsername: () -> Unit,
    onCopyPassword: () -> Boolean,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
        RowGroup {
            GroupRow(RowPosition.FIRST) {
                Text(
                    account.username.ifEmpty { NO_ACCOUNT_ID },
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                if (account.username.isNotEmpty()) {
                    ActionIcon(R.drawable.ic_content_copy, contentDescription = "Copy account ID", onClick = onCopyUsername)
                }
            }
            PasswordRow(account.password, onCopyPassword)
        }
        // Only shown here. It is changed with the Edit button, like everything else.
        GroupRow(RowPosition.ONLY) {
            Column {
                SupportingText("Note")
                if (account.note.isNotEmpty()) {
                    Text(account.note, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ActionIcon(R.drawable.ic_share, contentDescription = "Share", onClick = onShare)
            Spacer(modifier = Modifier.weight(1f))
            MainButton(onClick = onEdit) {
                Text("Edit")
            }
            MainButton(onClick = onDelete) {
                Text("Delete")
            }
        }
    }
}

@Composable
private fun PasswordRow(
    password: String,
    onCopy: () -> Boolean,
) {
    // Not saved, so the password is hidden again once this page closes.
    var revealed by remember { mutableStateOf(false) }
    var copyFailed by remember { mutableStateOf(false) }
    GroupRow(RowPosition.LAST) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (revealed) password else HIDDEN_PASSWORD,
                style = MaterialTheme.typography.bodyLarge,
                modifier = if (revealed) Modifier else Modifier.clearAndSetSemantics {},
            )
            if (copyFailed) {
                Text("Could not copy. Please try again.", color = MaterialTheme.colorScheme.error)
            }
        }
        Row {
            RevealButton(revealed, onToggle = { revealed = !revealed })
            ActionIcon(
                icon = R.drawable.ic_content_copy,
                contentDescription = "Copy password",
                onClick = { copyFailed = !onCopy() },
            )
        }
    }
}

@Composable
private fun SharePopup(
    login: Credential,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmPopup(
        title = "Share this password?",
        confirmLabel = "Share anyway",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    ) {
        Text(
            "Your ${login.target.name} account ID and password will be sent as plain, readable text. Keyfather can no " +
                "longer protect them after that.",
        )
        SupportingText(
            "Android's share menu, the app you choose and anyone who sees the message can read them. They may also " +
                "stay in chat history or backups.",
        )
        SupportingText("Share only with someone you trust, and change the password afterwards if you can.")
    }
}

@Composable
private fun DeletePopup(
    login: Credential,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmPopup(
        title = "Delete this login?",
        confirmLabel = "Delete",
        destructive = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    ) {
        Text(
            "Your ${login.target.name} login (${login.username.ifEmpty { NO_ACCOUNT_ID }}) will be deleted from this phone " +
                "for good. Your ${login.target.name} account itself is not changed.",
        )
    }
}

/** The websites a group's logins belong to: the saved one, and those where autofill has used them. */
internal fun websitesOf(group: EntryGroup): List<String> {
    val saved = group.accounts.mapNotNull { (it.target as? EntryTarget.Website)?.let { site -> hostOf(site.address) ?: site.name } }
    val used =
        group.accounts
            .flatMap { it.links }
            .filterIsInstance<LoginLink.Website>()
            .map { it.host }
    return (saved + used).distinct()
}
