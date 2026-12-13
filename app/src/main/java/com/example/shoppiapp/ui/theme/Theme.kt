package com.example.shoppiapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ChristmasColorScheme = lightColorScheme(
    primary = ChristmasGreen,
    onPrimary = SnowWhite,
    primaryContainer = HolidayYellow,
    onPrimaryContainer = DarkCocoa,
    secondary = DeepRed,
    onSecondary = SnowWhite,
    secondaryContainer = HolidayYellow,
    onSecondaryContainer = DarkCocoa,
    tertiary = WarmGold,
    onTertiary = SnowWhite,
    tertiaryContainer = HolidayYellow,
    onTertiaryContainer = DarkCocoa,
    background = SnowWhite,
    onBackground = DarkCocoa,
    surface = SnowWhite,
    onSurface = DarkCocoa,
    surfaceVariant = HolidayYellow,
    onSurfaceVariant = DarkCocoa,
    surfaceTint = SnowWhite,
    surfaceContainerLowest = SnowWhite,
    surfaceContainerLow = SnowWhite,
    surfaceContainer = SnowWhite,
    surfaceContainerHigh = SnowWhite,
    surfaceContainerHighest = SnowWhite,
    outline = WarmGold,
    outlineVariant = WarmGold,
    error = AccentRed,
    onError = SnowWhite,
    errorContainer = HolidayYellow,
    onErrorContainer = DeepRed,
    scrim = DarkCocoa
)

@Composable
fun ShoppiappTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ChristmasColorScheme,
        typography = Typography,
        content = content
    )
}
