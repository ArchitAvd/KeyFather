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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.keyfather.app.R

/** The width and height of every entry icon. */
val EntryIconSize = 48.dp

/** The app's logo from [AppCatalog]. Anything else gets the first letter of its name. */
@Composable
fun EntryIcon(
    target: EntryTarget,
    modifier: Modifier = Modifier,
) {
    val app = AppCatalog.find((target as? EntryTarget.App)?.appId)
    if (app != null) {
        CatalogIcon(app, modifier)
    } else {
        LetterIcon(target.name.take(1).uppercase(), modifier)
    }
}

/** A logo from the catalog. */
@Composable
fun CatalogIcon(
    app: CatalogApp,
    modifier: Modifier = Modifier,
) {
    IconCircle(modifier) {
        Icon(
            painter = painterResource(app.icon),
            // Decorative: the name is always written next to it.
            contentDescription = null,
        )
    }
}

/** A single character, for anything without a logo. */
@Composable
fun LetterIcon(
    letter: String,
    modifier: Modifier = Modifier,
) {
    IconCircle(modifier) {
        Text(letter, style = MaterialTheme.typography.titleLarge)
    }
}

/** A plus sign, for choosing something that is not there yet. */
@Composable
fun AddIcon(modifier: Modifier = Modifier) {
    IconCircle(modifier) {
        // Decorative: whatever it is in says what it adds.
        Icon(painter = painterResource(R.drawable.ic_add), contentDescription = null)
    }
}

/** The two tones every icon uses: a neutral circle, with the theme's text colour on it. */
@Composable
private fun IconCircle(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.size(EntryIconSize),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
