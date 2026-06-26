package com.datec.egx.staff.feature.events.presentation.screen.components

import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datec.egx.staff.core.ui.components.liquid.LocalLiquidGlassEnabled
import com.datec.egx.staff.core.ui.components.liquid.liquidGlassFallback
import com.datec.egx.staff.feature.events.domain.model.EventSession
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.shapes.Capsule
import java.text.SimpleDateFormat
import java.util.Locale

private fun fmt(date: java.util.Date?) =
    date?.let { SimpleDateFormat("HH:mm", Locale.getDefault()).format(it) } ?: "--:--"

private val BrandBlue = Color(0xFF0A63FF)
private val BrandGreen = Color(0xFF34C759)
private val StatusGray = Color(0xFF9CA3AF)

@Composable
fun SessionCard(
    session: EventSession,
    backdrop: Backdrop,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = isSystemInDarkTheme()
    val cardBg = if (dark) Color(0xFF1C1C1E) else Color.White
    val textPrimary = if (dark) Color(0xFFE9EAF0) else Color(0xFF111114)
    val textSecondary = if (dark) Color.White.copy(alpha = 0.60f) else Color(0xFF6B7280)

    val state = session.accessState()
    val scannable = session.isScannable()

    val (pillColor, pillLabel, isPulsing) = when (state) {
        EventSession.AccessState.OpenNow -> Triple(BrandGreen, "ACCESO ABIERTO", true)
        EventSession.AccessState.Upcoming -> Triple(BrandBlue, "PRÓXIMA", false)
        EventSession.AccessState.Closed -> Triple(StatusGray, "ACCESO CERRADO", false)
        EventSession.AccessState.Unknown -> Triple(BrandBlue, "DISPONIBLE", false)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .then(if (scannable) Modifier.clickable { onSelect() } else Modifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: status pill + time
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            StatusPill(label = pillLabel, color = pillColor, pulsing = isPulsing)

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = fmt(session.start),
                    style = TextStyle(
                        color = textPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    )
                )
                Text(
                    text = "hasta ${fmt(session.end)}",
                    style = TextStyle(color = textSecondary, fontSize = 13.sp)
                )
            }
        }

        // Row 2: session name
        Text(
            text = session.name,
            style = TextStyle(
                color = textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        // Row 3: validation window + Ir button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = null,
                tint = textSecondary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = " Validación ${fmt(session.accessStart)} – ${fmt(session.accessEnd)}",
                style = TextStyle(color = textSecondary, fontSize = 13.sp),
                modifier = Modifier.weight(1f)
            )
            IrButton(scannable = scannable, backdrop = backdrop, onClick = onSelect)
        }
    }
}

@Composable
private fun StatusPill(label: String, color: Color, pulsing: Boolean) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (pulsing) {
            PulsingDot(color = color)
        } else {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
        Text(
            text = label,
            style = TextStyle(
                color = color,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        )
    }
}

@Composable
private fun PulsingDot(color: Color) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 1f, targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            tween(1400, easing = EaseOut), RepeatMode.Restart
        ),
        label = "scale"
    )
    val ringAlpha by transition.animateFloat(
        initialValue = 0.7f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            tween(1400, easing = EaseOut), RepeatMode.Restart
        ),
        label = "alpha"
    )
    Canvas(Modifier.size(20.dp)) {
        val r = 4.dp.toPx()
        drawCircle(color = color.copy(alpha = ringAlpha), radius = r * scale)
        drawCircle(color = color, radius = r)
    }
}

@Composable
private fun IrButton(scannable: Boolean, backdrop: Backdrop, onClick: () -> Unit) {
    val glassEnabled = LocalLiquidGlassEnabled.current

    if (!scannable) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFFE5E7EB))
                .padding(horizontal = 24.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Ir",
                style = TextStyle(
                    color = Color(0xFF9CA3AF),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        return
    }

    if (glassEnabled) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Capsule() },
                    effects = {
                        vibrancy()
                        blur(2f.dp.toPx())
                        lens(12f.dp.toPx(), 24f.dp.toPx())
                    },
                    onDrawSurface = {
                        drawRect(BrandBlue, blendMode = BlendMode.Hue)
                        drawRect(BrandBlue.copy(alpha = 0.75f))
                    }
                )
                .clickable { onClick() }
                .padding(horizontal = 24.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Ir",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    } else {
        Box(
            modifier = Modifier
                .liquidGlassFallback(CircleShape, tint = BrandBlue, interactive = true)
                .clickable { onClick() }
                .padding(horizontal = 24.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Ir",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
