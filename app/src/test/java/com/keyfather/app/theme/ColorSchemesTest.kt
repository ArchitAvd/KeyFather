package com.keyfather.app.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.keyfather.app.ui.PageStyle
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorSchemesTest {
    private val light =
        mapOf(
            "purple" to lightColorScheme(),
            "blue" to BlueLightColors,
            "green" to GreenLightColors,
            "orange" to OrangeLightColors,
            "rose" to RoseLightColors,
        )
    private val dark =
        mapOf(
            "purple" to darkColorScheme(),
            "blue" to BlueDarkColors,
            "green" to GreenDarkColors,
            "orange" to OrangeDarkColors,
            "rose" to RoseDarkColors,
        )

    @Test
    fun textIsReadableInEveryTheme() {
        for ((name, scheme) in light.entries + dark.entries) {
            val pairs =
                mapOf(
                    "primary" to (scheme.onPrimary to scheme.primary),
                    "primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
                    "tertiaryContainer" to (scheme.onTertiaryContainer to scheme.tertiaryContainer),
                    "delete button" to (scheme.onError to scheme.error),
                    "error on a row" to (scheme.error to scheme.surfaceContainer),
                    "secondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
                    "background" to (scheme.onBackground to scheme.background),
                    "surface" to (scheme.onSurface to scheme.surface),
                    "card and popup" to (scheme.onSurface to scheme.surfaceContainer),
                    "card and popup detail" to (scheme.onSurfaceVariant to scheme.surfaceContainer),
                    "popup button" to (scheme.primary to scheme.surfaceContainer),
                    "list row" to (scheme.onSurface to scheme.surfaceBright),
                    "list row detail" to (scheme.onSurfaceVariant to scheme.surfaceBright),
                    "list row action" to (scheme.primary to scheme.surfaceBright),
                    "supporting text" to (scheme.onSurfaceVariant to scheme.background),
                    "primary text" to (scheme.primary to scheme.background),
                )
            for ((role, colors) in pairs) {
                val ratio = contrast(colors.first, colors.second)
                assertTrue("$name $role: $ratio", ratio >= 4.5f)
            }
        }
    }

    @Test
    fun lightThemesAreLightAndDarkThemesAreDark() {
        light.forEach { (name, scheme) -> assertTrue(name, scheme.background.luminance() > 0.5f) }
        dark.forEach { (name, scheme) -> assertTrue(name, scheme.background.luminance() < 0.1f) }
    }

    @Test
    fun rowsStandOutFromThePage() {
        for ((name, scheme) in light.entries + dark.entries) {
            for (style in PageStyle.entries) {
                assertNotEquals("$name $style", style.background(scheme), style.row(scheme))
            }
        }
        for ((name, scheme) in dark) {
            for (style in PageStyle.entries) {
                assertTrue("$name $style", style.row(scheme).luminance() > style.background(scheme).luminance())
            }
        }
    }

    private fun contrast(
        a: Color,
        b: Color,
    ): Float {
        val (darker, lighter) = listOf(a.luminance(), b.luminance()).sorted()
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
