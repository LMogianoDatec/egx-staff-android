package com.datec.egx.staff.feature.events.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.isSystemInDarkTheme
import com.datec.egx.staff.core.ui.components.liquid.LiquidCard
import com.datec.egx.staff.core.ui.components.liquid.LiquidGlassState
import com.datec.egx.staff.core.ui.components.liquid.liquidGlassLayer
import com.datec.egx.staff.core.ui.components.liquid.rememberLiquidGlassState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.events.domain.model.Event
import androidx.compose.ui.platform.LocalContext
import com.datec.egx.staff.core.ui.util.HapticManager
import com.datec.egx.staff.feature.events.presentation.EventsIntent
import com.datec.egx.staff.feature.events.presentation.EventsStatus
import com.datec.egx.staff.feature.events.presentation.EventsViewModel
import com.datec.egx.staff.feature.events.presentation.screen.components.EventCardView
import com.datec.egx.staff.feature.events.presentation.screen.components.EventSearchBar

import org.koin.androidx.compose.koinViewModel

private val EgxBlue = Color(0xFF0A63FF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    session: AuthSession,
    onEventSelected: (Event) -> Unit,
    onSignOut: () -> Unit,
    viewModel: EventsViewModel = koinViewModel()
) {
    val dark = isSystemInDarkTheme()
    val bgColor = if (dark) Color(0xFF000A0F) else Color(0xFFF4F5F7)
    val textPrimary = if (dark) Color(0xFFE9EAF0) else Color(0xFF111114)
    val textSecondary = if (dark) Color.White.copy(alpha = 0.60f) else Color(0xFF6B7280)
    val textTertiary = if (dark) Color.White.copy(alpha = 0.45f) else Color(0xFF9CA3AF)

    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var showSignOutConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.handle(EventsIntent.Appeared)
    }

    val wasRefreshing = remember { mutableStateOf(false) }
    LaunchedEffect(state.isRefreshing) {
        if (!wasRefreshing.value && state.isRefreshing) {
            HapticManager.medium(context)
        } else if (wasRefreshing.value && !state.isRefreshing) {
            HapticManager.success(context)
        }
        wasRefreshing.value = state.isRefreshing
    }

    if (showSignOutConfirmation) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirmation = false },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Tendrás que volver a iniciar sesión.") },
            confirmButton = {
                TextButton(onClick = { showSignOutConfirmation = false; onSignOut() }) {
                    Text("Cerrar sesión", color = Color(0xFFFF3B30))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirmation = false }) {
                    Text("Cancelar")
                }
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
                .imePadding()
        ) {
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.handle(EventsIntent.Refresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    Header(
                        onSignOut = { showSignOutConfirmation = true },
                        glass = glass,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )
                    EventSearchBar(
                        query = state.query,
                        onQueryChange = { viewModel.handle(EventsIntent.QueryChanged(it)) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 0.dp)
                    )
                    Spacer(Modifier.height(24.dp))
                }

                when {
                    state.isLoading -> item { LoadingView(textSecondary) }
                    state.status is EventsStatus.Failure && state.events.isEmpty() -> item {
                        ErrorView(
                            message = (state.status as EventsStatus.Failure).message,
                            onRetry = { viewModel.handle(EventsIntent.Retry) },
                            textSecondary = textSecondary,
                            textTertiary = textTertiary
                        )
                    }
                    state.hasNoSearchResults -> item { NoResultsView(query = state.query, textSecondary = textSecondary, textTertiary = textTertiary) }
                    else -> items(state.filteredEvents, key = { it.id }) { event ->
                        EventCardView(
                            event = event,
                            onSelect = {
                                HapticManager.light(context)
                                onEventSelected(event)
                            },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
        } // overlay Box
    }
}

@Composable
private fun Header(onSignOut: () -> Unit, glass: LiquidGlassState, textPrimary: Color, textSecondary: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "SELECCIONA UN EVENTO",
                style = TextStyle(
                    color = EgxBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Eventos",
                style = TextStyle(
                    color = textPrimary,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
            )
        }
        LiquidCard(
            backdrop = glass.backdrop,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable { onSignOut() },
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
}

@Composable
private fun LoadingView(textSecondary: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = EgxBlue,
            modifier = Modifier.size(28.dp),
            strokeWidth = 2.5.dp
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "Cargando eventos…",
            style = TextStyle(color = textSecondary, fontSize = 14.sp)
        )
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit, textSecondary: Color, textTertiary: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp)
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.WifiOff,
            contentDescription = null,
            tint = textTertiary,
            modifier = Modifier.size(42.dp)
        )
        Text(
            text = message,
            style = TextStyle(color = textSecondary, fontSize = 15.sp),
            textAlign = TextAlign.Center
        )
        TextButton(onClick = onRetry) {
            Text(
                "Reintentar",
                style = TextStyle(
                    color = EgxBlue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
private fun NoResultsView(query: String, textSecondary: Color, textTertiary: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = textTertiary,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = "Sin resultados para \"$query\"",
            style = TextStyle(color = textSecondary, fontSize = 15.sp),
            textAlign = TextAlign.Center
        )
    }
}
