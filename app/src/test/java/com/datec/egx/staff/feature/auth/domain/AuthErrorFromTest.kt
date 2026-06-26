package com.datec.egx.staff.feature.auth.domain

import com.datec.egx.staff.core.networking.failure.Failure
import com.datec.egx.staff.feature.auth.domain.errors.AuthError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthErrorFromTest {

    // MARK: - AuthError passthrough

    @Test
    fun `AuthError passthrough`() {
        assertEquals(AuthError.InvalidCredentials, AuthError.from(AuthError.InvalidCredentials))
        assertEquals(AuthError.EmptyFields, AuthError.from(AuthError.EmptyFields))
    }

    // MARK: - Status code 400 / 401

    @Test
    fun `Failure with statusCode 400 maps to InvalidCredentials`() {
        // 400 from API comes as Failure.Server(code=400) via Failure.from(HttpException(400))
        val failure = Failure.Server(msg = "Invalid credentials", code = 400)
        assertEquals(AuthError.InvalidCredentials, AuthError.from(failure))
    }

    @Test
    fun `Failure Unauthorized (401) maps to InvalidCredentials`() {
        val failure = Failure.Unauthorized()
        assertEquals(AuthError.InvalidCredentials, AuthError.from(failure))
    }

    // MARK: - Network / Timeout

    @Test
    fun `Failure Network maps to AuthError Network`() {
        val failure = Failure.Network(msg = "Sin conexión")
        val result = AuthError.from(failure)
        assertTrue(result is AuthError.Network)
        assertEquals("Sin conexión", (result as AuthError.Network).msg)
    }

    @Test
    fun `Failure Timeout maps to AuthError Network`() {
        val failure = Failure.Timeout()
        val result = AuthError.from(failure)
        assertTrue(result is AuthError.Network)
    }

    // MARK: - Other failures → Unknown

    @Test
    fun `Failure Server (500) maps to Unknown`() {
        val failure = Failure.Server()
        val result = AuthError.from(failure)
        assertTrue(result is AuthError.Unknown)
    }

    @Test
    fun `Failure Decoding maps to Unknown`() {
        val failure = Failure.Decoding()
        val result = AuthError.from(failure)
        assertTrue(result is AuthError.Unknown)
    }

    // MARK: - Raw throwable

    @Test
    fun `generic exception maps to Unknown`() {
        val result = AuthError.from(RuntimeException("Unexpected"))
        assertTrue(result is AuthError.Unknown)
    }
}
