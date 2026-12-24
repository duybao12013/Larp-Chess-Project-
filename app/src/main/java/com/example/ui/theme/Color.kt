package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core LarpChess Neon Dark Surfaces
val LarpBgDark = Color(0xFF0D110F)
val LarpBgDarkElevated = Color(0xFF141A16)
val LarpCardDark = Color(0xFF181F1B)
val LarpCardDarkHover = Color(0xFF202923)
val LarpBorderDark = Color(0xFF28332C)

// Light Theme Surfaces
val LarpBgLight = Color(0xFFF3F6F2)
val LarpCardLight = Color(0xFFFFFFFF)
val LarpBorderLight = Color(0xFFDCE5DC)

// Neon Brand Accents
val NeonGreen = Color(0xFF62C424)
val NeonGreenBright = Color(0xFF83E63A)
val NeonGreenDark = Color(0xFF3E8C12)
val ElectricBlue = Color(0xFF2E90FA)
val RoyalPurple = Color(0xFF9E77ED)
val SlateGray = Color(0xFF667085)
val ChampGold = Color(0xFFF5B731)

// Move Classification Badges (matching brand icon art)
val BrilliantTeal = Color(0xFF1CC8B4)
val BestGreen = Color(0xFF62C424)
val InaccuracyAmber = Color(0xFFF7B731)
val MistakeOrange = Color(0xFFFB7B2E)
val BlunderRed = Color(0xFFF04438)

// Text Colors
val TextPrimaryDark = Color(0xFFF5F8F5)
val TextSecondaryDark = Color(0xFF9BA89E)
val TextPrimaryLight = Color(0xFF111813)
val TextSecondaryLight = Color(0xFF536358)

// Chess Board Palettes
data class BoardColors(val light: Color, val dark: Color, val highlightLight: Color, val highlightDark: Color)

val ClassicBoardColors = BoardColors(
    light = Color(0xFFEAEED9),
    dark = Color(0xFF6FA844),
    highlightLight = Color(0xFFF5F682),
    highlightDark = Color(0xFFBACA2B)
)
val WoodBoardColors = BoardColors(
    light = Color(0xFFF0D9B5),
    dark = Color(0xFFB58863),
    highlightLight = Color(0xFFF7EC74),
    highlightDark = Color(0xFFD9C04E)
)
val OceanBoardColors = BoardColors(
    light = Color(0xFFDEE9F4),
    dark = Color(0xFF4B7CA8),
    highlightLight = Color(0xFF8AD8FF),
    highlightDark = Color(0xFF3AA6DC)
)
val MidnightBoardColors = BoardColors(
    light = Color(0xFF2B3530),
    dark = Color(0xFF17201B),
    highlightLight = Color(0xFF4B7C31),
    highlightDark = Color(0xFF32571F)
)
val TournamentBoardColors = BoardColors(
    light = Color(0xFFE3F5DF),
    dark = Color(0xFF2E7D4F),
    highlightLight = Color(0xFFA7F585),
    highlightDark = Color(0xFF64B844)
)
