package com.keyfather.app.lock

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.keyfather.app.ui.BrandLayout
import com.keyfather.app.ui.SupportingText

/** Shown while locked. The phone's own prompt does the checking, on top of this screen. */
@Composable
fun LockScreen(
    hasScreenLock: Boolean,
    onUnlock: () -> Unit,
    onSetUpScreenLock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BrandLayout(modifier = modifier) {
        if (hasScreenLock) {
            Button(onClick = onUnlock) {
                Text("Unlock")
            }
        } else {
            SupportingText("Set a screen lock on your phone to use Keyfather.", textAlign = TextAlign.Center)
            Button(onClick = onSetUpScreenLock) {
                Text("Open security settings")
            }
        }
    }
}
