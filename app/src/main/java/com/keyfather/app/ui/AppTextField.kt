package com.keyfather.app.ui

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentDataType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDataType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation

/**
 * A filled field with a label. It looks like a row of the page, and can be part of a [RowGroup].
 * What is typed is never offered to the phone's autofill service.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    position: RowPosition = RowPosition.ONLY,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val style = LocalPageStyle.current
    val color = style.row(MaterialTheme.colorScheme)
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        shape = position.shape(style),
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = color,
                unfocusedContainerColor = color,
                // The label takes the main colour while typing, so no line is needed.
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
        modifier = modifier.heightIn(min = style.minRowHeight).semantics { notForAutofill() },
    )
}

/** Compose reports typing to autofill by itself, whatever the window says, so each field has to opt out. */
internal fun SemanticsPropertyReceiver.notForAutofill() {
    contentDataType = ContentDataType.None
}
