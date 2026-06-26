package com.datec.egx.staff.feature.scanner.presentation.screen.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datec.egx.staff.R
import com.datec.egx.staff.core.ui.components.liquid.LiquidCard
import com.datec.egx.staff.core.ui.components.liquid.liquidGlassLayer
import com.datec.egx.staff.core.ui.components.liquid.rememberLiquidGlassState
import com.datec.egx.staff.core.ui.util.HapticManager

private val BgColor = Color(0xFFF4F5F7)
private val TextPrimary = Color(0xFF1C1C1E)
private val TextSecondary = Color(0xFF8E8E93)
private val GlassTint = Color.White.copy(alpha = 0.35f)

/**
 * Pantalla mostrada cuando el dispositivo no soporta lectura de QR
 * (sin cámara). Evita arrancar la cámara y crashear.
 */
@Composable
fun ScannerUnsupportedView(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val glass = rememberLiquidGlassState()

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(BgColor)
                .liquidGlassLayer(glass)
        )

        Box(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.genius_sad),
                contentDescription = null,
                modifier = Modifier.size(120.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                "Escaneo no disponible",
                style = TextStyle(color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Lo sentimos, este dispositivo no puede leer códigos QR. " +
                    "Usa un equipo con cámara compatible.",
                style = TextStyle(color = TextSecondary, fontSize = 15.sp),
                textAlign = TextAlign.Center
            )
        }

        // Back button liquid glass — esquina superior izquierda
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            LiquidCard(
                backdrop = glass.backdrop,
                cornerRadius = 22.dp,
                surfaceColor = GlassTint,
                isInteractive = true,
                modifier = Modifier
                    .size(44.dp)
                    .clickable {
                        HapticManager.light(context)
                        onBack()
                    }
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBackIos,
                        contentDescription = "Volver",
                        tint = TextPrimary,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(start = 2.dp)
                    )
                }
            }
        }
        } // overlay Box
    }
}
