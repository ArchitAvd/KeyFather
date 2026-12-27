package com.keyfather.app.vault

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.keyfather.app.R
import com.keyfather.app.ui.ActionIcon
import com.keyfather.app.ui.PopupOverlay
import com.keyfather.app.ui.Spacing
import com.keyfather.app.ui.SupportingText

private const val HIDDEN_PASSWORD = "••••••••"

/** The accounts of one app or website, where their passwords can be revealed or copied. */
@Composable
fun AccountsDialog(
    group: EntryGroup,
    onCopyPassword: (String) -> Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PopupOverlay(title = group.target.name, onDismiss = onDismiss, modifier = modifier) {
        LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
            items(group.accounts, key = { it.id }) { account ->
                AccountRow(account, onCopyPassword = { onCopyPassword(account.password) })
            }
        }
    }
}

@Composable
private fun AccountRow(
    account: Credential,
    onCopyPassword: () -> Boolean,
) {
    // Not saved, so a password is hidden again once the popup closes.
    var revealed by remember { mutableStateOf(false) }
    var copyFailed by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(account.username.ifEmpty { NO_ACCOUNT_ID }, style = MaterialTheme.typography.bodyLarge)
            SupportingText(if (revealed) account.password else HIDDEN_PASSWORD)
            if (copyFailed) {
                Text("Could not copy. Please try again.", color = MaterialTheme.colorScheme.error)
            }
        }
        ActionIcon(
            icon = R.drawable.ic_content_copy,
            contentDescription = "Copy password",
            onClick = { copyFailed = !onCopyPassword() },
        )
        RevealButton(revealed, onToggle = { revealed = !revealed })
    }
}
