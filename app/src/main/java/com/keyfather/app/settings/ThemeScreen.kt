package com.keyfather.app.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.keyfather.app.R
import com.keyfather.app.theme.ThemeColor
import com.keyfather.app.theme.ThemeMode
import com.keyfather.app.theme.ThemeSettings
import com.keyfather.app.theme.isDark
import com.keyfather.app.theme.scheme

private const val SWATCHES_PER_ROW = 3

/** Light or dark, and the colour theme. A tap applies at once. */
@Composable
fun ThemeScreen(
    settings: ThemeSettings,
    onChange: (ThemeSettings) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = settings.mode.isDark()
    SettingsPage(title = "App theme", onBack = onBack, modifier = modifier) {
        SectionTitle("Mode")
        Column(modifier = Modifier.selectableGroup()) {
            ThemeMode.entries.forEach { mode ->
                ModeRow(
                    mode = mode,
                    selected = mode == settings.mode,
                    onClick = { onChange(settings.copy(mode = mode)) },
                )
            }
        }
        SectionTitle("Colour", modifier = Modifier.padding(top = 24.dp))
        Column(modifier = Modifier.selectableGroup()) {
            ThemeColor.entries.chunked(SWATCHES_PER_ROW).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { color ->
                        ColorSwatch(
                            color = color,
                            dark = dark,
                            selected = color == settings.color,
                            onClick = { onChange(settings.copy(color = color)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        Text(
            "Dynamic uses the colours of your phone's wallpaper.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(bottom = 8.dp).semantics { heading() },
    )
}

@Composable
private fun ModeRow(
    mode: ThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
                .heightIn(min = 48.dp)
                .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The whole row is the button, so the circle itself takes no taps.
        RadioButton(selected = selected, onClick = null)
        Text(mode.label, style = MaterialTheme.typography.bodyLarge)
    }
}

/** The theme's main colour, ringed by its container colour, with its name underneath. */
@Composable
private fun ColorSwatch(
    color: ThemeColor,
    dark: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = color.scheme(LocalContext.current, dark)
    Column(
        modifier =
            modifier
                .clip(MaterialTheme.shapes.medium)
                .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
                .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(modifier = Modifier.size(64.dp), shape = CircleShape, color = scheme.primaryContainer) {
            Surface(
                modifier = Modifier.padding(8.dp),
                shape = CircleShape,
                color = scheme.primary,
                contentColor = scheme.onPrimary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (selected) {
                        // Decorative: the selection is announced by the swatch itself.
                        Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null)
                    }
                }
            }
        }
        Text(color.label, style = MaterialTheme.typography.labelLarge)
    }
}
