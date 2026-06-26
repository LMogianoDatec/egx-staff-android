package com.datec.egx.staff.feature.auth.presentation

import androidx.compose.runtime.Immutable
import com.datec.egx.staff.feature.auth.domain.model.AuthSession

@Immutable
sealed class LoginStatus {
    data object Idle : LoginStatus()
    data object Loading : LoginStatus()
    data class Success(val session: AuthSession) : LoginStatus()
    data class Failure(val message: String) : LoginStatus()
}

@Immutable
data class LoginState(
    val deviceName: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val status: LoginStatus = LoginStatus.Idle,
    val errorMessage: String? = null
) {
    val canSubmit: Boolean get() = deviceName.isNotBlank() && password.isNotEmpty() && status !is LoginStatus.Loading
}
