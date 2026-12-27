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
import androidx.compose.ui.unit.dp

private const val HIDDEN_PASSWORD = "••••••••"

/** The accounts of one app or website, where their passwords can be revealed. */
@Composable
fun AccountsDialog(
    group: EntryGroup,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PopupOverlay(title = group.target.name, onDismiss = onDismiss, modifier = modifier) {
        LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
            items(group.accounts, key = { it.id }) { account ->
                AccountRow(account)
            }
        }
    }
}

@Composable
private fun AccountRow(account: Credential) {
    // Not saved, so a password is hidden again once the popup closes.
    var revealed by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(account.username.ifEmpty { NO_ACCOUNT_ID }, style = MaterialTheme.typography.bodyLarge)
            Text(
                if (revealed) account.password else HIDDEN_PASSWORD,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        RevealButton(revealed, onToggle = { revealed = !revealed })
    }
}
