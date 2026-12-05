package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CyberDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = CyberBgDeep,
    primaryContainer = NeonGreenContainer,
    onPrimaryContainer = NeonGreen,
    secondary = ElectricBlue,
    onSecondary = CyberBgDeep,
    secondaryContainer = ElectricBlueContainer,
    onSecondaryContainer = ElectricBlue,
    tertiary = CyberPurple,
    onTertiary = CyberBgDeep,
    background = CyberBgDeep,
    onBackground = TextPrimary,
    surface = CyberBgSurface,
    onSurface = TextPrimary,
    surfaceVariant = CyberBgCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = CyberBgSurface,
    surfaceContainer = CyberBgCard,
    surfaceContainerHigh = CyberBgCardElevated,
    outline = CyberBorderSubtle,
    outlineVariant = CyberBorderGlow,
    error = CyberRed,
    onError = TextPrimary,
    errorContainer = CyberRedContainer,
    onErrorContainer = CyberRed
)

private val CyberShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WifiSecurityLabTheme(
    isBengali: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CyberDarkColorScheme,
        typography = buildCyberTypography(isBengali = isBengali),
        shapes = CyberShapes,
        content = content
    )
}
