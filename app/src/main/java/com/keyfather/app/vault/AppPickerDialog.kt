package com.keyfather.app.vault

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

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
            OutlinedTextField(
                value = otherName,
                onValueChange = { otherName = it },
                label = { Text("App name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
            Button(
                onClick = { onChoose(EntryTarget.App(otherName.trim())) },
                enabled = otherName.isNotBlank(),
            ) {
                Text("Use this name")
            }
        } else {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search all apps") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
            LazyVerticalGrid(columns = GridCells.Adaptive(68.dp), modifier = Modifier.weight(1f, fill = false)) {
                items(AppCatalog.search(query), key = { it.id }) { app ->
                    AppTile(app.label, onClick = { onChoose(EntryTarget.App(app.label, app.id)) }) {
                        CatalogIcon(app)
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
                        LetterIcon("+")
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
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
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
