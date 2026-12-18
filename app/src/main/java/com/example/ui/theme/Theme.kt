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
    canvas = Color(0xFFF5F1E8),
    card = Color(0xFFFFFFFF),
    cardGlass = Color(0xF6FFFFFF),
    cardMuted = Color(0xFFEFEADF),
    border = Color(0xFFDDD6C6),
    textPrimary = Color(0xFF14201A),
    textSecondary = Color(0xFF3C4A41),
    heroStart = Color(0xFF14201A),
    heroMid = Color(0xFF1B2B22),
    heroEnd = Color(0xFF24382C),
    paperBg = ThermalPaperLight,
    paperBorder = ThermalPaperBorderLight,
    navBarBg = Color(0xF8FFFFFF),
    navBarBorder = Color(0xFFDDD6C6),
    accentPurple = Color(0xFFB85A0B),   // Nova primary (deep saffron, white text passes AA)
    accentBlue = Color(0xFF2B6E8F),
    accentPink = Color(0xFF9A5800),
    accentEmerald = Color(0xFF08794F),
    accentAmber = Color(0xFFB45309),
    accentRose = Color(0xFFC2321F),
    accentCyan = Color(0xFF0F7C8F),
    mintInk = Color(0xFF08794F),
    goldAccent = Color(0xFF9A5800),
    gradientStart = Color(0x20FFB02E),
    gradientEnd = Color(0x1E46E0A0)
)

val DarkIbmsPalette = IbmsPalette(
    isDark = true,
    canvas = DarkCanvas,
    card = DarkSurface,
    cardGlass = Color(0xF5151D18),
    cardMuted = DarkSurfaceElevated,
    border = DarkBorder,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    heroStart = Color(0xFF0B120D),
    heroMid = Color(0xFF142019),
    heroEnd = Color(0xFF1B2E22),
    paperBg = ThermalPaperDark,
    paperBorder = ThermalPaperBorderDark,
    navBarBg = Color(0xF7151D18),
    navBarBorder = Color(0xFF2A372F),
    accentPurple = Color(0xFFD9730D),   // Nova primary on dark
    accentBlue = Color(0xFF6FB3D2),
    accentPink = Color(0xFFF5B83A),
    accentEmerald = Color(0xFF46E0A0),
    accentAmber = Color(0xFFFFB02E),
    accentRose = Color(0xFFFF7A6B),
    accentCyan = Color(0xFF4CC9DC),
    mintInk = Color(0xFF46E0A0),
    goldAccent = Color(0xFFFFB02E),
    gradientStart = Color(0x1AFFB02E),
    gradientEnd = Color(0x1A46E0A0)
)

val LocalIbmsPalette = staticCompositionLocalOf { LightIbmsPalette }

private val IbmsShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

/**
 * Nova background: a flat warm-paper (light) or night-green (dark) canvas, cross-faded over 220ms on theme change.
 * The old blue/purple mesh washes were removed on purpose; the function name is kept so no caller changes.
 */
fun Modifier.auroraMeshBackground(isDark: Boolean): Modifier = composed {
    val darkProgress by animateFloatAsState(
        targetValue = if (isDark) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "theme_mesh_progress"
    )
    this.drawBehind {
        drawRect(color = lerp(Color(0xFFF5F1E8), DarkCanvas, darkProgress.coerceIn(0f, 1f)))
    }
}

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
            primary = animatedPalette.accentPurple,
            onPrimary = Color.White,
            primaryContainer = Color(0xFF3A2305),
            onPrimaryContainer = Color(0xFFFFE2B8),
            secondary = animatedPalette.accentBlue,
            onSecondary = Color(0xFF06141C),
            secondaryContainer = Color(0xFF14262E),
            onSecondaryContainer = Color(0xFFD3ECF8),
            tertiary = animatedPalette.accentAmber,
            onTertiary = Color(0xFF281A04),
            tertiaryContainer = Color(0xFF2A2314),
            onTertiaryContainer = Color(0xFFFFEBC2),
            background = animatedPalette.canvas,
            onBackground = animatedPalette.textPrimary,
            surface = animatedPalette.card,
            onSurface = animatedPalette.textPrimary,
            surfaceVariant = animatedPalette.cardMuted,
            onSurfaceVariant = animatedPalette.textSecondary,
            outline = animatedPalette.border,
            outlineVariant = animatedPalette.border,
            error = animatedPalette.accentRose,
            onError = Color(0xFF2A0A06),
            errorContainer = Color(0xFF2E1612),
            onErrorContainer = Color(0xFFFFDAD4)
        )
    } else {
        lightColorScheme(
            primary = animatedPalette.accentPurple,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFE9CC),
            onPrimaryContainer = Color(0xFF5A2A02),
            secondary = animatedPalette.accentBlue,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFD9ECF5),
            onSecondaryContainer = Color(0xFF123A4D),
            tertiary = animatedPalette.accentAmber,
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFFBEBC8),
            onTertiaryContainer = Color(0xFF5A3A06),
            background = animatedPalette.canvas,
            onBackground = animatedPalette.textPrimary,
            surface = animatedPalette.card,
            onSurface = animatedPalette.textPrimary,
            surfaceVariant = animatedPalette.cardMuted,
            onSurfaceVariant = animatedPalette.textSecondary,
            outline = animatedPalette.border,
            outlineVariant = animatedPalette.border,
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
