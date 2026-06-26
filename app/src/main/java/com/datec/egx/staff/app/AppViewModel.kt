package com.datec.egx.staff.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.core.networking.SessionEvents
import com.datec.egx.staff.feature.auth.domain.usecase.LoadSessionUseCase
import com.datec.egx.staff.feature.auth.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppViewModel(
    private val loadSession: LoadSessionUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _phase = MutableStateFlow<AuthState>(AuthState.Launching)
    val phase: StateFlow<AuthState> = _phase.asStateFlow()

    private val _showingSessionExpiredAlert = MutableStateFlow(false)
    val showingSessionExpiredAlert: StateFlow<Boolean> = _showingSessionExpiredAlert.asStateFlow()

    init {
        bootstrap()
        observeUnauthorized()
    }

    private fun observeUnauthorized() {
        viewModelScope.launch {
            SessionEvents.unauthorized.collect { handleSessionExpired() }
        }
    }

    private fun bootstrap() {
        viewModelScope.launch {
            val session = loadSession()
            _phase.value = if (session != null) AuthState.Authenticated(session)
            else AuthState.Unauthenticated
        }
    }

    fun didAuthenticate(session: AuthSession) {
        _phase.value = AuthState.Authenticated(session)
    }

    fun revalidateSession() {
        if (_phase.value !is AuthState.Authenticated) return
        viewModelScope.launch {
            if (loadSession() == null) {
                handleSessionExpired()
            }
        }
    }

    private fun handleSessionExpired() {
        if (_phase.value !is AuthState.Authenticated) return
        viewModelScope.launch {
            logoutUseCase()
            _showingSessionExpiredAlert.value = true
        }
    }

    fun confirmSessionExpiredAlert() {
        _showingSessionExpiredAlert.value = false
        _phase.value = AuthState.Unauthenticated
    }

    fun signOut() {
        viewModelScope.launch {
            logoutUseCase()
            _phase.value = AuthState.Unauthenticated
        }
    }
}
