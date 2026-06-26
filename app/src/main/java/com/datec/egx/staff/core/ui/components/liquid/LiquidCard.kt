package com.datec.egx.staff.core.ui.components.liquid

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.datec.egx.staff.core.ui.util.InteractiveHighlight
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.shapes.RoundedRectangle

@Composable
fun LiquidCard(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    blurRadius: Float = 4f,
    surfaceColor: Color = Color.Unspecified,
    withVibrancy: Boolean = true,
    withLens: Boolean = true,
    isInteractive: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val glassEnabled = LocalLiquidGlassEnabled.current
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) {
        InteractiveHighlight(animationScope = animationScope)
    }

    if (!glassEnabled) {
        Box(
            modifier = modifier.liquidGlassFallback(
                shape = RoundedCornerShape(cornerRadius),
                tint = surfaceColor.takeIf { it != Color.Unspecified }
            ),
            content = content
        )
        return
    }

    Box(
        modifier = modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedRectangle(cornerRadius) },
                effects = {
                    if (withVibrancy) vibrancy()
                    blur(blurRadius)
                    if (withLens) lens(12f.dp.toPx(), 24f.dp.toPx())
                },
                layerBlock = if (isInteractive) {
                    {
                        val progress = interactiveHighlight.pressProgress
                        val scale = lerp(1f, 1f + 2f.dp.toPx() / size.height, progress)
                        scaleX = scale
                        scaleY = scale
                    }
                } else null,
                onDrawSurface = {
                    if (surfaceColor != Color.Unspecified) drawRect(surfaceColor)
                }
            )
            .then(
                if (isInteractive) {
                    Modifier
                        .then(interactiveHighlight.modifier)
                        .then(interactiveHighlight.gestureModifier)
                } else Modifier
            ),
        content = content
    )
}
