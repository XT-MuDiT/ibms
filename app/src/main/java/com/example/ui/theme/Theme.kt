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
    canvas = Color(0xFFF4F1E9),
    card = Color(0xFFFFFFFF),
    cardGlass = Color(0xF7FFFFFF),
    cardMuted = Color(0xFFEBE7DB),
    border = Color(0xFFD9D4C6),
    textPrimary = Color(0xFF0F0F12),
    textSecondary = Color(0xFF3A3A43),
    heroStart = Color(0xFF1E1B12),
    heroMid = Color(0xFF141310),
    heroEnd = Color(0xFF0B0B0D),
    paperBg = ThermalPaperLight,
    paperBorder = ThermalPaperBorderLight,
    navBarBg = Color(0xF2FFFFFF),
    navBarBorder = Color(0xFFD9D4C6),
    accentPurple = NeoSunInk,
    accentBlue = Color(0xFF0B79B5),
    accentPink = Color(0xFFC2286B),
    accentEmerald = Color(0xFF0A7D52),
    accentAmber = Color(0xFFB36B00),
    accentRose = Color(0xFFC93225),
    accentCyan = Color(0xFF0C8A7E),
    mintInk = Color(0xFF0A7D52),
    goldAccent = Color(0xFF8F5600),
    gradientStart = Color(0x24FFC53D),
    gradientEnd = Color(0x1A3DDC97)
)

val DarkIbmsPalette = IbmsPalette(
    isDark = true,
    canvas = DarkCanvas,
    card = DarkSurface,
    cardGlass = Color(0xF2131316),
    cardMuted = DarkSurfaceElevated,
    border = DarkBorder,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    heroStart = Color(0xFF241E0E),
    heroMid = Color(0xFF16130C),
    heroEnd = Color(0xFF0D0C09),
    paperBg = ThermalPaperDark,
    paperBorder = ThermalPaperBorderDark,
    navBarBg = Color(0xEB101013),
    navBarBorder = Color(0xFF2B2B33),
    accentPurple = NeoSun,
    accentBlue = NeoSky,
    accentPink = Color(0xFFFF7AB6),
    accentEmerald = NeoMint,
    accentAmber = Color(0xFFFFB020),
    accentRose = NeoCoral,
    accentCyan = Color(0xFF4FE3D2),
    mintInk = NeoMint,
    goldAccent = NeoSun,
    gradientStart = Color(0x1AFFC53D),
    gradientEnd = Color(0x143DDC97)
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
            primaryContainer = Color(0xFF3A2C08),
            onPrimaryContainer = Color(0xFFFFE7A8),
            secondary = animatedPalette.accentBlue,
            onSecondary = Color(0xFF04141C),
            secondaryContainer = Color(0xFF1D1D22),
            onSecondaryContainer = animatedPalette.textPrimary,
            tertiary = NeoViolet,
            onTertiary = Color(0xFF14102E),
            tertiaryContainer = Color(0xFF1E1A3F),
            onTertiaryContainer = Color(0xFFDCD6FF),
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
            errorContainer = Color(0xFF2F1512),
            onErrorContainer = Color(0xFFFFDAD4)
        )
    } else {
        lightColorScheme(
            primary = NeoSunInk,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFE9B8),
            onPrimaryContainer = Color(0xFF3F2400),
            secondary = animatedPalette.accentBlue,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFEBE7DB),
            onSecondaryContainer = animatedPalette.textPrimary,
            tertiary = Color(0xFF5B47D6),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFECE8FF),
            onTertiaryContainer = Color(0xFF2E2380),
            background = animatedPalette.canvas,
            onBackground = animatedPalette.textPrimary,
            surface = animatedPalette.card,
            onSurface = animatedPalette.textPrimary,
            surfaceVariant = animatedPalette.cardMuted,
            onSurfaceVariant = animatedPalette.textSecondary,
            surfaceTint = Color.Transparent,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = animatedPalette.card,
            surfaceContainer = animatedPalette.card,
            surfaceContainerHigh = animatedPalette.card,
            surfaceContainerHighest = animatedPalette.cardMuted,
            outline = animatedPalette.border,
            outlineVariant = animatedPalette.border,
            scrim = Color(0x99000000),
            error = animatedPalette.accentRose,
            onError = Color.White,
            errorContainer = Color(0xFFFDEBE8),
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
