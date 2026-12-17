package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Global Compose-reactive dark mode flag updated by IbmsTheme(darkTheme).
internal var isIbmsDarkTheme by mutableStateOf(false)

// Crisp White + Translucent Blue/Purple Wash Palette (Light Mode)
private val LightCanvasHex = Color(0xFFF8FAFF)
private val LightSurfacePureHex = Color(0xFFFFFFFF)
private val LightSurfaceMutedHex = Color(0xFFF1F5FF)
private val LightInkPrimaryHex = Color(0xFF0F172A)
private val LightInkSecondaryHex = Color(0xFF334155)
private val LightInkMutedHex = Color(0xFF64748B)
private val LightBorderHex = Color(0xFFDCE4F5)

// Bold Pure Black & Crisp White Palette (Dark Mode)
val DarkCanvas = Color(0xFF000000)
val DarkSurface = Color(0xFF0C0E14)
val DarkSurfaceElevated = Color(0xFF151924)
val DarkBorder = Color(0xFF282E3E)
val DarkTextPrimary = Color(0xFFFFFFFF)
val DarkTextSecondary = Color(0xFFB8C4D8)
val DarkTextMuted = Color(0xFF7D8AA0)

// Core Fintech Semantic Tokens
val FintechCanvas: Color get() = if (isIbmsDarkTheme) DarkCanvas else LightCanvasHex
val FintechNavy = Color(0xFF0B0E17)
val FintechNavyDeep = Color(0xFF13192B)

val FintechIndigo: Color get() = if (isIbmsDarkTheme) Color(0xFF60A5FA) else Color(0xFF2563EB)
val FintechIndigoVibrant: Color get() = if (isIbmsDarkTheme) Color(0xFF93C5FD) else Color(0xFF3B82F6)
val FintechIndigoTint: Color get() = if (isIbmsDarkTheme) Color(0xFF121C30) else Color(0xFFEFF6FF)
val FintechIndigoInk: Color get() = if (isIbmsDarkTheme) Color(0xFFDBEAFE) else Color(0xFF1E3A8A)

val FintechEmerald: Color get() = if (isIbmsDarkTheme) Color(0xFF34D399) else Color(0xFF059669)
val FintechEmeraldBright = Color(0xFF34D399)
val FintechEmeraldTint: Color get() = if (isIbmsDarkTheme) Color(0xFF0E2920) else Color(0xFFECFDF5)
val FintechEmeraldInk: Color get() = if (isIbmsDarkTheme) Color(0xFFA7F3D0) else Color(0xFF065F46)

val FintechSlateBorder: Color get() = if (isIbmsDarkTheme) DarkBorder else LightBorderHex
val FintechSlateText: Color get() = if (isIbmsDarkTheme) DarkTextSecondary else LightInkSecondaryHex
val FintechSlateMuted: Color get() = if (isIbmsDarkTheme) DarkTextMuted else LightInkMutedHex

// Architectural Obsidian & Crisp Contrast Brand Tokens
val ObsidianPrimary: Color get() = if (isIbmsDarkTheme) Color(0xFF161B26) else Color(0xFF0F172A)
val ObsidianSurface = Color(0xFF0C0E14)
val ObsidianElevated = Color(0xFF171C28)
val ObsidianOnPrimary = Color(0xFFFFFFFF)

val AlabasterBg: Color get() = if (isIbmsDarkTheme) DarkCanvas else LightCanvasHex
val SurfacePure: Color get() = if (isIbmsDarkTheme) DarkSurface else LightSurfacePureHex
val SurfaceMuted: Color get() = if (isIbmsDarkTheme) DarkSurfaceElevated else LightSurfaceMutedHex

val InkPrimary: Color get() = if (isIbmsDarkTheme) DarkTextPrimary else LightInkPrimaryHex
val InkSecondary: Color get() = if (isIbmsDarkTheme) DarkTextSecondary else LightInkSecondaryHex
val InkMutedOnDark = Color(0xFFB8C4D8)

val BorderHairline: Color get() = if (isIbmsDarkTheme) DarkBorder else LightBorderHex
val BorderObsidian = Color(0xFF282E3E)

// Warm Gold & Royal Blue/Purple Editorial Hierarchy
val ChampagneGold: Color get() = if (isIbmsDarkTheme) Color(0xFFFBBF24) else Color(0xFFB45309)
val GoldContainer: Color get() = if (isIbmsDarkTheme) Color(0xFF291F0D) else Color(0xFFFEF3C7)
val GoldOnContainer: Color get() = if (isIbmsDarkTheme) Color(0xFFFDE68A) else Color(0xFF92400E)

val CobaltPrimary: Color get() = FintechIndigo
val CobaltContainer: Color get() = FintechIndigoTint
val CobaltOnContainer: Color get() = FintechIndigoInk

val CoralSecondary: Color get() = ChampagneGold
val CoralContainer: Color get() = GoldContainer
val CoralOnContainer: Color get() = GoldOnContainer

val VioletTertiary: Color get() = if (isIbmsDarkTheme) Color(0xFFA78BFA) else Color(0xFF7C3AED)
val VioletContainer: Color get() = if (isIbmsDarkTheme) Color(0xFF1E1633) else Color(0xFFF3E8FF)
val VioletOnContainer: Color get() = if (isIbmsDarkTheme) Color(0xFFEDE9FE) else Color(0xFF5B21B6)

val SkyPositive: Color get() = FintechEmerald
val SkyPositiveBg: Color get() = FintechEmeraldTint

// Semantic Status Alerts
val LossCrimson: Color get() = if (isIbmsDarkTheme) Color(0xFFFB7185) else Color(0xFFDC2626)
val LossCrimsonBg: Color get() = if (isIbmsDarkTheme) Color(0xFF2E1219) else Color(0xFFFEF2F2)

val WarningAmber: Color get() = if (isIbmsDarkTheme) Color(0xFFFBBF24) else Color(0xFFD97706)
val WarningAmberBg: Color get() = if (isIbmsDarkTheme) Color(0xFF291F0D) else Color(0xFFFFFBEB)

// High-Contrast Text Tokens on Dark Hero Cards
val SkyBrightOnDark = Color(0xFF34D399)
val CrimsonBrightOnDark = Color(0xFFFDA4AF)
val AmberBrightOnDark = Color(0xFFFCD34D)
val GoldBrightOnDark = Color(0xFFFBBF24)
val VioletBrightOnDark = Color(0xFFC4B5FD)

// Multi-Series Chart Palette
val ChartBlue = Color(0xFF3B82F6)
val ChartEmerald = Color(0xFF10B981)
val ChartSlate = Color(0xFF64748B)
val ChartOrange = Color(0xFFF59E0B)
val ChartTeal = Color(0xFF0EA5E9)
val ChartPurple = Color(0xFF8B5CF6)
val ChartAmber = Color(0xFFF59E0B)
val ChartRose = Color(0xFFE11D48)

// Translucent Blue + Purple Signature Accents
val AuroraPurple: Color get() = if (isIbmsDarkTheme) Color(0xFF8B5CF6) else Color(0xFF6D28D9)
val AuroraPurpleLight: Color get() = if (isIbmsDarkTheme) Color(0xFFA78BFA) else Color(0xFF8B5CF6)
val AuroraBlue: Color get() = if (isIbmsDarkTheme) Color(0xFF60A5FA) else Color(0xFF2563EB)
val AuroraCyan: Color get() = if (isIbmsDarkTheme) Color(0xFF38BDF8) else Color(0xFF0284C7)
val AuroraPink: Color get() = if (isIbmsDarkTheme) Color(0xFFC084FC) else Color(0xFF9333EA)
val AuroraEmerald: Color get() = if (isIbmsDarkTheme) Color(0xFF34D399) else Color(0xFF059669)
val AuroraAmber: Color get() = if (isIbmsDarkTheme) Color(0xFFFBBF24) else Color(0xFFD97706)
val AuroraRose: Color get() = if (isIbmsDarkTheme) Color(0xFFFB7185) else Color(0xFFDC2626)

// Light Translucent Blue & Purple Gradient Wash Tokens
val GlassBlueWashLight = Color(0x2260A5FA)
val GlassPurpleWashLight = Color(0x208B5CF6)
val GlassWhiteSurfaceLight = Color(0xEFFFFFFF)

// Thermal Paper Receipt Tokens
val ThermalPaperLight = Color(0xFFFFFDF8)
val ThermalPaperBorderLight = Color(0xFFE2DDD1)
val ThermalPaperDark = Color(0xFF0E1118)
val ThermalPaperBorderDark = Color(0xFF282E3E)
