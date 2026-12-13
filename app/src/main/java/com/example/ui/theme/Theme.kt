package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val GeliYorDarkColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = DeepPurple,
    primaryContainer = RoyalPurple,
    onPrimaryContainer = WhiteText,
    secondary = SoftPink,
    onSecondary = DeepPurple,
    secondaryContainer = SurfaceCard,
    onSecondaryContainer = WhiteText,
    tertiary = GoldLight,
    onTertiary = DeepPurple,
    background = DarkBackground,
    onBackground = WhiteText,
    surface = SurfaceElevated,
    onSurface = WhiteText,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = MutedLavender,
    outline = GoldBorderSubtle,
    outlineVariant = PurpleGlow,
    error = ErrorRose,
    onError = DeepPurple,
)

private val GeliYorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun GeliYorTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = GeliYorDarkColorScheme,
            typography = GeliYorTypography,
            shapes = GeliYorShapes,
            content = content,
        )
    }
}
