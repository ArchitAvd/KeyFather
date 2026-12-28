package com.keyfather.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Checks the screens' source code against the design system rules in AGENTS.md. */
class DesignSystemRulesTest {
    // Unit tests run from the app module's folder.
    private val source = File("src/main/java/com/keyfather/app")
    private val screens =
        source.walk().filter { it.extension == "kt" && it.parentFile?.name !in setOf("ui", "theme") }.toList()

    private val rules =
        mapOf(
            "use Spacing for gaps and paddings" to
                Regex("""\b(padding|spacedBy|PaddingValues)\s*\([^()]*\b\d+(\.\d+)?\.dp"""),
            "use GroupRow" to Regex("""\b(Card|OutlinedCard|ElevatedCard)\("""),
            "use AppTextField" to Regex("""\b(OutlinedTextField|TextField)\("""),
            "use MainButton or SecondaryButton" to Regex("""\b(Button|OutlinedButton|ElevatedButton|FilledTonalButton)\("""),
            "use ActionIcon" to Regex("""\bOutlinedIconButton\("""),
            "use the theme's colours" to Regex("""\bColor(\(|\.[A-Z])"""),
            "use the theme's shapes" to Regex("""\bRoundedCornerShape\("""),
            "use the theme's text styles" to Regex("""\bTextStyle\(|\b\d+\.sp\b"""),
        )

    @Test
    fun screensUseTheDesignSystem() {
        assertTrue("No screens found in ${source.absolutePath}", screens.any { it.name == "VaultScreen.kt" })
        val problems =
            screens.flatMap { file ->
                val text = file.readText()
                rules.flatMap { (advice, pattern) ->
                    pattern.findAll(text).map { match ->
                        val line = text.take(match.range.first).count { it == '\n' } + 1
                        "${file.name}:$line: $advice"
                    }
                }
            }
        assertEquals(emptyList<String>(), problems)
    }
}
