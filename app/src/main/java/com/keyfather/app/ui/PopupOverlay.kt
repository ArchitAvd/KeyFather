package com.keyfather.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * A popup with a title and, unless it has buttons of its own, a Close button. It is drawn inside the app's own window, because a
 * real dialog window would take focus and bring up the privacy cover behind it.
 */
@Composable
fun PopupOverlay(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    hasCloseButton: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f))
                .clickable(interactionSource = null, indication = null, onClickLabel = "Close", onClick = onDismiss)
                .padding(Spacing.extraLarge),
        contentAlignment = Alignment.Center,
    ) {
        // The surface keeps taps inside the popup from reaching the background behind it.
        Surface(
            // Only as tall as its content, up to a limit; a longer list scrolls inside it.
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .semantics { paneTitle = title },
            shape = MaterialTheme.shapes.extraLarge,
            color = PageStyle.LIST.background(MaterialTheme.colorScheme),
        ) {
            Column(modifier = Modifier.padding(Spacing.large)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f).semantics { heading() },
                    )
                    if (hasCloseButton) {
                        TextButton(onClick = onDismiss) {
                            Text("Close")
                        }
                    }
                }
                CompositionLocalProvider(LocalPageStyle provides PageStyle.LIST) {
                    content()
                }
            }
        }
    }
}
