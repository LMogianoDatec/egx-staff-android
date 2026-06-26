package com.datec.egx.staff.feature.events.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datec.egx.staff.core.ui.util.HapticManager
import com.datec.egx.staff.core.ui.components.liquid.LiquidCard
import com.datec.egx.staff.core.ui.components.liquid.liquidGlassLayer
import com.datec.egx.staff.core.ui.components.liquid.rememberLiquidGlassState
import com.datec.egx.staff.feature.events.presentation.EventsIntent
import com.datec.egx.staff.feature.events.presentation.EventsViewModel
import com.datec.egx.staff.feature.events.presentation.screen.components.SessionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionsScreen(
    eventsViewModel: EventsViewModel,
    onSessionSelected: (String) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val dark = isSystemInDarkTheme()
    val bgColor = if (dark) Color(0xFF000A0F) else Color(0xFFF4F5F7)
    val textPrimary = if (dark) Color(0xFFE9EAF0) else Color(0xFF111114)
    val textSecondary = if (dark) Color.White.copy(alpha = 0.60f) else Color(0xFF6B7280)
    val textTertiary = if (dark) Color.White.copy(alpha = 0.45f) else Color(0xFF9CA3AF)

    val eventsState by eventsViewModel.state.collectAsState()
    val event = eventsState.selectedEvent
    val context = LocalContext.current

    val wasRefreshing = remember { mutableStateOf(false) }
    LaunchedEffect(eventsState.isRefreshing) {
        if (!wasRefreshing.value && eventsState.isRefreshing) {
            HapticManager.medium(context)
        } else if (wasRefreshing.value && !eventsState.isRefreshing) {
            HapticManager.success(context)
        }
        wasRefreshing.value = eventsState.isRefreshing
    }

    var showSignOutConfirmation by remember { mutableStateOf(false) }

    if (showSignOutConfirmation) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirmation = false },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Tendrás que volver a iniciar sesión.") },
            confirmButton = {
                TextButton(onClick = { showSignOutConfirmation = false; onLogout() }) {
                    Text("Cerrar sesión", color = Color(0xFFFF3B30))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirmation = false }) { Text("Cancelar") }
            }
        )
    }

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
            PullToRefreshBox(
                isRefreshing = eventsState.isRefreshing,
                onRefresh = { eventsViewModel.handle(EventsIntent.Refresh) },
                modifier = Modifier.fillMaxSize()
            ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 10.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidCard(
                            backdrop = glass.backdrop,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { HapticManager.light(context); onBack() },
                            cornerRadius = 20.dp,
                            isInteractive = true
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                                    contentDescription = "Volver",
                                    tint = textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Eventos",
                                    style = TextStyle(
                                        color = textSecondary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                )
                            }
                        }

                        LiquidCard(
                            backdrop = glass.backdrop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { showSignOutConfirmation = true },
                            cornerRadius = 19.dp,
                            isInteractive = true
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Cerrar sesión",
                                    tint = textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(top = 10.dp, bottom = 20.dp)
                    ) {
                        Text(
                            text = (event?.name ?: "").uppercase(),
                            style = TextStyle(
                                color = Color(0xFF0A63FF),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Sesiones",
                            style = TextStyle(
                                color = textPrimary,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            )
                        )
                    }
                }

                val sessions = event?.sessions ?: emptyList()

                when {
                    eventsState.isLoading -> item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 80.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF0A63FF),
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = "Cargando sesiones…",
                                style = TextStyle(color = textSecondary, fontSize = 14.sp)
                            )
                        }
                    }
                    sessions.isEmpty() -> item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 60.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EventBusy,
                                contentDescription = null,
                                tint = textTertiary,
                                modifier = Modifier.size(42.dp)
                            )
                            Text(
                                text = "Sin sesiones disponibles",
                                style = TextStyle(
                                    color = textPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Este evento no tiene sesiones asignadas por ahora.",
                                style = TextStyle(color = textSecondary, fontSize = 15.sp),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 40.dp)
                            )
                        }
                    }
                }

                items(sessions, key = { it.id }) { session ->
                    SessionCard(
                        session = session,
                        backdrop = glass.backdrop,
                        onSelect = {
                            HapticManager.light(context)
                            onSessionSelected(session.id)
                        },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
            }
        }
    }
}
