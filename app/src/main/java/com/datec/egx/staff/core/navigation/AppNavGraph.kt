package com.datec.egx.staff.core.navigation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.events.presentation.EventsIntent
import com.datec.egx.staff.feature.events.presentation.EventsViewModel
import com.datec.egx.staff.feature.events.presentation.screen.EventsScreen
import com.datec.egx.staff.feature.events.presentation.screen.SessionsScreen
import com.datec.egx.staff.feature.scanner.presentation.screen.ScannerScreen
import com.datec.egx.staff.feature.scanner.presentation.screen.components.CameraPermissionView
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppNavGraph(
    session: AuthSession,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
        if (!granted) permissionDenied = true
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                cameraGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val navController = rememberNavController()
    val router = remember(navController) { AppRouter(navController) }
    val eventsViewModel: EventsViewModel = koinViewModel()

    Box(Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = Route.Events) {
            composable<Route.Events> {
                EventsScreen(
                    session = session,
                    onEventSelected = { event ->
                        eventsViewModel.handle(EventsIntent.SelectEvent(event.id))
                        router.push(Route.Sessions)
                    },
                    onSignOut = onSignOut,
                    viewModel = eventsViewModel
                )
            }
            composable<Route.Sessions> {
                SessionsScreen(
                    eventsViewModel = eventsViewModel,
                    onSessionSelected = { sessionId ->
                        val eventId = eventsViewModel.state.value.selectedEventId ?: return@SessionsScreen
                        router.push(Route.Scanner(eventId, sessionId))
                    },
                    onBack = { router.pop() },
                    onLogout = onSignOut
                )
            }
            composable<Route.Scanner> { backStackEntry ->
                val route = backStackEntry.toRoute<Route.Scanner>()
                ScannerScreen(
                    eventId = route.eventId,
                    sessionId = route.sessionId,
                    onBack = { router.pop() },
                    onLogout = onSignOut
                )
            }
        }

        if (!cameraGranted) {
            CameraPermissionView(
                isDenied = permissionDenied,
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) }
            )
        }
    }
}
