package com.example.banglagan.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.banglagan.R

/**
 * Hind Siliguri — the same Bengali-first font the web app loads
 * (`@import ... Hind+Siliguri` in globals.css). Bundled locally in res/font
 * (400/500/600/700) so the app renders identically offline.
 */
val HindSiliguri = FontFamily(
    Font(R.font.hind_siliguri_light, FontWeight.Light),
    Font(R.font.hind_siliguri_regular, FontWeight.Normal),
    Font(R.font.hind_siliguri_medium, FontWeight.Medium),
    Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold),
    // Hind Siliguri tops out at Bold (700); map heavier weights to it.
    Font(R.font.hind_siliguri_bold, FontWeight.ExtraBold),
    Font(R.font.hind_siliguri_bold, FontWeight.Black)
)

/** Hind Siliguri has tall ascenders/descenders, so Bengali text needs generous leading. */
private fun hind(
    size: Float,
    lineHeight: Float,
    weight: FontWeight = FontWeight.Normal
) = TextStyle(
    fontFamily = HindSiliguri,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp
)

val Typography = Typography(
    displayLarge = hind(44f, 56f, FontWeight.Bold),
    displayMedium = hind(38f, 50f, FontWeight.Bold),
    displaySmall = hind(34f, 44f, FontWeight.Bold),
    headlineLarge = hind(30f, 40f, FontWeight.Bold),
    headlineMedium = hind(25f, 34f, FontWeight.Bold),
    headlineSmall = hind(21f, 30f, FontWeight.Bold),
    titleLarge = hind(19f, 27f, FontWeight.SemiBold),
    titleMedium = hind(16f, 23f, FontWeight.SemiBold),
    titleSmall = hind(14f, 20f, FontWeight.SemiBold),
    bodyLarge = hind(16f, 26f, FontWeight.Normal),
    bodyMedium = hind(14f, 22f, FontWeight.Normal),
    bodySmall = hind(12.5f, 18f, FontWeight.Normal),
    labelLarge = hind(14f, 20f, FontWeight.SemiBold),
    labelMedium = hind(12f, 16f, FontWeight.Medium),
    labelSmall = hind(11f, 15f, FontWeight.Medium)
)
