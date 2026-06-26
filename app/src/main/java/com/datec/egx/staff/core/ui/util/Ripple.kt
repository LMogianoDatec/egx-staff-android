package com.datec.egx.staff.core.ui.util

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.createRippleModifierNode
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.unit.Dp

@Stable
fun ripple(
    bounded: Boolean = true,
    radius: Dp = Dp.Unspecified,
    color: Color = Color.Unspecified
): IndicationNodeFactory {
    return if (radius == Dp.Unspecified && color == Color.Unspecified) {
        if (bounded) DefaultBoundedRipple else DefaultUnboundedRipple
    } else {
        RippleNodeFactory(bounded, radius, color)
    }
}

object RippleDefaults {
    val RippleAlpha: RippleAlpha = RippleAlpha(
        pressedAlpha = 0.1f,
        focusedAlpha = 0.1f,
        draggedAlpha = 0.16f,
        hoveredAlpha = 0.08f
    )
}

@Stable
private class RippleNodeFactory private constructor(
    private val bounded: Boolean,
    private val radius: Dp,
    private val colorProducer: ColorProducer?,
    private val color: Color
) : IndicationNodeFactory {
    constructor(bounded: Boolean, radius: Dp, colorProducer: ColorProducer) : this(bounded, radius, colorProducer, Color.Unspecified)
    constructor(bounded: Boolean, radius: Dp, color: Color) : this(bounded, radius, null, color)

    override fun create(interactionSource: InteractionSource): DelegatableNode {
        val colorProducer = colorProducer ?: ColorProducer { color }
        return DelegatingThemeAwareRippleNode(interactionSource, bounded, radius, colorProducer)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RippleNodeFactory) return false
        return bounded == other.bounded && radius == other.radius && colorProducer == other.colorProducer && color == other.color
    }

    override fun hashCode(): Int {
        var result = bounded.hashCode()
        result = 31 * result + radius.hashCode()
        result = 31 * result + colorProducer.hashCode()
        result = 31 * result + color.hashCode()
        return result
    }
}

private class DelegatingThemeAwareRippleNode(
    private val interactionSource: InteractionSource,
    private val bounded: Boolean,
    private val radius: Dp,
    private val color: ColorProducer,
) : DelegatingNode() {
    private var rippleNode: DelegatableNode? = null

    override fun onAttach() { updateConfiguration() }

    private fun updateConfiguration() {
        if (rippleNode == null) attachNewRipple()
    }

    private fun attachNewRipple() {
        rippleNode = delegate(
            createRippleModifierNode(
                interactionSource = interactionSource,
                bounded = bounded,
                radius = radius,
                color = color,
                rippleAlpha = { RippleDefaults.RippleAlpha }
            )
        )
    }
}

private val DefaultBoundedRipple = RippleNodeFactory(bounded = true, radius = Dp.Unspecified, color = Color.Unspecified)
private val DefaultUnboundedRipple = RippleNodeFactory(bounded = false, radius = Dp.Unspecified, color = Color.Unspecified)
