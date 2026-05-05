package com.policevsthief.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// ─── Brand Colors ─────────────────────────────────────────────────────
val NavyDark      = Color(0xFF0D1B2A)
val NavyMid       = Color(0xFF1B2A3C)
val CyanAccent    = Color(0xFF00D4FF)
val CyanLight     = Color(0xFF80EAFF)
val OrangeAccent  = Color(0xFFFF6B35)
val OrangeLight   = Color(0xFFFFAA80)
val GreenGoal     = Color(0xFF00E676)
val YellowWarn    = Color(0xFFFFEB3B)
val RedDanger     = Color(0xFFFF1744)
val SurfaceDark   = Color(0xFF162030)
val SurfaceLight  = Color(0xFFF0F4F8)
val OnSurfaceDark = Color(0xFFE8F4F8)

// ─── Color Schemes ─────────────────────────────────────────────────────
private val DarkColors = darkColorScheme(
    primary     = CyanAccent,
    onPrimary   = NavyDark,
    secondary   = OrangeAccent,
    onSecondary = Color.White,
    background  = NavyDark,
    onBackground= OnSurfaceDark,
    surface     = SurfaceDark,
    onSurface   = OnSurfaceDark,
    error       = RedDanger,
)

private val LightColors = lightColorScheme(
    primary     = Color(0xFF006494),
    onPrimary   = Color.White,
    secondary   = OrangeAccent,
    onSecondary = Color.White,
    background  = SurfaceLight,
    onBackground= NavyDark,
    surface     = Color.White,
    onSurface   = NavyDark,
    error       = RedDanger,
)

// ─── Typography (inlined — no Typography.kt file) ──────────────────────
private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontWeight    = FontWeight.Black,
        fontSize      = 32.sp,
        letterSpacing = (-1).sp
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize   = 24.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize   = 18.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize   = 16.sp,
    ),
    labelLarge = TextStyle(
        fontWeight    = FontWeight.Medium,
        fontSize      = 14.sp,
        letterSpacing = 0.5.sp
    ),
)

// ─── Theme ─────────────────────────────────────────────────────────────
@Composable
fun PoliceVsThiefTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColors
        else      -> LightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = AppTypography,
        content     = content
    )
}
