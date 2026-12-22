package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Global Compose-reactive dark mode flag updated by IbmsTheme(darkTheme).
internal var isIbmsDarkTheme by mutableStateOf(false)

/** Read-only view of the current theme for code outside the theme package. */
val isIbmsDarkThemePublic: Boolean get() = isIbmsDarkTheme

// ---------------------------------------------------------------------------------------------
// Palette "Sage x Obsidian". Dark: true black surfaces with ivory ink (premium card look).
// Light: pale sage ivory (#E5E8CE family) with forest-sage signal (#789575 family) and near-black ink. Names are kept from earlier versions so every screen
// picks the new colours up without edits.
// ---------------------------------------------------------------------------------------------

// Light mode
private val LightCanvasHex = Color(0xFFECEEDC)
private val LightSurfacePureHex = Color(0xFFF7F8EE)
private val LightSurfaceMutedHex = Color(0xFFE5E8CE)
private val LightInkPrimaryHex = Color(0xFF14160F)
private val LightInkSecondaryHex = Color(0xFF474C3A)
private val LightInkMutedHex = Color(0xFF6A6F59)
private val LightBorderHex = Color(0xFFD2D6BA)

// Dark mode
val DarkCanvas = Color(0xFF0A0A0A)
val DarkSurface = Color(0xFF141414)
val DarkSurfaceElevated = Color(0xFF1E1E1E)
val DarkBorder = Color(0xFF2A2A2A)
val DarkTextPrimary = Color(0xFFF1F2E8)
val DarkTextSecondary = Color(0xFFA6A99B)
val DarkTextMuted = Color(0xFF80837A)

// Signal colours used by the Neo components directly
/** Bright sun yellow, the face colour of primary buttons in both themes. */
val NeoSun = Color(0xFF9CB894)
/** Sun yellow that is dark enough to be used as text on the light paper background. */
val NeoSunInk = Color(0xFF4C6848)
/** Text colour that sits on top of a sun-yellow face. */
val NeoOnSun = Color(0xFF17130A)
/** Text colour for anything drawn on top of an accent fill (sun, mint, coral...). Ink in dark mode, white in light mode. */
val NeoOnAccent: Color get() = if (isIbmsDarkTheme) NeoOnSun else Color.White
val NeoMint = Color(0xFF7DBE8F)
val NeoCoral = Color(0xFFE08A74)
val NeoViolet = Color(0xFFA8A0CF)
val NeoSky = Color(0xFF8DB1CB)

// Core Fintech Semantic Tokens
val FintechCanvas: Color get() = if (isIbmsDarkTheme) DarkCanvas else LightCanvasHex
val FintechNavy = Color(0xFF0C0C0F)
val FintechNavyDeep = Color(0xFF16161B)

val FintechIndigo: Color get() = if (isIbmsDarkTheme) NeoSun else NeoSunInk
val FintechIndigoVibrant: Color get() = if (isIbmsDarkTheme) Color(0xFFC4D6B9) else Color(0xFF8E6416)
val FintechIndigoTint: Color get() = if (isIbmsDarkTheme) Color(0xFF1A2118) else Color(0xFFE3E9D6)
val FintechIndigoInk: Color get() = if (isIbmsDarkTheme) Color(0xFFD5E3CE) else Color(0xFF2F4330)

val FintechEmerald: Color get() = if (isIbmsDarkTheme) NeoMint else Color(0xFF2E6B42)
val FintechEmeraldBright = Color(0xFF7DBE8F)
val FintechEmeraldTint: Color get() = if (isIbmsDarkTheme) Color(0xFF142017) else Color(0xFFE2EDDF)
val FintechEmeraldInk: Color get() = if (isIbmsDarkTheme) Color(0xFFC9E2C9) else Color(0xFF1F4A2E)

val FintechSlateBorder: Color get() = if (isIbmsDarkTheme) DarkBorder else LightBorderHex
val FintechSlateText: Color get() = if (isIbmsDarkTheme) DarkTextSecondary else LightInkSecondaryHex
val FintechSlateMuted: Color get() = if (isIbmsDarkTheme) DarkTextMuted else LightInkMutedHex

// Obsidian brand tokens (dark buttons and dark cards)
val ObsidianPrimary: Color get() = if (isIbmsDarkTheme) Color(0xFF1E1E1E) else Color(0xFF111114)
val ObsidianSurface = Color(0xFF141414)
val ObsidianElevated = Color(0xFF1E1E1E)
val ObsidianOnPrimary = Color(0xFFFFFFFF)

val AlabasterBg: Color get() = if (isIbmsDarkTheme) DarkCanvas else LightCanvasHex
val SurfacePure: Color get() = if (isIbmsDarkTheme) DarkSurface else LightSurfacePureHex
val SurfaceMuted: Color get() = if (isIbmsDarkTheme) DarkSurfaceElevated else LightSurfaceMutedHex

val InkPrimary: Color get() = if (isIbmsDarkTheme) DarkTextPrimary else LightInkPrimaryHex
val InkSecondary: Color get() = if (isIbmsDarkTheme) DarkTextSecondary else LightInkSecondaryHex
val InkMutedOnDark = Color(0xFFA6A99B)

val BorderHairline: Color get() = if (isIbmsDarkTheme) DarkBorder else LightBorderHex
val BorderObsidian = Color(0xFF2A2A2A)

// Gold and violet hierarchy
val ChampagneGold: Color get() = if (isIbmsDarkTheme) NeoSun else Color(0xFF4C6848)
val GoldContainer: Color get() = if (isIbmsDarkTheme) Color(0xFF1A2118) else Color(0xFFE3E9D6)
val GoldOnContainer: Color get() = if (isIbmsDarkTheme) Color(0xFFD5E3CE) else Color(0xFF2F4330)

val CobaltPrimary: Color get() = FintechIndigo
val CobaltContainer: Color get() = FintechIndigoTint
val CobaltOnContainer: Color get() = FintechIndigoInk

val CoralSecondary: Color get() = ChampagneGold
val CoralContainer: Color get() = GoldContainer
val CoralOnContainer: Color get() = GoldOnContainer

val VioletTertiary: Color get() = if (isIbmsDarkTheme) NeoViolet else Color(0xFF5B47D6)
val VioletContainer: Color get() = if (isIbmsDarkTheme) Color(0xFF1C1B24) else Color(0xFFE6E4EE)
val VioletOnContainer: Color get() = if (isIbmsDarkTheme) Color(0xFFD4CFEA) else Color(0xFF3E3870)

val SkyPositive: Color get() = FintechEmerald
val SkyPositiveBg: Color get() = FintechEmeraldTint

// Semantic Status Alerts
val LossCrimson: Color get() = if (isIbmsDarkTheme) NeoCoral else Color(0xFFA4442F)
val LossCrimsonBg: Color get() = if (isIbmsDarkTheme) Color(0xFF251713) else Color(0xFFF3E3DC)

val WarningAmber: Color get() = if (isIbmsDarkTheme) Color(0xFFD9A54A) else Color(0xFF8E6416)
val WarningAmberBg: Color get() = if (isIbmsDarkTheme) Color(0xFF1A2118) else Color(0xFFEEF0DC)

// High-Contrast Text Tokens on Dark Hero Cards
val SkyBrightOnDark = Color(0xFF7DBE8F)
val CrimsonBrightOnDark = Color(0xFFE8A796)
val AmberBrightOnDark = Color(0xFFC4D6B9)
val GoldBrightOnDark = Color(0xFF9CB894)
val VioletBrightOnDark = Color(0xFFC8C2E2)

// Multi-Series Chart Palette
val ChartBlue = Color(0xFF8DB1CB)
val ChartEmerald = Color(0xFF7DBE8F)
val ChartSlate = Color(0xFF8A8A99)
val ChartOrange = Color(0xFFD9A54A)
val ChartTeal = Color(0xFF86BDB5)
val ChartPurple = Color(0xFFA8A0CF)
val ChartAmber = Color(0xFF9CB894)
val ChartRose = Color(0xFFD98FA0)

// Accent aliases (names kept for compatibility)
val AuroraPurple: Color get() = FintechIndigo
val AuroraPurpleLight: Color get() = FintechIndigoVibrant
val AuroraBlue: Color get() = if (isIbmsDarkTheme) NeoSky else Color(0xFF36647F)
val AuroraCyan: Color get() = if (isIbmsDarkTheme) Color(0xFF86BDB5) else Color(0xFF3F7A72)
val AuroraPink: Color get() = if (isIbmsDarkTheme) Color(0xFFD98FA0) else Color(0xFF9A4A63)
val AuroraEmerald: Color get() = FintechEmerald
val AuroraAmber: Color get() = if (isIbmsDarkTheme) Color(0xFFD9A54A) else Color(0xFF8E6416)
val AuroraRose: Color get() = LossCrimson

// Soft wash tokens
val GlassBlueWashLight = Color(0x229CB894)
val GlassPurpleWashLight = Color(0x207DBE8F)
val GlassWhiteSurfaceLight = Color(0xEFFFFFFF)

// Thermal Paper Receipt Tokens
val ThermalPaperLight = Color(0xFFFFFCF3)
val ThermalPaperBorderLight = Color(0xFFE2DDD1)
val ThermalPaperDark = Color(0xFF141414)
val ThermalPaperBorderDark = Color(0xFF2A2A2A)

/** Bright signal colours wash out on paper, so on the light theme text uses a deeper shade of the same hue. */
fun neoInk(c: Color): Color = if (isIbmsDarkTheme) c else when (c) {
    NeoMint -> Color(0xFF2E6B42)
    NeoSun -> NeoSunInk
    NeoCoral -> Color(0xFFA4442F)
    NeoViolet -> Color(0xFF554C8E)
    NeoSky -> Color(0xFF36647F)
    else -> c
}
