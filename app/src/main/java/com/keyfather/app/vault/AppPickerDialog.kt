package com.keyfather.app.vault

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.architavd.designsystem.ui.AppTextField
import com.architavd.designsystem.ui.MainButton
import com.architavd.designsystem.ui.PopupOverlay
import com.architavd.designsystem.ui.Spacing

private val TileIconSize = 48.dp

/** A popup for choosing the app. */
@Composable
fun AppPickerDialog(
    onChoose: (EntryTarget.App) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var namingOther by rememberSaveable { mutableStateOf(false) }
    var otherName by rememberSaveable { mutableStateOf("") }

    PopupOverlay(title = "Choose app", onDismiss = onDismiss, modifier = modifier) {
        if (namingOther) {
            AppTextField(
                value = otherName,
                onValueChange = { otherName = it },
                label = "App name",
                modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.small),
            )
            MainButton(
                onClick = { onChoose(EntryTarget.App(otherName.trim())) },
                enabled = otherName.isNotBlank(),
            ) {
                Text("Use this name")
            }
        } else {
            AppTextField(
                value = query,
                onValueChange = { query = it },
                label = "Search all apps",
                modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.small),
            )
            LazyVerticalGrid(columns = GridCells.Adaptive(68.dp), modifier = Modifier.weight(1f, fill = false)) {
                items(AppCatalog.search(query), key = { it.id }) { app ->
                    AppTile(app.label, onClick = { onChoose(EntryTarget.App(app.label, app.id)) }) {
                        CatalogIcon(app, size = TileIconSize)
                    }
                }
                // Always last, for apps that are not in the list.
                item {
                    AppTile(
                        "Other",
                        onClick = {
                            otherName = query
                            namingOther = true
                        },
                    ) {
                        AddIcon(size = TileIconSize)
                    }
                }
            }
            Text(
                "Icons: Simple Icons, Font Awesome (CC BY 4.0)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AppTile(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .clip(MaterialTheme.shapes.medium)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = Spacing.small, horizontal = Spacing.extraSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
    ) {
        icon()
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
