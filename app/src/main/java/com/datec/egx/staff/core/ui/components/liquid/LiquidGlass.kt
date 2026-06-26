package com.datec.egx.staff.core.ui.components.liquid

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

/**
 * Equivalente Android del LiquidGlassConfig de iOS.
 *
 * El liquid glass usa shaders (blur / lens / vibrancy) que solo rinden bien
 * en Android 13+ (API 33, AGSL). En versiones menores — típicamente equipos
 * de gama baja — se usa un fallback sólido más barato, igual que iOS cae a
 * `.ultraThinMaterial` cuando no hay `glassEffect`.
 */
object LiquidGlassConfig {
    /** Pon en false para forzar el fallback (sin liquid glass) en TODAS las vistas. */
    const val ENABLED = true

    /** Glass real requiere shaders AGSL -> Android 13 (API 33). */
    const val MIN_API = Build.VERSION_CODES.TIRAMISU

    // Fallback (sin glass) — mismos valores conceptuales que el iOS material.
    val FallbackMaterial = Color.White.copy(alpha = 0.18f)
    val FallbackStroke = Color.White.copy(alpha = 0.18f)
    val FallbackStrokeInteractive = Color.White.copy(alpha = 0.22f)
}

/** True solo si el flag está activo y el dispositivo soporta los shaders. */
val LocalLiquidGlassEnabled = staticCompositionLocalOf { false }

@Composable
fun isLiquidGlassSupported(): Boolean =
    LiquidGlassConfig.ENABLED && Build.VERSION.SDK_INT >= LiquidGlassConfig.MIN_API

@Stable
class LiquidGlassState(val backdrop: LayerBackdrop, val enabled: Boolean)

@Composable
fun rememberLiquidGlassState(): LiquidGlassState {
    val enabled = LocalLiquidGlassEnabled.current
    val backdrop = rememberLayerBackdrop()
    return LiquidGlassState(backdrop, enabled)
}

fun Modifier.liquidGlassLayer(state: LiquidGlassState): Modifier =
    if (state.enabled) layerBackdrop(state.backdrop) else this

/**
 * Fallback sólido para cuando no hay liquid glass — espejo del bloque `else`
 * de las extensiones iOS: material translúcido + tint opcional + borde fino.
 */
fun Modifier.liquidGlassFallback(
    shape: Shape,
    tint: Color? = null,
    interactive: Boolean = false
): Modifier = this
    .clip(shape)
    .background(LiquidGlassConfig.FallbackMaterial, shape)
    .then(if (tint != null) Modifier.background(tint.copy(alpha = 0.30f), shape) else Modifier)
    .border(
        0.5.dp,
        if (interactive) LiquidGlassConfig.FallbackStrokeInteractive
        else LiquidGlassConfig.FallbackStroke,
        shape
    )
