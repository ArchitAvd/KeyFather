package com.keyfather.app.vault

import androidx.compose.runtime.Composable
import com.architavd.designsystem.ui.ActionIcon
import com.keyfather.app.R

/** The eye button. It shows what tapping will do: an open eye reveals, a crossed one hides. */
@Composable
fun RevealButton(
    revealed: Boolean,
    onToggle: () -> Unit,
) {
    ActionIcon(
        icon = if (revealed) R.drawable.ic_visibility_off else R.drawable.ic_visibility,
        contentDescription = if (revealed) "Hide password" else "Show password",
        onClick = onToggle,
    )
}
