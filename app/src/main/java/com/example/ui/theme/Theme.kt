package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class LiquidGlassPalette(
    val isDark: Boolean,
    val isOled: Boolean,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassBorderHighlight: Color,
    val glassBorderMid: Color,
    val glassBorderShadow: Color,
    val glassSpecularSheen: Color,
    val shelfWoodTop: Color,
    val shelfWoodFace: Color,
    val shelfWoodEdge: Color,
    val ambientGlow: Color
)

val LocalLiquidGlassPalette = staticCompositionLocalOf {
    LiquidGlassPalette(
        isDark = true,
        isOled = false,
        glassFillTop = Color(0x3DFFFFFF),
        glassFillBottom = Color(0x14FFFFFF),
        glassBorderHighlight = Color(0x99FFFFFF),
        glassBorderMid = Color(0x33FFFFFF),
        glassBorderShadow = Color(0x14000000),
        glassSpecularSheen = Color(0x4DFFFFFF),
        shelfWoodTop = Color(0xFF1F2737),
        shelfWoodFace = Color(0xFF141A26),
        shelfWoodEdge = Color(0xFF0B0F17),
        ambientGlow = Color(0x3338BDF8)
    )
}

private val LightColorScheme = lightColorScheme(
    primary = ElectricCobalt,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = SkyTint,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = MintEmerald,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = CrimsonRose,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF082F49),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = ElectricCobalt,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = MintEmerald,
    onTertiary = Color(0xFF022C22),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = CrimsonRose,
    onError = Color.White
)

private val OledBlackColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF001A29),
    primaryContainer = Color(0xFF0A1D33),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = ElectricCobalt,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF0D111A),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = MintEmerald,
    onTertiary = Color(0xFF001F16),
    background = OledBackground,
    onBackground = OledOnBackground,
    surface = OledSurface,
    onSurface = OledOnBackground,
    surfaceVariant = OledSurfaceVariant,
    onSurfaceVariant = OledOnSurfaceVariant,
    outline = OledOutline,
    error = CrimsonRose,
    onError = Color.White
)

private val LightGlassPalette = LiquidGlassPalette(
    isDark = false,
    isOled = false,
    glassFillTop = Color(0xCCFFFFFF),
    glassFillBottom = Color(0x8CE2E8F0),
    glassBorderHighlight = Color(0xFFFFFFFF),
    glassBorderMid = Color(0x88CBD5E1),
    glassBorderShadow = Color(0x3364748B),
    glassSpecularSheen = Color(0xCCFFFFFF),
    shelfWoodTop = Color(0xFFDCE3EE),
    shelfWoodFace = Color(0xFFC5D0E0),
    shelfWoodEdge = Color(0xFFAAB8CC),
    ambientGlow = Color(0x2E2563EB)
)

private val DarkGlassPalette = LiquidGlassPalette(
    isDark = true,
    isOled = false,
    glassFillTop = Color(0x38FFFFFF),
    glassFillBottom = Color(0x1494A3B8),
    glassBorderHighlight = Color(0x8CFFFFFF),
    glassBorderMid = Color(0x3894A3B8),
    glassBorderShadow = Color(0x55000000),
    glassSpecularSheen = Color(0x47FFFFFF),
    shelfWoodTop = Color(0xFF252E42),
    shelfWoodFace = Color(0xFF171E2C),
    shelfWoodEdge = Color(0xFF0C1018),
    ambientGlow = Color(0x3338BDF8)
)

private val OledGlassPalette = LiquidGlassPalette(
    isDark = true,
    isOled = true,
    glassFillTop = Color(0x28FFFFFF),
    glassFillBottom = Color(0x0DFFFFFF),
    glassBorderHighlight = Color(0x85FFFFFF),
    glassBorderMid = Color(0x3394A3B8),
    glassBorderShadow = Color(0xFF000000),
    glassSpecularSheen = Color(0x3DFFFFFF),
    shelfWoodTop = Color(0xFF141821),
    shelfWoodFace = Color(0xFF0A0C12),
    shelfWoodEdge = Color(0xFF020305),
    ambientGlow = Color(0x2938BDF8)
)

@Composable
fun DiscShelfTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.LIGHT -> LightColorScheme
        AppThemeMode.DARK -> DarkColorScheme
        AppThemeMode.OLED_BLACK -> OledBlackColorScheme
    }

    val glassPalette = when (themeMode) {
        AppThemeMode.LIGHT -> LightGlassPalette
        AppThemeMode.DARK -> DarkGlassPalette
        AppThemeMode.OLED_BLACK -> OledGlassPalette
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(activity.window, view)
            insetsController.isAppearanceLightStatusBars = themeMode == AppThemeMode.LIGHT
            insetsController.isAppearanceLightNavigationBars = themeMode == AppThemeMode.LIGHT
        }
    }

    CompositionLocalProvider(LocalLiquidGlassPalette provides glassPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DiscShelfTypography,
            content = content
        )
    }
}
