package com.keyfather.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.keyfather.app.R

/** The top of every screen: a back arrow if [onBack] is given, the title, then any [actions]. */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    // The arrow has space around it, so less is needed here for it to line up with the content.
                    start = if (onBack != null) Spacing.extraSmall else Spacing.large,
                    end = Spacing.large,
                    top = Spacing.large,
                ),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            ActionIcon(icon = R.drawable.ic_arrow_back, contentDescription = "Back", onClick = onBack)
        }
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        actions()
    }
}

/** The top of a page about one thing: a back arrow, with a large [icon] and the title underneath. */
@Composable
fun DetailHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        ActionIcon(
            icon = R.drawable.ic_arrow_back,
            contentDescription = "Back",
            onClick = onBack,
            modifier = Modifier.padding(start = Spacing.extraSmall, top = Spacing.large),
        )
        Row(
            modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.extraLarge),
            horizontalArrangement = Arrangement.spacedBy(Spacing.large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon()
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
        }
    }
}
