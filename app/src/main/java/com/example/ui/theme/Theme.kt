package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

/**
 * Semantic design tokens kept intentionally restrained:
 * neutral surfaces, monochrome primary ink, and one signature terracotta accent.
 */
@Immutable
data class MindLoopPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val accent: Color,
    val accentContainer: Color,
    val primaryButtonBg: Color,
    val primaryButtonFg: Color,
    val slate: Color,
    val slateContainer: Color,
    val correct: Color,
    val correctContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val sand: Color,
    val sandContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

private val DarkPalette = MindLoopPalette(
    isDark = true,
    background = ObsidianBg,
    surface = ObsidianSurface,
    surfaceElevated = ObsidianSurfaceHigh,
    border = ObsidianBorder,
    accent = TerracottaDark,
    accentContainer = TerracottaContainerDark,
    primaryButtonBg = Alabaster,
    primaryButtonFg = ObsidianBg,
    slate = SlateDark,
    slateContainer = SlateContainerDark,
    correct = SageDark,
    correctContainer = SageContainerDark,
    wrong = RoseDark,
    wrongContainer = RoseContainerDark,
    sand = SandDark,
    sandContainer = SandContainerDark,
    textPrimary = Alabaster,
    textSecondary = AshMuted
)

private val LightPalette = MindLoopPalette(
    isDark = false,
    background = PaperBg,
    surface = PaperSurface,
    surfaceElevated = PaperSurfaceHigh,
    border = PaperBorder,
    accent = TerracottaLight,
    accentContainer = TerracottaContainerLight,
    primaryButtonBg = InkPrimary,
    primaryButtonFg = PaperSurface,
    slate = SlateLight,
    slateContainer = SlateContainerLight,
    correct = SageLight,
    correctContainer = SageContainerLight,
    wrong = RoseLight,
    wrongContainer = RoseContainerLight,
    sand = SandLight,
    sandContainer = SandContainerLight,
    textPrimary = InkPrimary,
    textSecondary = InkSecondary
)

val LocalMindLoopPalette = staticCompositionLocalOf { DarkPalette }

val MindLoopColors: MindLoopPalette
    @Composable
    get() = LocalMindLoopPalette.current

private val DarkColorScheme = darkColorScheme(
    primary = Alabaster,
    onPrimary = ObsidianBg,
    primaryContainer = ObsidianSurfaceHigh,
    onPrimaryContainer = Alabaster,
    secondary = TerracottaDark,
    onSecondary = ObsidianBg,
    secondaryContainer = TerracottaContainerDark,
    onSecondaryContainer = TerracottaDark,
    tertiary = SlateDark,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = Alabaster,
    surface = ObsidianSurface,
    onSurface = Alabaster,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = AshMuted,
    outline = ObsidianBorder,
    outlineVariant = ObsidianSurfaceHigh,
    error = RoseDark,
    onError = ObsidianBg,
    errorContainer = RoseContainerDark,
    onErrorContainer = RoseDark
)

private val LightColorScheme = lightColorScheme(
    primary = InkPrimary,
    onPrimary = PaperSurface,
    primaryContainer = PaperSurfaceHigh,
    onPrimaryContainer = InkPrimary,
    secondary = TerracottaLight,
    onSecondary = PaperSurface,
    secondaryContainer = TerracottaContainerLight,
    onSecondaryContainer = TerracottaLight,
    tertiary = SlateLight,
    onTertiary = PaperSurface,
    background = PaperBg,
    onBackground = InkPrimary,
    surface = PaperSurface,
    onSurface = InkPrimary,
    surfaceVariant = PaperSurfaceHigh,
    onSurfaceVariant = InkSecondary,
    outline = PaperBorder,
    outlineVariant = PaperSurfaceHigh,
    error = RoseLight,
    onError = PaperSurface,
    errorContainer = RoseContainerLight,
    onErrorContainer = RoseLight
)

val MindLoopShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun MindLoopTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = if (useDark) DarkPalette else LightPalette
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalMindLoopPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MindLoopShapes,
            content = content
        )
    }
}
