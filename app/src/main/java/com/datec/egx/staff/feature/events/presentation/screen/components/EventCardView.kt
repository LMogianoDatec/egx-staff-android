package com.datec.egx.staff.feature.events.presentation.screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.datec.egx.staff.feature.events.domain.model.Event
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

private fun Event.badgeLabel(): String {
    val datePart = assignedAt?.let {
        SimpleDateFormat("d MMM", Locale.forLanguageTag("es")).format(it).uppercase()
    }
    return if (datePart != null) "${status.badgeText.uppercase()} · $datePart"
    else status.badgeText.uppercase()
}

private val gradientPalettes = listOf(
    listOf(Color(0xFFF5A623), Color(0xFFB5179E)),
    listOf(Color(0xFF1565FF), Color(0xFF0A1F66)),
    listOf(Color(0xFF16BFA6), Color(0xFF0A4FE0)),
    listOf(Color(0xFFFF6B6B), Color(0xFF6A0572))
)

private fun eventGradient(id: String): List<Color> =
    gradientPalettes[abs(id.hashCode()) % gradientPalettes.size]

@Composable
fun EventCardView(event: Event, onSelect: () -> Unit, modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val cardBg = if (dark) Color(0xFF1C1C1E) else Color.White
    val textSecondary = if (dark) Color.White.copy(alpha = 0.60f) else Color(0xFF6B7280)
    val corner = RoundedCornerShape(26.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = corner,
                spotColor = Color.Black.copy(alpha = 0.10f),
                ambientColor = Color.Black.copy(alpha = 0.05f)
            )
            .clip(corner)
            .background(cardBg)
            .clickable { onSelect() }
    ) {
        // Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            // Fallback gradient (diagonal, topStart → bottomEnd)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = eventGradient(event.id),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        )
                    )
            )

            // Logo image if available
            if (event.logoUrl != null) {
                AsyncImage(
                    model = event.logoUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Legibility gradient: clear from center → black.opacity(0.55) at bottom
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.5f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.55f)
                        )
                    )
            )

            // Badge text + event name — bottom-left
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = event.badgeLabel(),
                    style = TextStyle(
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.35f),
                            offset = Offset(0f, 2f),
                            blurRadius = 6f
                        )
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = event.name,
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.35f),
                            offset = Offset(0f, 2f),
                            blurRadius = 6f
                        )
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Info section
        Text(
            text = event.summary,
            style = TextStyle(color = textSecondary, fontSize = 15.sp),
            maxLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        )
    }
}
