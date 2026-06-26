package com.datec.egx.staff.app

import androidx.compose.runtime.Immutable
import com.datec.egx.staff.feature.auth.domain.model.AuthSession

@Immutable
sealed class AuthState {
    data object Launching : AuthState()
    data object Unauthenticated : AuthState()
    data class Authenticated(val session: AuthSession) : AuthState()
}
