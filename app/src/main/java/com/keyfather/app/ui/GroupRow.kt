package com.keyfather.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role

/** Where a row is in its group, which decides which of its corners are large. */
enum class RowPosition(
    internal val isFirst: Boolean,
    internal val isLast: Boolean,
) {
    ONLY(isFirst = true, isLast = true),
    FIRST(isFirst = true, isLast = false),
    MIDDLE(isFirst = false, isLast = false),
    LAST(isFirst = false, isLast = true),
    ;

    companion object {
        fun of(
            index: Int,
            count: Int,
        ): RowPosition =
            when {
                count == 1 -> ONLY
                index == 0 -> FIRST
                index == count - 1 -> LAST
                else -> MIDDLE
            }
    }
}

/** Holds the [GroupRow]s of one group. In a lazy list, use [groupArrangement] instead. */
@Composable
fun RowGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = groupArrangement(), content = content)
}

/** The thin gap between the rows of a group. */
@Composable
fun groupArrangement(): Arrangement.HorizontalOrVertical = Arrangement.spacedBy(LocalPageStyle.current.rowGap)

/** One row of a group. It can be tapped if [onClick] is given. */
@Composable
fun GroupRow(
    position: RowPosition,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    GroupRow(
        position = position,
        interaction = if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier,
        modifier = modifier,
        content = content,
    )
}

/** A row that reacts to taps in its own way, given as [interaction]. */
@Composable
internal fun GroupRow(
    position: RowPosition,
    interaction: Modifier,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val style = LocalPageStyle.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = position.shape(style),
        color = style.row(MaterialTheme.colorScheme),
    ) {
        Row(
            modifier =
                interaction
                    .fillMaxWidth()
                    .heightIn(min = style.minRowHeight)
                    .padding(horizontal = Spacing.large, vertical = Spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(Spacing.large),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
internal fun RowPosition.shape(style: PageStyle): Shape {
    val outer = style.outerShape(MaterialTheme.shapes)
    val inner = MaterialTheme.shapes.extraSmall
    val top = if (isFirst) outer else inner
    val bottom = if (isLast) outer else inner
    return RoundedCornerShape(
        topStart = top.topStart,
        topEnd = top.topEnd,
        bottomEnd = bottom.bottomEnd,
        bottomStart = bottom.bottomStart,
    )
}
