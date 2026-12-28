package com.keyfather.app.ui

import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role

/** One choice out of several. Put the rows in a [RowGroup] with `Modifier.selectableGroup()`. */
@Composable
fun RadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    position: RowPosition,
    modifier: Modifier = Modifier,
) {
    GroupRow(
        position = position,
        interaction = Modifier.selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        modifier = modifier,
    ) {
        // The whole row is the button, so the circle itself takes no taps.
        RadioButton(selected = selected, onClick = null)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
