package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Global Compose-reactive dark mode flag updated by IbmsTheme(darkTheme).
internal var isIbmsDarkTheme by mutableStateOf(false)

// ---------------------------------------------------------------------------------------------
// Neo palette. Dark: near-black with warm ink and a sun-yellow signal colour.
// Light: warm paper with hard black ink. Names are kept from earlier versions so every screen
// picks the new colours up without edits.
// ---------------------------------------------------------------------------------------------

// Light mode
private val LightCanvasHex = Color(0xFFF4F1E9)
private val LightSurfacePureHex = Color(0xFFFFFFFF)
private val LightSurfaceMutedHex = Color(0xFFEBE7DB)
private val LightInkPrimaryHex = Color(0xFF0F0F12)
private val LightInkSecondaryHex = Color(0xFF3A3A43)
private val LightInkMutedHex = Color(0xFF5A5A65)
private val LightBorderHex = Color(0xFFD9D4C6)

// Dark mode
val DarkCanvas = Color(0xFF09090B)
val DarkSurface = Color(0xFF131316)
val DarkSurfaceElevated = Color(0xFF1D1D22)
val DarkBorder = Color(0xFF2B2B33)
val DarkTextPrimary = Color(0xFFF6F4EF)
val DarkTextSecondary = Color(0xFFA8A8B3)
val DarkTextMuted = Color(0xFF878792)

// Signal colours used by the Neo components directly
/** Bright sun yellow, the face colour of primary buttons in both themes. */
val NeoSun = Color(0xFFFFC53D)
/** Sun yellow that is dark enough to be used as text on the light paper background. */
val NeoSunInk = Color(0xFFA35F00)
/** Text colour that sits on top of a sun-yellow face. */
val NeoOnSun = Color(0xFF17130A)
/** Text colour for anything drawn on top of an accent fill (sun, mint, coral...). Ink in dark mode, white in light mode. */
val NeoOnAccent: Color get() = if (isIbmsDarkTheme) NeoOnSun else Color.White
val NeoMint = Color(0xFF3DDC97)
val NeoCoral = Color(0xFFFF6B5E)
val NeoViolet = Color(0xFFA597FF)
val NeoSky = Color(0xFF5CC8FF)

// Core Fintech Semantic Tokens
val FintechCanvas: Color get() = if (isIbmsDarkTheme) DarkCanvas else LightCanvasHex
val FintechNavy = Color(0xFF0C0C0F)
val FintechNavyDeep = Color(0xFF16161B)

val FintechIndigo: Color get() = if (isIbmsDarkTheme) NeoSun else NeoSunInk
val FintechIndigoVibrant: Color get() = if (isIbmsDarkTheme) Color(0xFFFFD36E) else Color(0xFFC27300)
val FintechIndigoTint: Color get() = if (isIbmsDarkTheme) Color(0xFF2B2108) else Color(0xFFFFF0CF)
val FintechIndigoInk: Color get() = if (isIbmsDarkTheme) Color(0xFFFFE7A8) else Color(0xFF5E3600)

val FintechEmerald: Color get() = if (isIbmsDarkTheme) NeoMint else Color(0xFF0A7D52)
val FintechEmeraldBright = Color(0xFF3DDC97)
val FintechEmeraldTint: Color get() = if (isIbmsDarkTheme) Color(0xFF0F2A1F) else Color(0xFFE3F6EC)
val FintechEmeraldInk: Color get() = if (isIbmsDarkTheme) Color(0xFFB5F2D6) else Color(0xFF065238)

val FintechSlateBorder: Color get() = if (isIbmsDarkTheme) DarkBorder else LightBorderHex
val FintechSlateText: Color get() = if (isIbmsDarkTheme) DarkTextSecondary else LightInkSecondaryHex
val FintechSlateMuted: Color get() = if (isIbmsDarkTheme) DarkTextMuted else LightInkMutedHex

// Obsidian brand tokens (dark buttons and dark cards)
val ObsidianPrimary: Color get() = if (isIbmsDarkTheme) Color(0xFF1D1D22) else Color(0xFF111114)
val ObsidianSurface = Color(0xFF131316)
val ObsidianElevated = Color(0xFF1D1D22)
val ObsidianOnPrimary = Color(0xFFFFFFFF)

val AlabasterBg: Color get() = if (isIbmsDarkTheme) DarkCanvas else LightCanvasHex
val SurfacePure: Color get() = if (isIbmsDarkTheme) DarkSurface else LightSurfacePureHex
val SurfaceMuted: Color get() = if (isIbmsDarkTheme) DarkSurfaceElevated else LightSurfaceMutedHex

val InkPrimary: Color get() = if (isIbmsDarkTheme) DarkTextPrimary else LightInkPrimaryHex
val InkSecondary: Color get() = if (isIbmsDarkTheme) DarkTextSecondary else LightInkSecondaryHex
val InkMutedOnDark = Color(0xFFA8A8B3)

val BorderHairline: Color get() = if (isIbmsDarkTheme) DarkBorder else LightBorderHex
val BorderObsidian = Color(0xFF2B2B33)

// Gold and violet hierarchy
val ChampagneGold: Color get() = if (isIbmsDarkTheme) NeoSun else Color(0xFF8F5600)
val GoldContainer: Color get() = if (isIbmsDarkTheme) Color(0xFF2B2108) else Color(0xFFFFF0CF)
val GoldOnContainer: Color get() = if (isIbmsDarkTheme) Color(0xFFFFE7A8) else Color(0xFF5E3600)

val CobaltPrimary: Color get() = FintechIndigo
val CobaltContainer: Color get() = FintechIndigoTint
val CobaltOnContainer: Color get() = FintechIndigoInk

val CoralSecondary: Color get() = ChampagneGold
val CoralContainer: Color get() = GoldContainer
val CoralOnContainer: Color get() = GoldOnContainer

val VioletTertiary: Color get() = if (isIbmsDarkTheme) NeoViolet else Color(0xFF5B47D6)
val VioletContainer: Color get() = if (isIbmsDarkTheme) Color(0xFF1E1A3F) else Color(0xFFECE8FF)
val VioletOnContainer: Color get() = if (isIbmsDarkTheme) Color(0xFFDCD6FF) else Color(0xFF2E2380)

val SkyPositive: Color get() = FintechEmerald
val SkyPositiveBg: Color get() = FintechEmeraldTint

// Semantic Status Alerts
val LossCrimson: Color get() = if (isIbmsDarkTheme) NeoCoral else Color(0xFFC93225)
val LossCrimsonBg: Color get() = if (isIbmsDarkTheme) Color(0xFF2F1512) else Color(0xFFFDEBE8)

val WarningAmber: Color get() = if (isIbmsDarkTheme) Color(0xFFFFB020) else Color(0xFFC27300)
val WarningAmberBg: Color get() = if (isIbmsDarkTheme) Color(0xFF2B2108) else Color(0xFFFFF6E0)

// High-Contrast Text Tokens on Dark Hero Cards
val SkyBrightOnDark = Color(0xFF3DDC97)
val CrimsonBrightOnDark = Color(0xFFFF9C92)
val AmberBrightOnDark = Color(0xFFFFD36E)
val GoldBrightOnDark = Color(0xFFFFC53D)
val VioletBrightOnDark = Color(0xFFC9C0FF)

// Multi-Series Chart Palette
val ChartBlue = Color(0xFF5CA8FF)
val ChartEmerald = Color(0xFF3DDC97)
val ChartSlate = Color(0xFF8A8A99)
val ChartOrange = Color(0xFFFFB020)
val ChartTeal = Color(0xFF4FD1E5)
val ChartPurple = Color(0xFFA597FF)
val ChartAmber = Color(0xFFFFC53D)
val ChartRose = Color(0xFFFF6B8B)

// Accent aliases (names kept for compatibility)
val AuroraPurple: Color get() = FintechIndigo
val AuroraPurpleLight: Color get() = FintechIndigoVibrant
val AuroraBlue: Color get() = if (isIbmsDarkTheme) NeoSky else Color(0xFF0B79B5)
val AuroraCyan: Color get() = if (isIbmsDarkTheme) Color(0xFF4FE3D2) else Color(0xFF0C8A7E)
val AuroraPink: Color get() = if (isIbmsDarkTheme) Color(0xFFFF7AB6) else Color(0xFFC2286B)
val AuroraEmerald: Color get() = FintechEmerald
val AuroraAmber: Color get() = if (isIbmsDarkTheme) Color(0xFFFFB020) else Color(0xFFB36B00)
val AuroraRose: Color get() = LossCrimson

// Soft wash tokens
val GlassBlueWashLight = Color(0x22FFC53D)
val GlassPurpleWashLight = Color(0x203DDC97)
val GlassWhiteSurfaceLight = Color(0xEFFFFFFF)

// Thermal Paper Receipt Tokens
val ThermalPaperLight = Color(0xFFFFFCF3)
val ThermalPaperBorderLight = Color(0xFFE2DDD1)
val ThermalPaperDark = Color(0xFF131316)
val ThermalPaperBorderDark = Color(0xFF2B2B33)

/** Bright signal colours wash out on paper, so on the light theme text uses a deeper shade of the same hue. */
fun neoInk(c: Color): Color = if (isIbmsDarkTheme) c else when (c) {
    NeoMint -> Color(0xFF0B7A4B)
    NeoSun -> NeoSunInk
    NeoCoral -> Color(0xFFC62F22)
    NeoViolet -> Color(0xFF5B4BD6)
    NeoSky -> Color(0xFF0B77B5)
    else -> c
}
