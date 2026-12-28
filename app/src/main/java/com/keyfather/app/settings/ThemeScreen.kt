package com.keyfather.app.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import com.architavd.designsystem.theme.ThemeColor
import com.architavd.designsystem.theme.ThemeMode
import com.architavd.designsystem.theme.ThemeSettings
import com.architavd.designsystem.theme.isDark
import com.architavd.designsystem.theme.scheme
import com.architavd.designsystem.ui.GroupRow
import com.architavd.designsystem.ui.RadioRow
import com.architavd.designsystem.ui.RowGroup
import com.architavd.designsystem.ui.RowPosition
import com.architavd.designsystem.ui.SectionTitle
import com.architavd.designsystem.ui.Spacing
import com.architavd.designsystem.ui.SupportingText
import com.keyfather.app.R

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
        RowGroup(modifier = Modifier.selectableGroup()) {
            ThemeMode.entries.forEachIndexed { index, mode ->
                RadioRow(
                    label = mode.label,
                    selected = mode == settings.mode,
                    onClick = { onChange(settings.copy(mode = mode)) },
                    position = RowPosition.of(index, ThemeMode.entries.size),
                )
            }
        }
        SectionTitle("Colour", modifier = Modifier.padding(top = Spacing.extraLarge))
        GroupRow(RowPosition.ONLY) {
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
        }
        SupportingText(
            "Dynamic uses the colours of your phone's wallpaper.",
            modifier = Modifier.padding(top = Spacing.large),
        )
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
                .padding(vertical = Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(modifier = Modifier.size(64.dp), shape = CircleShape, color = scheme.primaryContainer) {
            Surface(
                modifier = Modifier.padding(Spacing.small),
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
