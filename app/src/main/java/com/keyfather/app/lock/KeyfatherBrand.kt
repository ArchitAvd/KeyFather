package com.keyfather.app.lock

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.architavd.designsystem.ui.BrandLayout
import com.keyfather.app.R

/** Keyfather's logo and name, for screens that show nothing private. */
@Composable
fun KeyfatherBrand(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    BrandLayout(
        logo = painterResource(R.drawable.ic_launcher),
        name = stringResource(R.string.app_name),
        modifier = modifier,
        content = content,
    )
}
