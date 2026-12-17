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
    canvas = Color(0xFFF8FAFF),
    card = Color(0xFFFFFFFF),
    cardGlass = Color(0xF6FFFFFF),
    cardMuted = Color(0xFFF1F5FF),
    border = Color(0xFFDDE5F7),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF334155),
    heroStart = Color(0xFF0F172A),
    heroMid = Color(0xFF1E2952),
    heroEnd = Color(0xFF311E5E),
    paperBg = ThermalPaperLight,
    paperBorder = ThermalPaperBorderLight,
    navBarBg = Color(0xF8FFFFFF),
    navBarBorder = Color(0xFFD9E3F8),
    accentPurple = Color(0xFF6D28D9),
    accentBlue = Color(0xFF2563EB),
    accentPink = Color(0xFF9333EA),
    accentEmerald = Color(0xFF059669),
    accentAmber = Color(0xFFD97706),
    accentRose = Color(0xFFDC2626),
    accentCyan = Color(0xFF0284C7),
    mintInk = Color(0xFF059669),
    goldAccent = Color(0xFFB45309),
    gradientStart = Color(0x2060A5FA),
    gradientEnd = Color(0x1E8B5CF6)
)

val DarkIbmsPalette = IbmsPalette(
    isDark = true,
    canvas = DarkCanvas,
    card = DarkSurface,
    cardGlass = Color(0xF50E1118),
    cardMuted = DarkSurfaceElevated,
    border = DarkBorder,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    heroStart = Color(0xFF05070B),
    heroMid = Color(0xFF101526),
    heroEnd = Color(0xFF1B1230),
    paperBg = ThermalPaperDark,
    paperBorder = ThermalPaperBorderDark,
    navBarBg = Color(0xF7080A0F),
    navBarBorder = Color(0xFF282E3E),
    accentPurple = Color(0xFF8B5CF6),
    accentBlue = Color(0xFF60A5FA),
    accentPink = Color(0xFFC084FC),
    accentEmerald = Color(0xFF34D399),
    accentAmber = Color(0xFFFBBF24),
    accentRose = Color(0xFFFB7185),
    accentCyan = Color(0xFF38BDF8),
    mintInk = Color(0xFF34D399),
    goldAccent = Color(0xFFFBBF24),
    gradientStart = Color(0x1A60A5FA),
    gradientEnd = Color(0x1A8B5CF6)
)

val LocalIbmsPalette = staticCompositionLocalOf { LightIbmsPalette }

private val IbmsShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

/**
 * Light mode: Crisp White with Light Transparent Blue & Light Transparent Purple gradient washes.
 * Dark mode: Bold Black (#000000) with crisp deep edge gradients and high-contrast Ink.
 * Synchronizes crossfade alpha & base lerp over 220ms for seamless theme transitions.
 */
fun Modifier.auroraMeshBackground(isDark: Boolean): Modifier = composed {
    val darkProgress by animateFloatAsState(
        targetValue = if (isDark) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "theme_mesh_progress"
    )
    this.drawBehind {
        val lightAlpha = (1f - darkProgress).coerceIn(0f, 1f)
        val darkAlpha = darkProgress.coerceIn(0f, 1f)
        val baseColor = lerp(
            Color(0xFFFFFFFF),
            DarkCanvas,
            darkAlpha
        )
        drawRect(color = baseColor)

        if (lightAlpha > 0.01f) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x1F60A5FA).copy(alpha = 0.12f * lightAlpha),
                        Color(0x09FFFFFF).copy(alpha = 0.04f * lightAlpha),
                        Color(0x1C8B5CF6).copy(alpha = 0.11f * lightAlpha)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x2860A5FA).copy(alpha = 0.16f * lightAlpha), Color.Transparent),
                    center = Offset(size.width * 0.14f, size.height * 0.08f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.14f, size.height * 0.08f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x248B5CF6).copy(alpha = 0.14f * lightAlpha), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.24f),
                    radius = size.width * 0.78f
                ),
                radius = size.width * 0.78f,
                center = Offset(size.width * 0.88f, size.height * 0.24f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1A60A5FA).copy(alpha = 0.10f * lightAlpha), Color.Transparent),
                    center = Offset(size.width * 0.24f, size.height * 0.85f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.24f, size.height * 0.85f)
            )
        }
        if (darkAlpha > 0.01f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1760A5FA).copy(alpha = 0.09f * darkAlpha), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.07f),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.15f, size.height * 0.07f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x188B5CF6).copy(alpha = 0.09f * darkAlpha), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.22f),
                    radius = size.width * 0.70f
                ),
                radius = size.width * 0.70f,
                center = Offset(size.width * 0.88f, size.height * 0.22f)
            )
        }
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
            primaryContainer = Color(0xFF1F1638),
            onPrimaryContainer = Color(0xFFEDE9FE),
            secondary = animatedPalette.accentBlue,
            onSecondary = Color(0xFF041329),
            secondaryContainer = Color(0xFF111C33),
            onSecondaryContainer = Color(0xFFDBEAFE),
            tertiary = animatedPalette.accentAmber,
            onTertiary = Color(0xFF281A04),
            tertiaryContainer = Color(0xFF291F0D),
            onTertiaryContainer = Color(0xFFFDE68A),
            background = animatedPalette.canvas,
            onBackground = animatedPalette.textPrimary,
            surface = animatedPalette.card,
            onSurface = animatedPalette.textPrimary,
            surfaceVariant = animatedPalette.cardMuted,
            onSurfaceVariant = animatedPalette.textSecondary,
            outline = animatedPalette.border,
            outlineVariant = animatedPalette.border,
            error = animatedPalette.accentRose,
            onError = Color(0xFF2D0A12),
            errorContainer = Color(0xFF2E1219),
            onErrorContainer = Color(0xFFFDE2E7)
        )
    } else {
        lightColorScheme(
            primary = animatedPalette.accentPurple,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFEDE9FE),
            onPrimaryContainer = Color(0xFF4C1D95),
            secondary = animatedPalette.accentBlue,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFDBEAFE),
            onSecondaryContainer = Color(0xFF1E3A8A),
            tertiary = animatedPalette.accentAmber,
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFFEF3C7),
            onTertiaryContainer = Color(0xFF78350F),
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
            errorContainer = Color(0xFFFEF2F2),
            onErrorContainer = Color(0xFFDC2626)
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
