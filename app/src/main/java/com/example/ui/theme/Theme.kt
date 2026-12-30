package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val SafariLightColorScheme = lightColorScheme(
    primary = CanopyDeep,
    onPrimary = ParchmentLowest,
    primaryContainer = CanopyMintContainer,
    onPrimaryContainer = CanopyMintOnContainer,
    secondary = SavannahGoldDark,
    onSecondary = Color.White,
    secondaryContainer = GoldLightContainer,
    onSecondaryContainer = GoldLightOnContainer,
    tertiary = TerracottaDeep,
    onTertiary = Color.White,
    tertiaryContainer = ClayLightContainer,
    onTertiaryContainer = ClayLightOnContainer,
    background = ParchmentBg,
    onBackground = ForestInk,
    surface = ParchmentBg,
    onSurface = ForestInk,
    surfaceVariant = ParchmentContainer,
    onSurfaceVariant = MossMuted,
    surfaceContainerLowest = ParchmentLowest,
    surfaceContainerLow = ParchmentLow,
    surfaceContainer = ParchmentContainer,
    surfaceContainerHigh = ParchmentHigh,
    surfaceContainerHighest = ParchmentHighest,
    outline = StoneOutline,
    outlineVariant = SandOutlineVariant
)

private val SafariDarkColorScheme = darkColorScheme(
    primary = CanopyDarkPrimary,
    onPrimary = CanopyDarkOnPrimary,
    primaryContainer = CanopyDarkContainer,
    onPrimaryContainer = CanopyDarkOnContainer,
    secondary = GoldDarkSecondary,
    onSecondary = GoldDarkOnSecondary,
    secondaryContainer = GoldDarkContainer,
    onSecondaryContainer = GoldDarkOnContainer,
    tertiary = ClayDarkTertiary,
    onTertiary = ClayDarkOnTertiary,
    tertiaryContainer = ClayDarkContainer,
    onTertiaryContainer = ClayDarkOnContainer,
    background = JungleNightBg,
    onBackground = IvoryInk,
    surface = JungleNightBg,
    onSurface = IvoryInk,
    surfaceVariant = JungleHigh,
    onSurfaceVariant = SageMuted,
    surfaceContainerLowest = JungleLowest,
    surfaceContainerLow = JungleLow,
    surfaceContainer = JungleContainer,
    surfaceContainerHigh = JungleHigh,
    surfaceContainerHighest = JungleHighest,
    outline = BarkOutline,
    outlineVariant = CanopyOutlineVariant
)

val WildPassShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WildPassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SafariDarkColorScheme else SafariLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WildPassTypography,
        shapes = WildPassShapes,
        content = content
    )
}
