package com.keyfather.app.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/** Whether this mode is dark right now, which for [ThemeMode.SYSTEM] is up to the phone. */
@Composable
fun ThemeMode.isDark(): Boolean =
    when (this) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

fun ThemeColor.scheme(
    context: Context,
    dark: Boolean,
): ColorScheme =
    when (this) {
        ThemeColor.DYNAMIC -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        ThemeColor.PURPLE -> if (dark) darkColorScheme() else lightColorScheme()
        ThemeColor.BLUE -> if (dark) BlueDarkColors else BlueLightColors
        ThemeColor.GREEN -> if (dark) GreenDarkColors else GreenLightColors
        ThemeColor.ORANGE -> if (dark) OrangeDarkColors else OrangeLightColors
        ThemeColor.ROSE -> if (dark) RoseDarkColors else RoseLightColors
    }

@Composable
fun KeyfatherTheme(
    settings: ThemeSettings,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = settings.color.scheme(LocalContext.current, settings.mode.isDark()),
        shapes = AppShapes,
        typography = AppTypography,
        content = content,
    )
}
