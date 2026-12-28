package com.keyfather.app.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.keyfather.app.R

private val GoogleSans =
    FontFamily(
        Font(R.font.google_sans_regular, FontWeight.Normal),
        Font(R.font.google_sans_medium, FontWeight.Medium),
    )

private fun TextStyle.inGoogleSans() = copy(fontFamily = GoogleSans)

/** Material's text sizes in Google Sans. */
val AppTypography =
    Typography().run {
        copy(
            displayLarge = displayLarge.inGoogleSans(),
            displayMedium = displayMedium.inGoogleSans(),
            displaySmall = displaySmall.inGoogleSans(),
            headlineLarge = headlineLarge.inGoogleSans(),
            headlineMedium = headlineMedium.inGoogleSans(),
            headlineSmall = headlineSmall.inGoogleSans(),
            titleLarge = titleLarge.inGoogleSans(),
            titleMedium = titleMedium.inGoogleSans(),
            titleSmall = titleSmall.inGoogleSans(),
            bodyLarge = bodyLarge.inGoogleSans(),
            bodyMedium = bodyMedium.inGoogleSans(),
            bodySmall = bodySmall.inGoogleSans(),
            labelLarge = labelLarge.inGoogleSans(),
            labelMedium = labelMedium.inGoogleSans(),
            labelSmall = labelSmall.inGoogleSans(),
        )
    }
