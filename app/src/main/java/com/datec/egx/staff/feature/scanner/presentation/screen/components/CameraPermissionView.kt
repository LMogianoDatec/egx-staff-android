package com.datec.egx.staff.feature.scanner.presentation.screen.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.foundation.isSystemInDarkTheme
import com.datec.egx.staff.core.ui.components.liquid.PrimaryButton
import com.datec.egx.staff.core.ui.components.liquid.liquidGlassLayer
import com.datec.egx.staff.core.ui.components.liquid.rememberLiquidGlassState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val EgxBlue = Color(0xFF0A63FF)

@Composable
fun CameraPermissionView(
    isDenied: Boolean,
    onRequestPermission: () -> Unit
) {
    val dark = isSystemInDarkTheme()
    val bgColor = if (dark) Color(0xFF000A0F) else Color(0xFFF4F5F7)
    val textPrimary = if (dark) Color(0xFFE9EAF0) else Color(0xFF111114)
    val textSecondary = if (dark) Color.White.copy(alpha = 0.60f) else Color(0xFF6B7280)

    val context = LocalContext.current
    val glass = rememberLiquidGlassState()

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(bgColor)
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
                .padding(horizontal = 24.dp)
                .padding(top = 64.dp, bottom = 110.dp)
        ) {
            // Icon badge
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EgxBlue,
                shadowElevation = 8.dp,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.PhotoCamera,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Activa la cámara para\nescanear códigos QR",
                style = TextStyle(color = textPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
            )

            Spacer(Modifier.height(36.dp))

            BulletRow(
                icon = Icons.Filled.QrCodeScanner,
                title = "Validar acceso de invitados",
                description = "Escanea el QR personal generado desde EGX One.",
                textPrimary = textPrimary,
                textSecondary = textSecondary
            )
            Spacer(Modifier.height(26.dp))
            BulletRow(
                icon = Icons.Filled.Bolt,
                title = "Verificación instantánea",
                description = "Confirma el ingreso en milisegundos, sin contacto.",
                textPrimary = textPrimary,
                textSecondary = textSecondary
            )
            Spacer(Modifier.height(26.dp))
            BulletRow(
                icon = Icons.Filled.Security,
                title = "Privacidad protegida",
                description = "Las imágenes no se guardan, solo se procesa el QR.",
                textPrimary = textPrimary,
                textSecondary = textSecondary
            )

            Spacer(Modifier.height(36.dp))

            Text(
                "Puedes cambiar este permiso en Ajustes en cualquier momento.",
                style = TextStyle(color = textSecondary, fontSize = 13.sp)
            )
        }

        // Bottom action — pinned
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            val onClick = {
                if (isDenied) {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                    context.startActivity(intent)
                } else {
                    onRequestPermission()
                }
            }
            PrimaryButton(
                label = if (isDenied) "Abrir Ajustes" else "Continuar",
                onClick = onClick,
                glass = glass,
                modifier = Modifier.fillMaxWidth()
            )
        }
        } // overlay Box
    }
}

@Composable
private fun BulletRow(
    icon: ImageVector,
    title: String,
    description: String,
    textPrimary: Color,
    textSecondary: Color
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = EgxBlue,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.width(18.dp))
        Column {
            Text(title, style = TextStyle(color = textPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold))
            Spacer(Modifier.height(5.dp))
            Text(description, style = TextStyle(color = textSecondary, fontSize = 15.sp))
        }
    }
}
