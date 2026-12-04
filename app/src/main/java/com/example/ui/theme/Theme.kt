package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightLedgerColorScheme = lightColorScheme(
    primary = CharcoalPrimary,
    onPrimary = OnCharcoalCream,
    primaryContainer = CharcoalContainer,
    onPrimaryContainer = OnCharcoalContainer,
    secondary = BrassSecondary,
    onSecondary = OnBrass,
    secondaryContainer = BrassContainer,
    onSecondaryContainer = OnBrassContainer,
    tertiary = GraphiteTertiary,
    onTertiary = OnGraphite,
    tertiaryContainer = GraphiteContainer,
    onTertiaryContainer = OnGraphiteContainer,
    background = CreamBackground,
    onBackground = InkBlack,
    surface = PureCreamSurface,
    onSurface = InkBlack,
    surfaceVariant = ParchmentContainer,
    onSurfaceVariant = MutedTaupeInk,
    surfaceContainerLowest = PureCreamSurface,
    surfaceContainerLow = CreamBackground,
    surfaceContainer = ParchmentContainer,
    surfaceContainerHigh = ParchmentContainerHigh,
    outline = HairlineBorder,
    outlineVariant = SubtleHairline,
    error = LedgerAlert,
    onError = OnLedgerAlert,
    errorContainer = LedgerAlertContainer,
    onErrorContainer = OnLedgerAlertContainer,
)

private val DarkLedgerColorScheme = darkColorScheme(
    primary = CreamPrimaryDark,
    onPrimary = OnCreamDark,
    primaryContainer = CreamContainerDark,
    onPrimaryContainer = OnCreamContainerDark,
    secondary = ChampagneSecondaryDark,
    onSecondary = OnChampagneDark,
    secondaryContainer = ChampagneContainerDark,
    onSecondaryContainer = OnChampagneContainerDark,
    tertiary = SlateTertiaryDark,
    onTertiary = OnSlateDark,
    tertiaryContainer = SlateContainerDark,
    onTertiaryContainer = OnSlateContainerDark,
    background = ObsidianBackground,
    onBackground = CreamInkDark,
    surface = CharcoalSurfaceDark,
    onSurface = CreamInkDark,
    surfaceVariant = CharcoalContainerDark,
    onSurfaceVariant = MutedCreamInkDark,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = CharcoalSurfaceDark,
    surfaceContainer = CharcoalContainerDark,
    surfaceContainerHigh = CharcoalContainerHighDark,
    outline = DarkHairlineBorder,
    outlineVariant = DarkSubtleHairline,
)

// Sharp architectural geometry: 0.dp to 2.dp corners across cards, buttons, and inputs
private val SharpLedgerShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(2.dp),
    extraLarge = RoundedCornerShape(2.dp),
)

@Composable
fun ProjectDiaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkLedgerColorScheme else LightLedgerColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = SharpLedgerShapes,
        content = content,
    )
}
