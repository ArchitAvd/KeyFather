package com.keyfather.app.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.keyfather.app.theme.ThemeSettings
import com.keyfather.app.ui.AppCard
import com.keyfather.app.ui.ScreenHeader
import com.keyfather.app.ui.Spacing
import com.keyfather.app.ui.SupportingText

/** The list of settings. Each one opens its own page. */
@Composable
fun SettingsScreen(
    theme: ThemeSettings,
    onOpenTheme: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsPage(title = "Settings", onBack = onBack, modifier = modifier) {
        AppCard(onClick = onOpenTheme) {
            Text("App theme", style = MaterialTheme.typography.titleMedium)
            SupportingText("${theme.mode.label}, ${theme.color.label}")
        }
    }
}

/** What every settings page shares: a header with a back arrow, above its scrolling content. */
@Composable
internal fun SettingsPage(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(title = title, onBack = onBack)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Spacing.large),
            content = content,
        )
    }
}
