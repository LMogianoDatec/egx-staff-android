package com.datec.egx.staff.feature.scanner.presentation.screen

import android.content.pm.PackageManager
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.androidx.compose.koinViewModel
import com.datec.egx.staff.core.ui.components.liquid.LiquidCard
import com.datec.egx.staff.core.ui.components.liquid.liquidGlassLayer
import com.datec.egx.staff.core.ui.components.liquid.rememberLiquidGlassState
import com.datec.egx.staff.core.ui.util.HapticManager
import com.datec.egx.staff.feature.scanner.presentation.ScannerIntent
import com.datec.egx.staff.feature.scanner.presentation.ScannerPhase
import com.datec.egx.staff.feature.scanner.presentation.ScannerViewModel
import com.datec.egx.staff.feature.scanner.presentation.screen.components.CameraPreviewView
import com.datec.egx.staff.feature.scanner.presentation.screen.components.QRTargetFrameView
import com.datec.egx.staff.feature.scanner.presentation.screen.components.ResultSheetView
import com.datec.egx.staff.feature.scanner.presentation.screen.components.ScannerUnsupportedView
import com.kyant.backdrop.Backdrop

private val GlassTint = Color.White.copy(alpha = 0.1f)
private val EgxBlue = Color(0xFF0A84FF)

@Composable
fun ScannerScreen(
    eventId: String = "",
    sessionId: String = "",
    onBack: (() -> Unit)? = null,
    onLogout: () -> Unit,
    viewModel: ScannerViewModel = koinViewModel { org.koin.core.parameter.parametersOf(eventId, sessionId) }
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val glass = rememberLiquidGlassState()

    val cameraSupported = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }

    when {
        !cameraSupported -> {
            ScannerUnsupportedView(
                onBack = { onBack?.invoke() ?: onLogout() }
            )
        }
        else -> {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                CameraPreviewView(
                    torchEnabled = state.torchOn,
                    isScanning = state.phase is ScannerPhase.Scanning,
                    onQRDetected = { payload ->
                        viewModel.handle(ScannerIntent.QRDetected(payload))
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .liquidGlassLayer(glass)
                )

                QRTargetFrameView()

                Box(
                    Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                ) {
                    // Header — back button + centered title pill
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassCircleButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBackIos,
                            backdrop = glass.backdrop,
                            size = 44.dp,
                            iconSize = 18.dp,
                            tint = Color.White,
                            iconOffsetX = 2.dp,
                            onClick = { HapticManager.light(context); onBack?.invoke() ?: onLogout() }
                        )

                        Spacer(Modifier.weight(1f))

                        LiquidCard(
                            backdrop = glass.backdrop,
                            cornerRadius = 26.dp,
                            surfaceColor = GlassTint
                        ) {
                            Column(
                                Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Escanear QR",
                                    style = TextStyle(color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "Apunta al código QR",
                                    style = TextStyle(color = Color.White.copy(0.75f), fontSize = 12.sp)
                                )
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        // Invisible spacer to keep title centered
                        Spacer(Modifier.size(44.dp))
                    }

                    // Bottom — hint + torch button
                    Column(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(bottom = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Text(
                            "Coloca el QR dentro del área",
                            style = TextStyle(color = Color.White.copy(0.95f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        )

                        GlassCircleButton(
                            icon = if (state.torchOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                            backdrop = glass.backdrop,
                            size = 68.dp,
                            iconSize = 24.dp,
                            tint = if (state.torchOn) EgxBlue else Color.White,
                            onClick = { viewModel.handle(ScannerIntent.ToggleTorch) }
                        )
                    }

                    // Processing indicator
                    if (state.phase is ScannerPhase.Processing) {
                        Box(
                            Modifier.align(Alignment.Center),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                }
            }

            // Result sheet
            if (state.phase is ScannerPhase.ShowingResult) {
                ResultSheetView(
                    result = (state.phase as ScannerPhase.ShowingResult).result,
                    confirm = state.confirm,
                    onConfirm = { viewModel.handle(ScannerIntent.ConfirmAttendance) },
                    onDismiss = { viewModel.handle(ScannerIntent.DismissResult) }
                )
            }
        }
    }
}

@Composable
private fun GlassCircleButton(
    icon: ImageVector,
    backdrop: Backdrop,
    size: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    tint: Color,
    iconOffsetX: androidx.compose.ui.unit.Dp = 0.dp,
    onClick: () -> Unit
) {
    LiquidCard(
        backdrop = backdrop,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        cornerRadius = size / 2,
        surfaceColor = GlassTint,
        isInteractive = true
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(iconSize).offset(x = iconOffsetX)
            )
        }
    }
}
