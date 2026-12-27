package com.keyfather.app.vault

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.keyfather.app.R
import com.keyfather.app.settings.SettingsScreen
import com.keyfather.app.settings.ThemeScreen
import com.keyfather.app.theme.ThemeSettings

const val NO_ACCOUNT_ID = "No account ID"

/** Everything behind the lock: the list of logins, the add form, the app picker and the settings. */
@Composable
fun VaultScreen(
    viewModel: VaultViewModel,
    theme: ThemeSettings,
    onThemeChange: (ThemeSettings) -> Unit,
    onLock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = viewModel.page != VaultPage.LIST, onBack = viewModel::back)
    when (viewModel.page) {
        VaultPage.LIST -> {
            EntryList(
                entries = viewModel.entries,
                onAdd = viewModel::startAdd,
                onLock = onLock,
                onOpenSettings = viewModel::openSettings,
                modifier = modifier,
            )
        }

        // One branch for both, so the form keeps its state while the popup is open.
        VaultPage.ADD, VaultPage.PICK_APP -> {
            AddEntryScreen(
                draft = viewModel.draft,
                pickerOpen = viewModel.page == VaultPage.PICK_APP,
                onDraftChange = viewModel::updateDraft,
                onPickApp = viewModel::pickApp,
                onChooseApp = viewModel::chooseApp,
                onDismissPicker = viewModel::back,
                onSave = viewModel::save,
                onCancel = viewModel::back,
                modifier = modifier,
            )
        }

        VaultPage.SETTINGS -> {
            SettingsScreen(
                theme = theme,
                onOpenTheme = viewModel::openTheme,
                onBack = viewModel::back,
                modifier = modifier,
            )
        }

        VaultPage.THEME -> {
            ThemeScreen(
                settings = theme,
                onChange = onThemeChange,
                onBack = viewModel::back,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun EntryList(
    entries: List<Credential>,
    onAdd: () -> Unit,
    onLock: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Forgotten when the app locks, because this list leaves the screen then.
    var openKey by rememberSaveable { mutableStateOf<String?>(null) }
    val groups = groupByTarget(entries)
    val openGroup = groups.find { it.key == openKey }
    // Screen readers skip the list while the popup covers it.
    val behindPopup = if (openGroup != null) Modifier.clearAndSetSemantics {} else Modifier
    BackHandler(enabled = openGroup != null) { openKey = null }
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = behindPopup.fillMaxSize().padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Your vault", style = MaterialTheme.typography.headlineMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(onClick = onLock) {
                        Text("Lock")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(painter = painterResource(R.drawable.ic_settings), contentDescription = "Settings")
                    }
                }
            }
            Text(
                "Not saved yet: use made-up passwords.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            if (entries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nothing saved yet.")
                }
            } else {
                // The bottom padding lets the last row scroll clear of the add button.
                LazyColumn(contentPadding = PaddingValues(bottom = 96.dp)) {
                    items(groups, key = { it.key }) { group ->
                        EntryGroupCard(group, onClick = { openKey = group.key })
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = onAdd,
            modifier =
                behindPopup
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .semantics { contentDescription = "Add password" },
        ) {
            Text("+", style = MaterialTheme.typography.headlineMedium)
        }
        openGroup?.let { group ->
            AccountsDialog(group, onDismiss = { openKey = null })
        }
    }
}

/** The app or website, with each of its accounts underneath. Tapping it opens the popup. */
@Composable
private fun EntryGroupCard(
    group: EntryGroup,
    onClick: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EntryIcon(group.target)
                Text(group.target.name, style = MaterialTheme.typography.titleMedium)
            }
            group.accounts.forEach { account ->
                Text(
                    account.username.ifEmpty { NO_ACCOUNT_ID },
                    style = MaterialTheme.typography.bodyLarge,
                    // Indented to line up with the name above, past the icon.
                    modifier = Modifier.padding(start = 64.dp, top = 8.dp),
                )
            }
        }
    }
}
