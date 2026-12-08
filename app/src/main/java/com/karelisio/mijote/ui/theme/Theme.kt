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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.karelisio.mijote.data.settings.Settings
import com.karelisio.mijote.data.settings.ThemeMode
import com.karelisio.mijote.ui.common.LocalReduceMotion
import com.karelisio.mijote.ui.common.rememberReduceMotion
import com.materialkolor.dynamicColorScheme

/** Brand seed color (Mijote terracotta) and the cream light background. */
val SeedColor = Color(0xFF9A4A1C)
private val LightBackground = Color(0xFFFFF8F4)

/** "#RRGGBB" (the seedColor setting) → color; anything else gives [SeedColor]. */
fun parseSeedColor(hex: String): Color =
    if (Settings.isColor(hex)) Color(0xFF000000 or hex.substring(1).toLong(16)) else SeedColor

/** Scheme generated from [seed]; used when dynamic color is off or unavailable (< Android 12). */
fun seedColorScheme(dark: Boolean, seed: Color = SeedColor): ColorScheme {
    val scheme = dynamicColorScheme(seedColor = seed, isDark = dark)
    return if (dark || seed != SeedColor) scheme else scheme.copy(background = LightBackground, surface = LightBackground)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MijoteTheme(
    themeMode: ThemeMode = ThemeMode.System,
    dynamicColor: Boolean = true,
    seedColor: Color = SeedColor,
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
        else -> remember(dark, seedColor) { seedColorScheme(dark, seedColor) }
    }
    CompositionLocalProvider(LocalReduceMotion provides rememberReduceMotion()) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = MijoteTypography,
            content = content,
        )
    }
}
