package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Neo typography: Epilogue (headlines and amounts, has the rupee sign) + Manrope (body and labels)
// + Instrument Serif italic (editorial accents, words only: it has no rupee sign).
// Hindi text falls back to the system Devanagari font glyph by glyph.
val NovaDisplayFamily = FontFamily(
    Font(R.font.epilogue_semibold, FontWeight.Normal),
    Font(R.font.epilogue_semibold, FontWeight.Medium),
    Font(R.font.epilogue_semibold, FontWeight.SemiBold),
    Font(R.font.epilogue_bold, FontWeight.Bold),
    Font(R.font.epilogue_extrabold, FontWeight.ExtraBold),
    Font(R.font.epilogue_extrabold, FontWeight.Black)
)

val NovaBodyFamily = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold)
)

/** Editorial accent for greetings and taglines. Do not use for digits or the rupee sign. */
val NeoSerifFamily = FontFamily(
    Font(R.font.instrumentserif_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.instrumentserif_italic, FontWeight.Normal, FontStyle.Italic)
)

// Old names kept so every existing screen picks up the new fonts without edits
val BricolageDisplayFamily = NovaDisplayFamily
val ManropeBodyFamily = NovaBodyFamily

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

// Preserved aliases for downstream compatibility across screens
val SoraFamily = BricolageDisplayFamily
val DmSansFamily = ManropeBodyFamily
val OutfitFamily = BricolageDisplayFamily
val SpaceGroteskFamily = BricolageDisplayFamily
val PlusJakartaSansFamily = ManropeBodyFamily

val CredOverlineStyle = TextStyle(
    fontFamily = ManropeBodyFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 10.5.sp,
    lineHeight = 14.sp,
    letterSpacing = 1.5.sp
)

val CredMonoLargeStyle = TextStyle(
    fontFamily = BricolageDisplayFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    letterSpacing = (-0.5).sp
)

val CredMonoMediumStyle = TextStyle(
    fontFamily = BricolageDisplayFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 15.sp,
    lineHeight = 20.sp
)

/** Big money figures: heroes and totals. */
val NeoAmountHuge = TextStyle(
    fontFamily = BricolageDisplayFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 46.sp,
    lineHeight = 50.sp,
    letterSpacing = (-1.6).sp
)

val NeoAmountLarge = TextStyle(
    fontFamily = BricolageDisplayFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 30.sp,
    lineHeight = 34.sp,
    letterSpacing = (-0.9).sp
)

val NeoAmountMedium = TextStyle(
    fontFamily = BricolageDisplayFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 19.sp,
    lineHeight = 24.sp,
    letterSpacing = (-0.4).sp
)

val NeoSerifTagline = TextStyle(
    fontFamily = NeoSerifFamily,
    fontStyle = FontStyle.Italic,
    fontWeight = FontWeight.Normal,
    fontSize = 20.sp,
    lineHeight = 24.sp
)

val AppTypography = Typography(
    displayMedium = TextStyle(
        fontFamily = BricolageDisplayFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 40.sp,
        lineHeight = 44.sp,
        letterSpacing = (-1.2).sp
    ),
    displaySmall = TextStyle(
        fontFamily = BricolageDisplayFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 37.sp,
        letterSpacing = (-0.9).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = BricolageDisplayFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = BricolageDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontFamily = BricolageDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontFamily = ManropeBodyFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = ManropeBodyFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.5.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = ManropeBodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.5.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = ManropeBodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = ManropeBodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = BricolageDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.15.sp
    ),
    labelMedium = TextStyle(
        fontFamily = ManropeBodyFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.5.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = ManropeBodyFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.3.sp
    )
)
