package com.keyfather.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The two looks a page can have. Rows and fields take their colours and sizes from it. */
enum class PageStyle(
    internal val rowGap: Dp,
    internal val minRowHeight: Dp,
) {
    /** Light rows on a tinted background, for lists to choose from. Popups look like this too. */
    LIST(rowGap = Spacing.tiny, minRowHeight = 64.dp),

    /** Tinted rows on a plain background, for reading or changing one thing. */
    DETAIL(rowGap = Spacing.extraSmall, minRowHeight = 72.dp),
    ;

    internal fun background(colors: ColorScheme): Color =
        when (this) {
            LIST -> colors.surfaceContainer
            DETAIL -> colors.surface
        }

    /** In dark themes `surfaceContainerLowest` is darker than the background, so it cannot be used here. */
    internal fun row(colors: ColorScheme): Color =
        when (this) {
            LIST -> colors.surfaceBright
            DETAIL -> colors.surfaceContainer
        }

    internal fun outerShape(shapes: Shapes): CornerBasedShape =
        when (this) {
            LIST -> shapes.large
            DETAIL -> shapes.extraLarge
        }
}

internal val LocalPageStyle = staticCompositionLocalOf { PageStyle.DETAIL }

/** The background of a whole screen. It reaches behind the system bars; [modifier] applies to what is on it. */
@Composable
fun AppPage(
    style: PageStyle,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalPageStyle provides style) {
        Surface(modifier = Modifier.fillMaxSize(), color = style.background(MaterialTheme.colorScheme)) {
            Box(modifier = modifier) {
                content()
            }
        }
    }
}
