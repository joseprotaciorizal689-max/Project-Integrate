package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val IntegrateDarkColorScheme = darkColorScheme(
    primary = IntegralEmeraldLight,
    onPrimary = Color(0xFF062110),
    primaryContainer = IntegralEmeraldContainerDark,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = EulerBlueLight,
    onSecondary = Color(0xFF0A1D3D),
    secondaryContainer = EulerBlueContainerDark,
    onSecondaryContainer = Color(0xFFBFDBFE),
    tertiary = TangentAmberLight,
    onTertiary = Color(0xFF2B1B04),
    tertiaryContainer = TangentAmberContainerDark,
    onTertiaryContainer = Color(0xFFFDE68A),
    error = SignalCoralLight,
    onError = Color(0xFF310A0C),
    errorContainer = SignalCoralContainerDark,
    onErrorContainer = Color(0xFFFECACA),
    background = ObsidianBg,
    onBackground = ObsidianText,
    surface = ObsidianSurface,
    onSurface = ObsidianText,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ObsidianTextMuted,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF24303D)
)

private val IntegrateLightColorScheme = lightColorScheme(
    primary = IntegralEmeraldDark,
    onPrimary = Color.White,
    primaryContainer = IntegralEmeraldContainerLight,
    onPrimaryContainer = Color(0xFF073B1A),
    secondary = EulerBlueDark,
    onSecondary = Color.White,
    secondaryContainer = EulerBlueContainerLight,
    onSecondaryContainer = Color(0xFF102A6B),
    tertiary = TangentAmberDark,
    onTertiary = Color.White,
    tertiaryContainer = TangentAmberContainerLight,
    onTertiaryContainer = Color(0xFF451A03),
    error = SignalCoralDark,
    onError = Color.White,
    errorContainer = SignalCoralContainerLight,
    onErrorContainer = Color(0xFF7F1D1D),
    background = PaperBg,
    onBackground = PaperText,
    surface = PaperSurface,
    onSurface = PaperText,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = PaperTextMuted,
    surfaceContainerHigh = PaperSurfaceHigh,
    outline = PaperOutline,
    outlineVariant = Color(0xFFDCE2D7)
)

val IntegrateShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

enum class ThemePreference {
    SYSTEM,
    DARK,
    LIGHT
}

@Composable
fun IntegrateTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> IntegrateDarkColorScheme
        else -> IntegrateLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = IntegrateTypography,
        shapes = IntegrateShapes,
        content = content
    )
}
