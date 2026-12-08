package com.karelisio.mijote.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.dynamicColorScheme

/** Brand seed color (Mijote terracotta) and the cream light background. */
val SeedColor = Color(0xFF9A4A1C)
private val LightBackground = Color(0xFFFFF8F4)

enum class ThemeMode { System, Light, Dark }

/** Scheme generated from [SeedColor]; used when dynamic color is off or unavailable (< Android 12). */
fun seedColorScheme(dark: Boolean): ColorScheme {
    val scheme = dynamicColorScheme(seedColor = SeedColor, isDark = dark)
    return if (dark) scheme else scheme.copy(background = LightBackground, surface = LightBackground)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MijoteTheme(
    themeMode: ThemeMode = ThemeMode.System,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        else -> remember(dark) { seedColorScheme(dark) }
    }
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = MijoteTypography,
        content = content,
    )
}
