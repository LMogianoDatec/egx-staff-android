package com.datec.egx.staff.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datec.egx.staff.feature.auth.domain.errors.AuthError
import com.datec.egx.staff.feature.auth.domain.model.Credentials
import com.datec.egx.staff.feature.auth.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun handle(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.DeviceNameChanged -> _state.update { it.copy(deviceName = intent.deviceName) }
            is LoginIntent.PasswordChanged -> _state.update { it.copy(password = intent.password) }
            LoginIntent.TogglePasswordVisibility -> _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            LoginIntent.Submit -> if (_state.value.canSubmit) submit()
            LoginIntent.DismissError -> _state.update { it.copy(errorMessage = null, status = LoginStatus.Idle) }
            LoginIntent.ConsumeSuccess -> _state.update { it.copy(status = LoginStatus.Idle) }
            LoginIntent.Reset -> _state.value = LoginState()
        }
    }

    private fun submit() {
        val currentState = _state.value
        _state.update { it.copy(status = LoginStatus.Loading, errorMessage = null) }
        viewModelScope.launch {
            val result = loginUseCase(Credentials(currentState.deviceName.trim(), currentState.password))
            result.fold(
                onSuccess = { session ->
                    _state.update { it.copy(status = LoginStatus.Success(session)) }
                },
                onFailure = { error ->
                    val message = AuthError.from(error).userMessage
                    _state.update {
                        it.copy(
                            status = LoginStatus.Failure(message),
                            errorMessage = message
                        )
                    }
                }
            )
        }
    }
}
