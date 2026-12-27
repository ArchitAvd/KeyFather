package com.keyfather.app.lock

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.keyfather.app.ui.BrandLayout
import com.keyfather.app.ui.SupportingText

/** Hides the app's content while it doesn't have focus, such as during the swipe to recent apps. */
@Composable
fun PrivacyCover(modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BrandLayout {
            SupportingText("Contents hidden")
        }
    }
}
