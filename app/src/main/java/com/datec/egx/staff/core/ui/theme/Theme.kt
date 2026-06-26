package com.datec.egx.staff.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import com.datec.egx.staff.core.ui.components.liquid.LocalLiquidGlassEnabled
import com.datec.egx.staff.core.ui.components.liquid.isLiquidGlassSupported

private val DarkColorScheme = darkColorScheme(
    primary = EGXBlueDark,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    surface = SurfaceDark,
    background = SurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = EGXBlue,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    surface = SurfaceLight,
    background = SurfaceLight
)

@Composable
fun EGXStaffTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Limita la escala de fuente del sistema para que el layout no se
    // rompa en accesibilidad extrema ni se vea diminuto. Mantiene la app
    // consistente entre teléfonos sin perder algo de ajuste accesible.
    val density = LocalDensity.current
    val clampedDensity = Density(
        density = density.density,
        fontScale = density.fontScale.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
    )

    val glassEnabled = isLiquidGlassSupported()

    CompositionLocalProvider(
        LocalDensity provides clampedDensity,
        LocalLiquidGlassEnabled provides glassEnabled
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography
        ) {
            ProvideTextStyle(TextStyle(fontFamily = Inter), content)
        }
    }
}

private const val MIN_FONT_SCALE = 0.85f
private const val MAX_FONT_SCALE = 1.30f
