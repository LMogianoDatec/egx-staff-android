package com.datec.egx.staff.feature.scanner.presentation.screen.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datec.egx.staff.R
import com.datec.egx.staff.core.ui.util.HapticManager
import com.datec.egx.staff.feature.scanner.domain.model.AccessOutcome
import com.datec.egx.staff.feature.scanner.domain.model.Attendee
import com.datec.egx.staff.feature.scanner.domain.model.ConfirmResult
import com.datec.egx.staff.feature.scanner.domain.model.DenialReason
import com.datec.egx.staff.feature.scanner.domain.model.ScanResult
import com.datec.egx.staff.feature.scanner.presentation.ConfirmPhase

private sealed class LocalPhase {
    data class GrantedIdle(val attendee: Attendee) : LocalPhase()
    object Confirming : LocalPhase()
    object Registered : LocalPhase()
    object AlreadyScanned : LocalPhase()
    data class ConfirmFailure(val message: String) : LocalPhase()
    data class Denied(val reason: DenialReason) : LocalPhase()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultSheetView(
    result: ScanResult,
    confirm: ConfirmPhase,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val phase: LocalPhase = when (val outcome = result.outcome) {
        is AccessOutcome.Denied -> LocalPhase.Denied(outcome.reason)
        is AccessOutcome.Granted -> when (confirm) {
            ConfirmPhase.Idle -> LocalPhase.GrantedIdle(outcome.attendee)
            ConfirmPhase.Loading -> LocalPhase.Confirming
            is ConfirmPhase.Done -> when (confirm.result) {
                ConfirmResult.Registered -> LocalPhase.Registered
                ConfirmResult.AlreadyScanned -> LocalPhase.AlreadyScanned
                is ConfirmResult.Failure -> LocalPhase.ConfirmFailure(confirm.result.message)
            }
        }
    }

    val isPositive = phase is LocalPhase.GrantedIdle || phase is LocalPhase.Confirming ||
            phase is LocalPhase.Registered || phase is LocalPhase.AlreadyScanned

    LaunchedEffect(phase) {
        when (phase) {
            is LocalPhase.GrantedIdle -> HapticManager.success(context)
            is LocalPhase.Registered -> HapticManager.success(context)
            is LocalPhase.AlreadyScanned -> HapticManager.warning(context)
            is LocalPhase.Denied, is LocalPhase.ConfirmFailure -> HapticManager.error(context)
            else -> Unit
        }
    }

    val gradientColors = when (phase) {
        is LocalPhase.Registered -> listOf(Color(0xFF34C759), Color(0xFF1FA34B))
        is LocalPhase.AlreadyScanned -> listOf(Color(0xFFF5A623), Color(0xFFD98300))
        is LocalPhase.Denied, is LocalPhase.ConfirmFailure -> listOf(Color(0xFFFF3B30), Color(0xFFE0241B))
        else -> listOf(Color(0xFF0A63FF), Color(0xFF0A4FE0))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .background(Brush.verticalGradient(gradientColors))
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 26.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    // Mascot + check badge
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Image(
                            painter = painterResource(
                                if (isPositive) R.drawable.genius_neutral else R.drawable.genius_sad
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(115.dp)
                        )
                        if (phase is LocalPhase.Registered) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 4.dp, bottom = 4.dp)
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF34C759)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Status label — small, uppercase, tracked
                    val statusText = when (phase) {
                        is LocalPhase.GrantedIdle -> "INVITADO ENCONTRADO"
                        is LocalPhase.Confirming -> "CONFIRMANDO…"
                        is LocalPhase.Registered -> "ASISTENCIA CONFIRMADA"
                        is LocalPhase.AlreadyScanned -> "YA REGISTRADO"
                        is LocalPhase.ConfirmFailure -> "NO SE PUDO CONFIRMAR"
                        is LocalPhase.Denied -> "ACCESO DENEGADO"
                    }
                    Text(
                        text = statusText,
                        style = TextStyle(
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                    )

                    Spacer(Modifier.height(10.dp))

                    // Title — attendee name or denial reason
                    val titleText = when (val outcome = result.outcome) {
                        is AccessOutcome.Granted -> outcome.attendee.fullName
                        is AccessOutcome.Denied -> outcome.reason.userMessage
                    }
                    Text(
                        text = titleText,
                        style = TextStyle(color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    // Subtitle — company · session / error message / hint
                    val subtitleText: String? = when (phase) {
                        is LocalPhase.GrantedIdle -> listOfNotNull(
                            phase.attendee.company.takeIf { it.isNotBlank() },
                            phase.attendee.sessionName
                        ).joinToString(" · ").takeIf { it.isNotEmpty() }
                        is LocalPhase.AlreadyScanned -> "Este invitado ya fue escaneado."
                        is LocalPhase.ConfirmFailure -> phase.message
                        is LocalPhase.Denied -> if (phase.reason is DenialReason.Rejected) null else "Verifica el código e inténtalo de nuevo."
                        else -> null
                    }
                    if (subtitleText != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = subtitleText,
                            style = TextStyle(
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 15.sp
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }

                }

                // Action button — full width, 64dp, no rounded corners
                val isLoading = phase is LocalPhase.Confirming
                val buttonLabel = when (phase) {
                    is LocalPhase.GrantedIdle, is LocalPhase.Confirming -> "Confirmar asistencia"
                    else -> "Cerrar"
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable(enabled = !isLoading) {
                            when (phase) {
                                is LocalPhase.GrantedIdle -> onConfirm()
                                else -> onDismiss()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = buttonLabel,
                            style = TextStyle(color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }

            // Close button (X) — top-trailing
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
