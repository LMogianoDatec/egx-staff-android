package com.datec.egx.staff.feature.auth.domain.errors

import com.datec.egx.staff.core.networking.failure.Failure

/**
 * Espejo Android de `AuthError` (iOS). Capa de dominio: traduce un fallo de red
 * a un mensaje de usuario. La API responde 400 "invalid credentials" en login
 * fallido, así que 400/401 → credenciales inválidas.
 */
sealed class AuthError(val userMessage: String) : Exception(userMessage) {
    object InvalidCredentials : AuthError("Dispositivo o contraseña incorrectos")
    object EmptyFields : AuthError("Completa todos los campos")
    data class Network(val msg: String) : AuthError(msg)
    data class Unknown(val msg: String) : AuthError(msg)

    companion object {
        fun from(error: Throwable): AuthError {
            if (error is AuthError) return error
            val failure = error as? Failure ?: Failure.from(error)

            if (failure.statusCode == 400 || failure.statusCode == 401) {
                return InvalidCredentials
            }
            return when (failure) {
                is Failure.Unauthorized -> InvalidCredentials
                is Failure.Network,
                is Failure.Timeout -> Network(failure.message ?: "Problema de conexión")
                else -> Unknown(failure.message ?: "Ocurrió un error inesperado")
            }
        }
    }
}
