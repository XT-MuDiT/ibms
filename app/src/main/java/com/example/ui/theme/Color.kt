package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Global Compose-reactive dark mode flag updated by IbmsTheme(darkTheme).
internal var isIbmsDarkTheme by mutableStateOf(false)

// Nova palette, light mode: warm paper + ink green
private val LightCanvasHex = Color(0xFFF5F1E8)
private val LightSurfacePureHex = Color(0xFFFFFFFF)
private val LightSurfaceMutedHex = Color(0xFFEFEADF)
private val LightInkPrimaryHex = Color(0xFF14201A)
private val LightInkSecondaryHex = Color(0xFF3C4A41)
private val LightInkMutedHex = Color(0xFF56655B)
private val LightBorderHex = Color(0xFFDDD6C6)

// Nova palette, dark mode: night green
val DarkCanvas = Color(0xFF0D130F)
val DarkSurface = Color(0xFF151D18)
val DarkSurfaceElevated = Color(0xFF1F2B24)
val DarkBorder = Color(0xFF2A372F)
val DarkTextPrimary = Color(0xFFEDF3EE)
val DarkTextSecondary = Color(0xFF9FB0A5)
val DarkTextMuted = Color(0xFF8A9B90)

// Core Fintech Semantic Tokens
val FintechCanvas: Color get() = if (isIbmsDarkTheme) DarkCanvas else LightCanvasHex
val FintechNavy = Color(0xFF0B120D)
val FintechNavyDeep = Color(0xFF142019)

val FintechIndigo: Color get() = if (isIbmsDarkTheme) Color(0xFFF29B1D) else Color(0xFFB85A0B)
val FintechIndigoVibrant: Color get() = if (isIbmsDarkTheme) Color(0xFFFFB02E) else Color(0xFFD9730D)
val FintechIndigoTint: Color get() = if (isIbmsDarkTheme) Color(0xFF2A1D0A) else Color(0xFFFFF1DF)
val FintechIndigoInk: Color get() = if (isIbmsDarkTheme) Color(0xFFFFE2B8) else Color(0xFF6B3203)

val FintechEmerald: Color get() = if (isIbmsDarkTheme) Color(0xFF46E0A0) else Color(0xFF08794F)
val FintechEmeraldBright = Color(0xFF46E0A0)
val FintechEmeraldTint: Color get() = if (isIbmsDarkTheme) Color(0xFF0E2A20) else Color(0xFFE6F6EE)
val FintechEmeraldInk: Color get() = if (isIbmsDarkTheme) Color(0xFFB4F3D8) else Color(0xFF05583A)

val FintechSlateBorder: Color get() = if (isIbmsDarkTheme) DarkBorder else LightBorderHex
val FintechSlateText: Color get() = if (isIbmsDarkTheme) DarkTextSecondary else LightInkSecondaryHex
val FintechSlateMuted: Color get() = if (isIbmsDarkTheme) DarkTextMuted else LightInkMutedHex

// Architectural Obsidian & Crisp Contrast Brand Tokens
val ObsidianPrimary: Color get() = if (isIbmsDarkTheme) Color(0xFF18221C) else Color(0xFF14201A)
val ObsidianSurface = Color(0xFF151D18)
val ObsidianElevated = Color(0xFF1F2B24)
val ObsidianOnPrimary = Color(0xFFFFFFFF)

val AlabasterBg: Color get() = if (isIbmsDarkTheme) DarkCanvas else LightCanvasHex
val SurfacePure: Color get() = if (isIbmsDarkTheme) DarkSurface else LightSurfacePureHex
val SurfaceMuted: Color get() = if (isIbmsDarkTheme) DarkSurfaceElevated else LightSurfaceMutedHex

val InkPrimary: Color get() = if (isIbmsDarkTheme) DarkTextPrimary else LightInkPrimaryHex
val InkSecondary: Color get() = if (isIbmsDarkTheme) DarkTextSecondary else LightInkSecondaryHex
val InkMutedOnDark = Color(0xFF9FB0A5)

val BorderHairline: Color get() = if (isIbmsDarkTheme) DarkBorder else LightBorderHex
val BorderObsidian = Color(0xFF2A372F)

// Warm Gold & Royal Blue/Purple Editorial Hierarchy
val ChampagneGold: Color get() = if (isIbmsDarkTheme) Color(0xFFFFB02E) else Color(0xFF9A5800)
val GoldContainer: Color get() = if (isIbmsDarkTheme) Color(0xFF291F0D) else Color(0xFFFEF3C7)
val GoldOnContainer: Color get() = if (isIbmsDarkTheme) Color(0xFFFDE68A) else Color(0xFF92400E)

val CobaltPrimary: Color get() = FintechIndigo
val CobaltContainer: Color get() = FintechIndigoTint
val CobaltOnContainer: Color get() = FintechIndigoInk

val CoralSecondary: Color get() = ChampagneGold
val CoralContainer: Color get() = GoldContainer
val CoralOnContainer: Color get() = GoldOnContainer

val VioletTertiary: Color get() = if (isIbmsDarkTheme) Color(0xFFE6C27A) else Color(0xFF6B4F1D)
val VioletContainer: Color get() = if (isIbmsDarkTheme) Color(0xFF2A2314) else Color(0xFFF5EBD6)
val VioletOnContainer: Color get() = if (isIbmsDarkTheme) Color(0xFFFFEBC2) else Color(0xFF5A3A06)

val SkyPositive: Color get() = FintechEmerald
val SkyPositiveBg: Color get() = FintechEmeraldTint

// Semantic Status Alerts
val LossCrimson: Color get() = if (isIbmsDarkTheme) Color(0xFFFF7A6B) else Color(0xFFC2321F)
val LossCrimsonBg: Color get() = if (isIbmsDarkTheme) Color(0xFF2E1612) else Color(0xFFFDEBE8)

val WarningAmber: Color get() = if (isIbmsDarkTheme) Color(0xFFFBBF24) else Color(0xFFD97706)
val WarningAmberBg: Color get() = if (isIbmsDarkTheme) Color(0xFF291F0D) else Color(0xFFFFFBEB)

// High-Contrast Text Tokens on Dark Hero Cards
val SkyBrightOnDark = Color(0xFF46E0A0)
val CrimsonBrightOnDark = Color(0xFFFFA89E)
val AmberBrightOnDark = Color(0xFFFCD34D)
val GoldBrightOnDark = Color(0xFFFBBF24)
val VioletBrightOnDark = Color(0xFFFFD08A)

// Multi-Series Chart Palette
val ChartBlue = Color(0xFF3B82F6)
val ChartEmerald = Color(0xFF10B981)
val ChartSlate = Color(0xFF64748B)
val ChartOrange = Color(0xFFF59E0B)
val ChartTeal = Color(0xFF0EA5E9)
val ChartPurple = Color(0xFF8B5CF6)
val ChartAmber = Color(0xFFF59E0B)
val ChartRose = Color(0xFFE11D48)

// Nova signature accents (names kept for compatibility)
val AuroraPurple: Color get() = if (isIbmsDarkTheme) Color(0xFFD9730D) else Color(0xFFB85A0B)
val AuroraPurpleLight: Color get() = if (isIbmsDarkTheme) Color(0xFFF29B1D) else Color(0xFFD9730D)
val AuroraBlue: Color get() = if (isIbmsDarkTheme) Color(0xFF6FB3D2) else Color(0xFF2B6E8F)
val AuroraCyan: Color get() = if (isIbmsDarkTheme) Color(0xFF4CC9DC) else Color(0xFF0F7C8F)
val AuroraPink: Color get() = if (isIbmsDarkTheme) Color(0xFFF5B83A) else Color(0xFF9A5800)
val AuroraEmerald: Color get() = if (isIbmsDarkTheme) Color(0xFF46E0A0) else Color(0xFF08794F)
val AuroraAmber: Color get() = if (isIbmsDarkTheme) Color(0xFFFFB02E) else Color(0xFFB45309)
val AuroraRose: Color get() = if (isIbmsDarkTheme) Color(0xFFFF7A6B) else Color(0xFFC2321F)

// Warm wash tokens
val GlassBlueWashLight = Color(0x22FFB02E)
val GlassPurpleWashLight = Color(0x2046E0A0)
val GlassWhiteSurfaceLight = Color(0xEFFFFFFF)

// Thermal Paper Receipt Tokens
val ThermalPaperLight = Color(0xFFFFFCF3)
val ThermalPaperBorderLight = Color(0xFFE2DDD1)
val ThermalPaperDark = Color(0xFF111A14)
val ThermalPaperBorderDark = Color(0xFF2A372F)
