package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.ui.neo.neoBackdrop

@Immutable
data class IbmsPalette(
    val isDark: Boolean,
    val canvas: Color,
    val card: Color,
    val cardGlass: Color,
    val cardMuted: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val paperBg: Color,
    val paperBorder: Color,
    val navBarBg: Color,
    val navBarBorder: Color,
    val accentPurple: Color,   // Signature Purple / Violet accent
    val accentBlue: Color,     // Translucent Royal Blue
    val accentPink: Color,     // Violet-Orchid Secondary
    val accentEmerald: Color,  // Profit Emerald
    val accentAmber: Color,    // Warm Gold
    val accentRose: Color,     // Coral Alert
    val accentCyan: Color,     // Ice Cyan
    val mintInk: Color = Color(0xFF059669),
    val goldAccent: Color = Color(0xFFF59E0B),
    val gradientStart: Color = Color(0x1E60A5FA),
    val gradientEnd: Color = Color(0x1C8B5CF6)
)

val LightIbmsPalette = IbmsPalette(
    isDark = false,
    canvas = Color(0xFFECEEDC),
    card = Color(0xFFF7F8EE),
    cardGlass = Color(0xF7F7F8EE),
    cardMuted = Color(0xFFE5E8CE),
    border = Color(0xFFD2D6BA),
    textPrimary = Color(0xFF14160F),
    textSecondary = Color(0xFF474C3A),
    heroStart = Color(0xFF171915),
    heroMid = Color(0xFF101210),
    heroEnd = Color(0xFF0A0A0A),
    paperBg = ThermalPaperLight,
    paperBorder = ThermalPaperBorderLight,
    navBarBg = Color(0xF2F7F8EE),
    navBarBorder = Color(0xFFD2D6BA),
    accentPurple = NeoSunInk,
    accentBlue = Color(0xFF36647F),
    accentPink = Color(0xFF9A4A63),
    accentEmerald = Color(0xFF2E6B42),
    accentAmber = Color(0xFF8E6416),
    accentRose = Color(0xFFA4442F),
    accentCyan = Color(0xFF3F7A72),
    mintInk = Color(0xFF2E6B42),
    goldAccent = Color(0xFF4C6848),
    gradientStart = Color(0x249CB894),
    gradientEnd = Color(0x1A7DBE8F)
)

val DarkIbmsPalette = IbmsPalette(
    isDark = true,
    canvas = DarkCanvas,
    card = DarkSurface,
    cardGlass = Color(0xF2141414),
    cardMuted = DarkSurfaceElevated,
    border = DarkBorder,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    heroStart = Color(0xFF171915),
    heroMid = Color(0xFF101210),
    heroEnd = Color(0xFF0A0A0A),
    paperBg = ThermalPaperDark,
    paperBorder = ThermalPaperBorderDark,
    navBarBg = Color(0xEB101013),
    navBarBorder = Color(0xFF2A2A2A),
    accentPurple = NeoSun,
    accentBlue = NeoSky,
    accentPink = Color(0xFFD98FA0),
    accentEmerald = NeoMint,
    accentAmber = Color(0xFFD9A54A),
    accentRose = NeoCoral,
    accentCyan = Color(0xFF86BDB5),
    mintInk = NeoMint,
    goldAccent = NeoSun,
    gradientStart = Color(0x1A9CB894),
    gradientEnd = Color(0x147DBE8F)
)

val LocalIbmsPalette = staticCompositionLocalOf { LightIbmsPalette }

private val IbmsShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

/**
 * App-wide background. Kept under its old name so no caller changes; the look lives in neoBackdrop().
 */
fun Modifier.auroraMeshBackground(isDark: Boolean): Modifier = this.neoBackdrop(isDark)

@Composable
private fun animatedColor(target: Color, label: String): Color {
    val color by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = label
    )
    return color
}

@Composable
fun IbmsTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    isIbmsDarkTheme = darkTheme
    val target = if (darkTheme) DarkIbmsPalette else LightIbmsPalette

    // Animated theme transition across Light (White + Blue/Purple wash) <-> Dark (Bold Black + White)
    val animatedPalette = IbmsPalette(
        isDark = darkTheme,
        canvas = animatedColor(target.canvas, "theme_canvas"),
        card = animatedColor(target.card, "theme_card"),
        cardGlass = animatedColor(target.cardGlass, "theme_cardGlass"),
        cardMuted = animatedColor(target.cardMuted, "theme_cardMuted"),
        border = animatedColor(target.border, "theme_border"),
        textPrimary = animatedColor(target.textPrimary, "theme_textPrimary"),
        textSecondary = animatedColor(target.textSecondary, "theme_textSecondary"),
        heroStart = animatedColor(target.heroStart, "theme_heroStart"),
        heroMid = animatedColor(target.heroMid, "theme_heroMid"),
        heroEnd = animatedColor(target.heroEnd, "theme_heroEnd"),
        paperBg = animatedColor(target.paperBg, "theme_paperBg"),
        paperBorder = animatedColor(target.paperBorder, "theme_paperBorder"),
        navBarBg = animatedColor(target.navBarBg, "theme_navBarBg"),
        navBarBorder = animatedColor(target.navBarBorder, "theme_navBarBorder"),
        accentPurple = animatedColor(target.accentPurple, "theme_accentPurple"),
        accentBlue = animatedColor(target.accentBlue, "theme_accentBlue"),
        accentPink = animatedColor(target.accentPink, "theme_accentPink"),
        accentEmerald = animatedColor(target.accentEmerald, "theme_accentEmerald"),
        accentAmber = animatedColor(target.accentAmber, "theme_accentAmber"),
        accentRose = animatedColor(target.accentRose, "theme_accentRose"),
        accentCyan = animatedColor(target.accentCyan, "theme_accentCyan"),
        mintInk = animatedColor(target.mintInk, "theme_mintInk"),
        goldAccent = animatedColor(target.goldAccent, "theme_goldAccent"),
        gradientStart = animatedColor(target.gradientStart, "theme_gradStart"),
        gradientEnd = animatedColor(target.gradientEnd, "theme_gradEnd")
    )

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = NeoSun,
            onPrimary = NeoOnSun,
            primaryContainer = Color(0xFF1E261C),
            onPrimaryContainer = Color(0xFFD5E3CE),
            secondary = animatedPalette.accentBlue,
            onSecondary = Color(0xFF04141C),
            secondaryContainer = Color(0xFF1E1E1E),
            onSecondaryContainer = animatedPalette.textPrimary,
            tertiary = NeoViolet,
            onTertiary = Color(0xFF14102E),
            tertiaryContainer = Color(0xFF1C1B24),
            onTertiaryContainer = Color(0xFFD4CFEA),
            background = animatedPalette.canvas,
            onBackground = animatedPalette.textPrimary,
            surface = animatedPalette.card,
            onSurface = animatedPalette.textPrimary,
            surfaceVariant = animatedPalette.cardMuted,
            onSurfaceVariant = animatedPalette.textSecondary,
            surfaceTint = Color.Transparent,
            surfaceContainerLowest = animatedPalette.canvas,
            surfaceContainerLow = animatedPalette.card,
            surfaceContainer = animatedPalette.card,
            surfaceContainerHigh = animatedPalette.card,
            surfaceContainerHighest = animatedPalette.cardMuted,
            outline = animatedPalette.border,
            outlineVariant = animatedPalette.border,
            scrim = Color(0xCC000000),
            error = animatedPalette.accentRose,
            onError = Color(0xFF2A0A06),
            errorContainer = Color(0xFF251713),
            onErrorContainer = Color(0xFFFFDAD4)
        )
    } else {
        lightColorScheme(
            primary = NeoSunInk,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFDCE4CC),
            onPrimaryContainer = Color(0xFF1F2E1D),
            secondary = animatedPalette.accentBlue,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE5E8CE),
            onSecondaryContainer = animatedPalette.textPrimary,
            tertiary = Color(0xFF554C8E),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFE6E4EE),
            onTertiaryContainer = Color(0xFF3E3870),
            background = animatedPalette.canvas,
            onBackground = animatedPalette.textPrimary,
            surface = animatedPalette.card,
            onSurface = animatedPalette.textPrimary,
            surfaceVariant = animatedPalette.cardMuted,
            onSurfaceVariant = animatedPalette.textSecondary,
            surfaceTint = Color.Transparent,
            surfaceContainerLowest = Color(0xFFF7F8EE),
            surfaceContainerLow = animatedPalette.card,
            surfaceContainer = animatedPalette.card,
            surfaceContainerHigh = animatedPalette.card,
            surfaceContainerHighest = animatedPalette.cardMuted,
            outline = animatedPalette.border,
            outlineVariant = animatedPalette.border,
            scrim = Color(0x99000000),
            error = animatedPalette.accentRose,
            onError = Color.White,
            errorContainer = Color(0xFFF3E3DC),
            onErrorContainer = Color(0xFF8A1F10)
        )
    }

    CompositionLocalProvider(LocalIbmsPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = IbmsShapes,
            content = content
        )
    }
}
