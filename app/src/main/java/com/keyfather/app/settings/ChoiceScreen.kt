package com.keyfather.app.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.architavd.designsystem.ui.RadioRow
import com.architavd.designsystem.ui.RowGroup
import com.architavd.designsystem.ui.RowPosition
import com.architavd.designsystem.ui.Spacing
import com.architavd.designsystem.ui.SupportingText

/** A settings page with one choice out of several, and [help] underneath. A tap applies at once. */
@Composable
internal fun <T> ChoiceScreen(
    title: String,
    choices: List<T>,
    selected: T,
    label: (T) -> String,
    help: String,
    onChoose: (T) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsPage(title = title, onBack = onBack, modifier = modifier) {
        RowGroup(modifier = Modifier.selectableGroup()) {
            choices.forEachIndexed { index, choice ->
                RadioRow(
                    label = label(choice),
                    selected = choice == selected,
                    onClick = { onChoose(choice) },
                    position = RowPosition.of(index, choices.size),
                )
            }
        }
        SupportingText(help, modifier = Modifier.padding(top = Spacing.large))
    }
}

@Composable
fun ClipboardScreen(
    settings: AppSettings,
    onChange: (AppSettings) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChoiceScreen(
        title = "Clear copied passwords",
        choices = ClipboardDelay.entries,
        selected = settings.clipboardDelay,
        label = ClipboardDelay::label,
        help =
            "Android may clear the clipboard a little later than this. Anything else you copy in the meantime is " +
                "cleared too, because Keyfather cannot see the clipboard while you use another app.",
        onChoose = { onChange(settings.copy(clipboardDelay = it)) },
        onBack = onBack,
        modifier = modifier,
    )
}
