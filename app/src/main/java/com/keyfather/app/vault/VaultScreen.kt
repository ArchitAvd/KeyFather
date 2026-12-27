package com.keyfather.app.vault

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.keyfather.app.R
import com.keyfather.app.settings.AboutScreen
import com.keyfather.app.settings.AppSettings
import com.keyfather.app.settings.ClipboardScreen
import com.keyfather.app.settings.GeneratorScreen
import com.keyfather.app.settings.LockDelayScreen
import com.keyfather.app.settings.SettingsScreen
import com.keyfather.app.settings.ThemeScreen
import com.keyfather.app.theme.ThemeSettings
import com.keyfather.app.ui.AppCard
import com.keyfather.app.ui.EmptyState
import com.keyfather.app.ui.OutlinedActionIcon
import com.keyfather.app.ui.ScreenHeader
import com.keyfather.app.ui.Spacing
import com.keyfather.app.ui.SupportingText

const val NO_ACCOUNT_ID = "No account ID"

/** Everything behind the lock: the list of logins, the add form, the app picker and the settings. */
@Composable
fun VaultScreen(
    viewModel: VaultViewModel,
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    theme: ThemeSettings,
    onThemeChange: (ThemeSettings) -> Unit,
    onLock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    BackHandler(enabled = viewModel.page != VaultPage.LIST, onBack = viewModel::back)
    when (viewModel.page) {
        VaultPage.LIST -> {
            EntryList(
                entries = viewModel.entries,
                sortOrder = settings.sortOrder,
                onSortOrderChange = { onSettingsChange(settings.copy(sortOrder = it)) },
                onCopyPassword = { copyPassword(context, it, settings.clipboardDelay.millis) },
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
                passwordRules = settings.passwordRules,
                saveFailed = viewModel.saveFailed,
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
                settings = settings,
                theme = theme,
                onOpenLockDelay = viewModel::openLockDelay,
                onOpenClipboard = viewModel::openClipboard,
                onOpenGenerator = viewModel::openGenerator,
                onOpenTheme = viewModel::openTheme,
                onOpenAbout = viewModel::openAbout,
                onBack = viewModel::back,
                modifier = modifier,
            )
        }

        VaultPage.LOCK_DELAY -> {
            LockDelayScreen(
                settings = settings,
                onChange = onSettingsChange,
                onBack = viewModel::back,
                modifier = modifier,
            )
        }

        VaultPage.CLIPBOARD -> {
            ClipboardScreen(
                settings = settings,
                onChange = onSettingsChange,
                onBack = viewModel::back,
                modifier = modifier,
            )
        }

        VaultPage.GENERATOR -> {
            GeneratorScreen(
                rules = settings.passwordRules,
                onChange = { onSettingsChange(settings.copy(passwordRules = it)) },
                onBack = viewModel::back,
                modifier = modifier,
            )
        }

        VaultPage.ABOUT -> {
            AboutScreen(
                version =
                    remember {
                        context.packageManager
                            .getPackageInfo(context.packageName, 0)
                            .versionName
                            .orEmpty()
                    },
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
    sortOrder: SortOrder,
    onSortOrderChange: (SortOrder) -> Unit,
    onCopyPassword: (String) -> Boolean,
    onAdd: () -> Unit,
    onLock: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Forgotten when the app locks, because this list leaves the screen then.
    var openKey by rememberSaveable { mutableStateOf<String?>(null) }
    val groups = sortGroups(groupByTarget(entries), sortOrder)
    val openGroup = groups.find { it.key == openKey }
    // Screen readers skip the list while the popup covers it.
    val behindPopup = if (openGroup != null) Modifier.clearAndSetSemantics {} else Modifier
    BackHandler(enabled = openGroup != null) { openKey = null }
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = behindPopup.fillMaxSize()) {
            ScreenHeader(
                title = "Your vault",
                actions = {
                    OutlinedButton(onClick = onLock) {
                        Text("Lock")
                    }
                    OutlinedActionIcon(
                        icon = R.drawable.ic_settings,
                        contentDescription = "Settings",
                        onClick = onOpenSettings,
                    )
                },
            )
            SupportingText(
                "Saved on this phone only. There is no backup yet.",
                modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.small),
            )
            if (entries.isEmpty()) {
                EmptyState(title = "Nothing saved yet", hint = "Tap + to add your first password.")
            } else {
                if (groups.size > 1) {
                    SortChips(sortOrder, onSortOrderChange)
                }
                // A new order starts again from the top of the list.
                key(sortOrder) {
                    LazyColumn(
                        contentPadding =
                            PaddingValues(
                                start = Spacing.large,
                                end = Spacing.large,
                                bottom = Spacing.belowFloatingButton,
                            ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
                    ) {
                        items(groups, key = { it.key }) { group ->
                            EntryGroupCard(group, onClick = { openKey = group.key })
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = onAdd,
            modifier =
                behindPopup
                    .align(Alignment.BottomEnd)
                    .padding(Spacing.large),
        ) {
            Icon(painter = painterResource(R.drawable.ic_add), contentDescription = "Add password")
        }
        openGroup?.let { group ->
            AccountsDialog(group, onCopyPassword = onCopyPassword, onDismiss = { openKey = null })
        }
    }
}

/** Chips rather than a menu, whose own window would bring up the privacy cover. */
@Composable
private fun SortChips(
    selected: SortOrder,
    onChange: (SortOrder) -> Unit,
) {
    Row(
        modifier = Modifier.padding(horizontal = Spacing.large),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        SortOrder.entries.forEach { order ->
            FilterChip(selected = order == selected, onClick = { onChange(order) }, label = { Text(order.label) })
        }
    }
}

/** The app or website, with each of its accounts underneath. Tapping it opens the popup. */
@Composable
private fun EntryGroupCard(
    group: EntryGroup,
    onClick: () -> Unit,
) {
    AppCard(onClick = onClick) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.large),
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
                modifier = Modifier.padding(start = EntryIconSize + Spacing.large, top = Spacing.small),
            )
        }
    }
}
