package com.keyfather.app.vault

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.keyfather.app.R
import com.keyfather.app.autofill.hostOf
import com.keyfather.app.theme.brandColors

/** The width and height of an entry icon in a row. */
val EntryIconSize = 36.dp

/** The logo from [AppCatalog], also for the website of an app in it. Anything else gets the first letter of its name. */
@Composable
fun EntryIcon(
    target: EntryTarget,
    modifier: Modifier = Modifier,
    size: Dp = EntryIconSize,
) {
    val app = target.catalogApp()
    when {
        app != null -> CatalogIcon(app, modifier, size)
        else -> LetterIcon(target.name, modifier, size)
    }
}

internal fun EntryTarget.catalogApp(): CatalogApp? =
    when (this) {
        is EntryTarget.App -> AppCatalog.find(appId)
        is EntryTarget.Website -> hostOf(address)?.let(AppCatalog::findByHost)
    }

/** A logo from the catalog, on its brand's colour. */
@Composable
fun CatalogIcon(
    app: CatalogApp,
    modifier: Modifier = Modifier,
    size: Dp = EntryIconSize,
) {
    val colors = brandColors(app.id)
    IconTile(
        color = colors?.background ?: MaterialTheme.colorScheme.primaryContainer,
        contentColor = colors?.logo ?: MaterialTheme.colorScheme.onPrimaryContainer,
        size = size,
        modifier = modifier,
    ) {
        // Decorative: the name is always written next to it.
        Icon(painter = painterResource(app.icon), contentDescription = null, modifier = Modifier.size(size * 0.6f))
    }
}

/** The first letter of [name], for anything without a logo. The same name always gets the same theme colour. */
@Composable
private fun LetterIcon(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = EntryIconSize,
) {
    val colors = MaterialTheme.colorScheme
    val (background, letter) =
        when (name.lowercase().hashCode().mod(3)) {
            0 -> colors.primaryContainer to colors.onPrimaryContainer
            1 -> colors.secondaryContainer to colors.onSecondaryContainer
            else -> colors.tertiaryContainer to colors.onTertiaryContainer
        }
    IconTile(color = background, contentColor = letter, size = size, modifier = modifier) {
        Text(name.take(1).uppercase(), style = MaterialTheme.typography.titleMedium)
    }
}

/** A plus sign, for adding or choosing something that is not there yet. */
@Composable
fun AddIcon(
    modifier: Modifier = Modifier,
    size: Dp = EntryIconSize,
) {
    IconTile(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        size = size,
        shape = CircleShape,
        modifier = modifier,
    ) {
        // Decorative: whatever it is in says what it adds.
        Icon(painter = painterResource(R.drawable.ic_add), contentDescription = null)
    }
}

@Composable
private fun IconTile(
    color: Color,
    contentColor: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.small,
    content: @Composable () -> Unit,
) {
    Surface(modifier = modifier.size(size), shape = shape, color = color, contentColor = contentColor) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
