package com.keyfather.app.ui

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role

/** Something that can be turned on or off by itself, as a row in a [RowGroup]. */
@Composable
fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    position: RowPosition,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    GroupRow(
        position = position,
        interaction =
            Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        modifier = modifier,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        // The whole row is the button, so the switch itself takes no taps.
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}
