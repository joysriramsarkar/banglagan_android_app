package com.example.banglagan.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Brand palette mirrored from the web app (`banglagan/src/app/globals.css`):
 * Deep Teal primary, Golden Yellow accent and Light Beige cards/surfaces.
 */

// -- Web tokens (light) -----------------------------------------------------
val TealPrimary = Color(0xFF007F80)          // hsl(180 100% 25%)  Deep Teal
val TealOnPrimary = Color(0xFFFAFAFA)        // hsl(0 0% 98%)
val TealPrimaryContainer = Color(0xFFCCEAEA) // teal tint (primary/10-20 feel)
val TealOnPrimaryContainer = Color(0xFF004C4C) // hsl(180 100% 15%)

val BeigeCard = Color(0xFFF5F5DB)            // hsl(60 56% 91%)  Light Beige
val BeigeMuted = Color(0xFFF9F9EB)           // hsl(60 56% 95%)
val BeigeBorder = Color(0xFFEEEEC3)          // hsl(60 56% 85%)
val BeigeOnSecondary = Color(0xFF004C4C)     // darker teal text on beige
val BeigeOnCard = Color(0xFF26261A)

val GoldenAccent = Color(0xFFFFD900)         // hsl(51 100% 50%) Golden Yellow
val GoldenOnAccent = Color(0xFF171717)       // hsl(0 0% 9%)
val GoldenContainer = Color(0xFFFCEFB4)
val GoldenOnContainer = Color(0xFF7A5200)

val InkText = Color(0xFF0A0A0A)              // hsl(0 0% 3.9%)
val MutedText = Color(0xFF737373)            // hsl(0 0% 45.1%)

// -- Web tokens (dark) ------------------------------------------------------
val TealPrimaryDark = Color(0xFF00B2B2)      // hsl(180 100% 35%)
val TealOnPrimaryDark = Color(0xFF003A3A)
val TealContainerDark = Color(0xFF004C4C)
val TealOnContainerDark = Color(0xFFBFECEC)

val BeigeSecondaryDark = Color(0xFF38382E)   // hsl(60 10% 20%)
val CardDark = Color(0xFF141414)             // hsl(0 0% 8%)

val GoldenAccentDark = Color(0xFFFFE033)     // hsl(51 100% 60%)
val GoldenContainerDark = Color(0xFF4D3D00)
val GoldenOnContainerDark = Color(0xFFFFE082)

val InkTextDark = Color(0xFFFAFAFA)          // hsl(0 0% 98%)
val MutedTextDark = Color(0xFFA3A3A3)        // hsl(0 0% 63.9%)
val SurfaceVariantDark = Color(0xFF262626)   // hsl(0 0% 14.9%)

// -- Tailwind accents used on web stat/section tiles ------------------------
val BanglaAmber = Color(0xFFF59E0B)
val BanglaAmberText = Color(0xFFD97706)
val BanglaEmerald = Color(0xFF10B981)
val BanglaEmeraldText = Color(0xFF059669)
val BanglaRose = Color(0xFFF43F5E)
val BanglaRoseText = Color(0xFFE11D48)

// Gradient stops for the web hero title (primary -> amber-600 -> rose-600)
val GradientAmber600 = Color(0xFFD97706)
val GradientRose600 = Color(0xFFE11D48)
