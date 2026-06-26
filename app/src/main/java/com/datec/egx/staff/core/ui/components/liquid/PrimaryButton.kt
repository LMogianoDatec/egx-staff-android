package com.datec.egx.staff.core.ui.components.liquid

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    glass: LiquidGlassState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = Color(0xFF0A63FF)
) {
    val alpha = if (enabled) 1f else 0.4f
    val sized = modifier.height(54.dp)

    if (glass.enabled) {
        LiquidButton(
            onClick = onClick,
            backdrop = glass.backdrop,
            tint = tint,
            modifier = sized
        ) {
            Text(
                label,
                style = TextStyle(color = Color.White.copy(alpha = alpha), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            )
        }
    } else {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = sized,
            shape = RoundedCornerShape(50),
            color = tint.copy(alpha = alpha)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    label,
                    style = TextStyle(color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}
