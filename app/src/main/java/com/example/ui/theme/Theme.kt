package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.AccentPalette
import com.example.data.BoardTheme

fun AccentPalette.primaryColor(): Color = when (this) {
    AccentPalette.GREEN -> NeonGreen
    AccentPalette.BLUE -> ElectricBlue
    AccentPalette.PURPLE -> RoyalPurple
    AccentPalette.SLATE -> SlateGray
    AccentPalette.GOLD -> ChampGold
}

fun BoardTheme.colors(): BoardColors = when (this) {
    BoardTheme.CLASSIC -> ClassicBoardColors
    BoardTheme.WOOD -> WoodBoardColors
    BoardTheme.OCEAN -> OceanBoardColors
    BoardTheme.MIDNIGHT -> MidnightBoardColors
    BoardTheme.TOURNAMENT -> TournamentBoardColors
}

@Composable
fun LarpChessTheme(
    darkTheme: Boolean = true,
    accent: AccentPalette = AccentPalette.GREEN,
    content: @Composable () -> Unit
) {
    val primary = accent.primaryColor()
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = if (accent == AccentPalette.GOLD) Color(0xFF161306) else Color(0xFFFFFFFF),
            primaryContainer = primary.copy(alpha = 0.18f),
            onPrimaryContainer = primary,
            secondary = BrilliantTeal,
            onSecondary = Color(0xFF041C19),
            tertiary = ChampGold,
            background = LarpBgDark,
            onBackground = TextPrimaryDark,
            surface = LarpCardDark,
            onSurface = TextPrimaryDark,
            surfaceVariant = LarpCardDarkHover,
            onSurfaceVariant = TextSecondaryDark,
            outline = LarpBorderDark,
            outlineVariant = LarpBorderDark.copy(alpha = 0.6f),
            error = BlunderRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.14f),
            onPrimaryContainer = Color(0xFF0E2904),
            secondary = BrilliantTeal,
            onSecondary = Color(0xFF041C19),
            tertiary = ChampGold,
            background = LarpBgLight,
            onBackground = TextPrimaryLight,
            surface = LarpCardLight,
            onSurface = TextPrimaryLight,
            surfaceVariant = Color(0xFFE7EDE7),
            onSurfaceVariant = TextSecondaryLight,
            outline = LarpBorderLight,
            outlineVariant = LarpBorderLight,
            error = BlunderRed,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = LarpTypography,
        content = content
    )
}
