package com.datec.egx.staff.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.koin.androidx.compose.koinViewModel
import com.datec.egx.staff.core.navigation.AppNavGraph
import com.datec.egx.staff.feature.auth.presentation.screen.LoginScreen

@Composable
fun AppRootView(viewModel: AppViewModel = koinViewModel()) {
    val phase by viewModel.phase.collectAsState()
    val showingSessionExpiredAlert by viewModel.showingSessionExpiredAlert.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.revalidateSession()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (showingSessionExpiredAlert) {
        AlertDialog(
            onDismissRequest = { viewModel.confirmSessionExpiredAlert() },
            title = { Text("Sesión expirada") },
            text = { Text("Tu acceso expiró. Inicia sesión nuevamente para continuar.") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmSessionExpiredAlert() }) {
                    Text("Iniciar sesión")
                }
            }
        )
    }

    when (val p = phase) {
        AuthState.Launching -> SplashView()
        AuthState.Unauthenticated -> LoginScreen(onAuthenticated = viewModel::didAuthenticate)
        is AuthState.Authenticated -> AppNavGraph(
            session = p.session,
            onSignOut = viewModel::signOut
        )
    }
}

@Composable
private fun SplashView() {
    Box(
        Modifier.fillMaxSize().background(Color(0xFF0D0D1A)),
        contentAlignment = Alignment.Center
    ) {
        BasicText("EGX Staff", style = TextStyle(Color.White, 32.sp))
    }
}
