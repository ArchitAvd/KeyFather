package com.keyfather.app.vault

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.architavd.designsystem.theme.ThemeSettings
import com.architavd.designsystem.ui.ActionIcon
import com.architavd.designsystem.ui.AppPage
import com.architavd.designsystem.ui.EmptyState
import com.architavd.designsystem.ui.GroupRow
import com.architavd.designsystem.ui.PageStyle
import com.architavd.designsystem.ui.RowPosition
import com.architavd.designsystem.ui.ScreenHeader
import com.architavd.designsystem.ui.Spacing
import com.architavd.designsystem.ui.SupportingText
import com.architavd.designsystem.ui.groupArrangement
import com.keyfather.app.R
import com.keyfather.app.autofill.AutofillSettingsScreen
import com.keyfather.app.backup.BackupViewModel
import com.keyfather.app.backup.ExportScreen
import com.keyfather.app.backup.ImportScreen
import com.keyfather.app.settings.AboutScreen
import com.keyfather.app.settings.AppSettings
import com.keyfather.app.settings.ClipboardScreen
import com.keyfather.app.settings.GeneratorScreen
import com.keyfather.app.settings.SettingsScreen
import com.keyfather.app.settings.ThemeScreen

const val NO_ACCOUNT_ID = "No account ID"

/** Everything behind the lock: the list of logins, their details, the form, the app picker and the settings. */
@Composable
fun VaultScreen(
    viewModel: VaultViewModel,
    backup: BackupViewModel,
    onChooseImportFile: () -> Unit,
    autofillOn: Boolean,
    onAutofillChange: (Boolean) -> Unit,
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    theme: ThemeSettings,
    onThemeChange: (ThemeSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // Kept here so that the list is still in the same place after looking at a login. A new order starts at the top.
    val listState = key(settings.sortOrder) { rememberLazyListState() }
    val leaveBackup = {
        backup.reset()
        viewModel.back()
    }
    BackHandler(enabled = viewModel.page != VaultPage.LIST) {
        if (viewModel.page == VaultPage.EXPORT || viewModel.page == VaultPage.IMPORT) leaveBackup() else viewModel.back()
    }
    when (viewModel.page) {
        VaultPage.LIST -> {
            EntryList(
                entries = viewModel.entries,
                sortOrder = settings.sortOrder,
                listState = listState,
                onSortOrderChange = { onSettingsChange(settings.copy(sortOrder = it)) },
                onOpen = { viewModel.openDetails(it.accounts.first()) },
                onAdd = viewModel::startAdd,
                onOpenSettings = viewModel::openSettings,
                modifier = modifier,
            )
        }

        VaultPage.DETAILS -> {
            viewModel.openGroup?.let { group ->
                LoginDetailsScreen(
                    group = group,
                    deleteFailed = viewModel.deleteFailed,
                    onCopyUsername = { copyUsername(context, it) },
                    onCopyPassword = { copyPassword(context, it, settings.clipboardDelay.millis) },
                    onShare = { shareLogin(context, it) },
                    onEdit = viewModel::startEdit,
                    onDelete = viewModel::delete,
                    onBack = viewModel::back,
                    modifier = modifier,
                )
            }
        }

        // One branch for both, so the form keeps its state while the popup is open.
        VaultPage.ADD, VaultPage.PICK_APP -> {
            AddEntryScreen(
                draft = viewModel.draft,
                isNew = viewModel.editingId == null,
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
                autofillOn = autofillOn,
                onOpenClipboard = viewModel::openClipboard,
                onOpenGenerator = viewModel::openGenerator,
                onOpenAutofill = viewModel::openAutofill,
                onOpenExport = viewModel::openExport,
                onOpenImport = viewModel::openImport,
                onOpenTheme = viewModel::openTheme,
                onOpenAbout = viewModel::openAbout,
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

        VaultPage.AUTOFILL -> {
            AutofillSettingsScreen(
                isOn = autofillOn,
                onChange = onAutofillChange,
                onBack = viewModel::back,
                modifier = modifier,
            )
        }

        VaultPage.EXPORT -> {
            ExportScreen(
                viewModel = backup,
                logins = viewModel.entries,
                onBack = leaveBackup,
                modifier = modifier,
            )
        }

        VaultPage.IMPORT -> {
            ImportScreen(
                viewModel = backup,
                onChooseFile = onChooseImportFile,
                onImport = { backup.startImport(viewModel::addImported) },
                onBack = leaveBackup,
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
    listState: LazyListState,
    onSortOrderChange: (SortOrder) -> Unit,
    onOpen: (EntryGroup) -> Unit,
    onAdd: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = sortGroups(groupByTarget(entries), sortOrder)
    // The row for adding comes first.
    val rowCount = groups.size + 1
    AppPage(PageStyle.LIST, modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = "Your vault",
                actions = {
                    ActionIcon(icon = R.drawable.ic_settings, contentDescription = "Settings", onClick = onOpenSettings)
                },
            )
            SupportingText(
                "Saved on this phone only. Export a backup in Settings.",
                modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.small),
            )
            if (groups.size > 1) {
                SortChips(sortOrder, onSortOrderChange)
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f, fill = entries.isNotEmpty()),
                contentPadding = PaddingValues(horizontal = Spacing.large, vertical = Spacing.small),
                verticalArrangement = groupArrangement(),
            ) {
                item(key = "add") {
                    GroupRow(RowPosition.of(0, rowCount), onClick = onAdd) {
                        AddIcon()
                        Text(
                            "Add password",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                itemsIndexed(groups, key = { _, group -> group.key }) { index, group ->
                    EntryGroupRow(group, RowPosition.of(index + 1, rowCount), onClick = { onOpen(group) })
                }
            }
            if (entries.isEmpty()) {
                EmptyState(
                    title = "Nothing saved yet",
                    hint = "Tap Add password to save your first login.",
                    modifier = Modifier.weight(1f),
                )
            }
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

/** The app or website, and how many accounts it has if there is more than one. */
@Composable
private fun EntryGroupRow(
    group: EntryGroup,
    position: RowPosition,
    onClick: () -> Unit,
) {
    GroupRow(position, onClick = onClick) {
        EntryIcon(group.target)
        Text(group.target.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (group.accounts.size > 1) {
            SupportingText("${group.accounts.size} accounts")
        }
    }
}
