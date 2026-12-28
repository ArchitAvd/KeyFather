package com.keyfather.app.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.architavd.designsystem.ui.GroupRow
import com.architavd.designsystem.ui.RowGroup
import com.architavd.designsystem.ui.RowPosition
import com.architavd.designsystem.ui.SectionTitle
import com.architavd.designsystem.ui.Spacing
import com.architavd.designsystem.ui.SupportingText
import com.architavd.designsystem.ui.SwitchRow
import com.keyfather.app.vault.CharacterType
import com.keyfather.app.vault.PasswordRules
import kotlin.math.roundToInt

/** What the Generate button on the add form makes. Changes apply at once. */
@Composable
fun GeneratorScreen(
    rules: PasswordRules,
    onChange: (PasswordRules) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lengths = PasswordRules.LENGTHS
    val lengthText = "${rules.length} characters"
    SettingsPage(title = "Password generator", onBack = onBack, modifier = modifier) {
        SectionTitle("Length")
        GroupRow(RowPosition.ONLY) {
            Column {
                Text(lengthText, style = MaterialTheme.typography.bodyLarge)
                Slider(
                    value = rules.length.toFloat(),
                    onValueChange = {
                        val length = it.roundToInt()
                        if (length != rules.length) onChange(rules.copy(length = length))
                    },
                    valueRange = lengths.first.toFloat()..lengths.last.toFloat(),
                    // The stops between the two ends.
                    steps = lengths.last - lengths.first - 1,
                    modifier =
                        Modifier.semantics {
                            contentDescription = "Password length"
                            stateDescription = lengthText
                        },
                )
            }
        }
        SectionTitle("Characters", modifier = Modifier.padding(top = Spacing.extraLarge))
        RowGroup {
            CharacterType.entries.forEachIndexed { index, type ->
                val on = type in rules.types
                SwitchRow(
                    label = type.label,
                    checked = on,
                    onCheckedChange = { checked ->
                        onChange(rules.copy(types = if (checked) rules.types + type else rules.types - type))
                    },
                    position = RowPosition.of(index, CharacterType.entries.size),
                    // The last one has to stay on.
                    enabled = !on || rules.types.size > 1,
                )
            }
        }
        SupportingText(
            "Generated passwords have at least one of each type that is on. Longer passwords with more types are " +
                "harder to guess. Passwords you have already saved do not change.",
            modifier = Modifier.padding(top = Spacing.large),
        )
    }
}
