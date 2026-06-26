package com.datec.egx.staff.feature.auth.domain

import com.datec.egx.staff.feature.auth.domain.errors.AuthError
import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.domain.model.Credentials
import com.datec.egx.staff.feature.auth.domain.model.User
import com.datec.egx.staff.feature.auth.domain.repository.AuthRepository
import com.datec.egx.staff.feature.auth.domain.usecase.LoginUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var repository: AuthRepository
    private lateinit var sut: LoginUseCase

    @Before
    fun setUp() {
        repository = mockk()
        sut = LoginUseCase(repository)
    }

    @Test
    fun `blank deviceName returns EmptyFields failure`() = runTest {
        val result = sut(Credentials("", "pass123"))
        assertTrue(result.isFailure)
        assertEquals(AuthError.EmptyFields, result.exceptionOrNull())
    }

    @Test
    fun `blank password returns EmptyFields failure`() = runTest {
        val result = sut(Credentials("Device1", ""))
        assertTrue(result.isFailure)
        assertEquals(AuthError.EmptyFields, result.exceptionOrNull())
    }

    @Test
    fun `whitespace deviceName returns EmptyFields failure`() = runTest {
        val result = sut(Credentials("   ", "pass123"))
        assertTrue(result.isFailure)
        assertEquals(AuthError.EmptyFields, result.exceptionOrNull())
    }

    @Test
    fun `valid credentials returns session on success`() = runTest {
        val session = makeSession()
        coEvery { repository.login(any()) } returns Result.success(session)

        val result = sut(Credentials("Device1", "pass123"))

        assertTrue(result.isSuccess)
        assertEquals(session, result.getOrNull())
    }

    @Test
    fun `repository failure is propagated`() = runTest {
        coEvery { repository.login(any()) } returns Result.failure(AuthError.InvalidCredentials)

        val result = sut(Credentials("Device1", "pass123"))

        assertTrue(result.isFailure)
    }

    private fun makeSession() = AuthSession(
        accessToken = "tok_test",
        refreshToken = "refresh_test",
        expiresAt = Long.MAX_VALUE,
        user = User("u1", "test@test.com", "Test User", "scanner")
    )
}
