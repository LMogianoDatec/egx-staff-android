package com.datec.egx.staff.feature.auth.presentation

sealed class LoginIntent {
    data class DeviceNameChanged(val deviceName: String) : LoginIntent()
    data class PasswordChanged(val password: String) : LoginIntent()
    object TogglePasswordVisibility : LoginIntent()
    object Submit : LoginIntent()
    object DismissError : LoginIntent()
    data object ConsumeSuccess : LoginIntent()
    data object Reset : LoginIntent()
}
