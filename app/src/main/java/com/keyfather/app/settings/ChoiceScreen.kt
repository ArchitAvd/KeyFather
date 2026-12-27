package com.keyfather.app.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.keyfather.app.ui.RadioRow
import com.keyfather.app.ui.Spacing
import com.keyfather.app.ui.SupportingText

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
        Column(modifier = Modifier.selectableGroup()) {
            choices.forEach { choice ->
                RadioRow(label = label(choice), selected = choice == selected, onClick = { onChoose(choice) })
            }
        }
        SupportingText(help, modifier = Modifier.padding(top = Spacing.small))
    }
}

@Composable
fun LockDelayScreen(
    settings: AppSettings,
    onChange: (AppSettings) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChoiceScreen(
        title = "Lock after leaving",
        choices = LockDelay.entries,
        selected = settings.lockDelay,
        label = LockDelay::label,
        help =
            "Until it locks, your logins stay open in the phone's memory, and anyone holding the unlocked phone can " +
                "see them. Turning the screen off always locks Keyfather.",
        onChoose = { onChange(settings.copy(lockDelay = it)) },
        onBack = onBack,
        modifier = modifier,
    )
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
