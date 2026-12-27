package com.keyfather.app.vault

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.keyfather.app.R

/** The eye button. It shows what tapping will do: an open eye reveals, a crossed one hides. */
@Composable
fun RevealButton(
    revealed: Boolean,
    onToggle: () -> Unit,
) {
    IconButton(onClick = onToggle) {
        Icon(
            painter = painterResource(if (revealed) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
            contentDescription = if (revealed) "Hide password" else "Show password",
        )
    }
}
