package com.datec.egx.staff.feature.auth.presentation

import com.datec.egx.staff.feature.auth.domain.errors.AuthError
import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.domain.model.Credentials
import com.datec.egx.staff.feature.auth.domain.model.User
import com.datec.egx.staff.feature.auth.domain.repository.AuthRepository
import com.datec.egx.staff.feature.auth.domain.usecase.LoginUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: AuthRepository
    private lateinit var sut: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        sut = LoginViewModel(LoginUseCase(repository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // MARK: - Initial state

    @Test
    fun `initial state is idle with empty fields`() {
        val state = sut.state.value
        assertEquals(LoginStatus.Idle, state.status)
        assertEquals("", state.deviceName)
        assertEquals("", state.password)
        assertFalse(state.isPasswordVisible)
        assertNull(state.errorMessage)
    }

    // MARK: - canSubmit

    @Test
    fun `canSubmit false when both empty`() {
        assertFalse(sut.state.value.canSubmit)
    }

    @Test
    fun `canSubmit false when only deviceName filled`() {
        sut.handle(LoginIntent.DeviceNameChanged("Device1"))
        assertFalse(sut.state.value.canSubmit)
    }

    @Test
    fun `canSubmit false when only password filled`() {
        sut.handle(LoginIntent.PasswordChanged("pass"))
        assertFalse(sut.state.value.canSubmit)
    }

    @Test
    fun `canSubmit true when both fields filled`() {
        sut.handle(LoginIntent.DeviceNameChanged("Device1"))
        sut.handle(LoginIntent.PasswordChanged("pass123"))
        assertTrue(sut.state.value.canSubmit)
    }

    @Test
    fun `canSubmit false when deviceName is blank`() {
        sut.handle(LoginIntent.DeviceNameChanged("   "))
        sut.handle(LoginIntent.PasswordChanged("pass123"))
        assertFalse(sut.state.value.canSubmit)
    }

    // MARK: - Field intents

    @Test
    fun `DeviceNameChanged updates deviceName`() {
        sut.handle(LoginIntent.DeviceNameChanged("NewDevice"))
        assertEquals("NewDevice", sut.state.value.deviceName)
    }

    @Test
    fun `PasswordChanged updates password`() {
        sut.handle(LoginIntent.PasswordChanged("secret"))
        assertEquals("secret", sut.state.value.password)
    }

    @Test
    fun `TogglePasswordVisibility flips visibility`() {
        assertFalse(sut.state.value.isPasswordVisible)
        sut.handle(LoginIntent.TogglePasswordVisibility)
        assertTrue(sut.state.value.isPasswordVisible)
        sut.handle(LoginIntent.TogglePasswordVisibility)
        assertFalse(sut.state.value.isPasswordVisible)
    }

    // MARK: - Submit success

    @Test
    fun `submit success transitions to Success status`() = runTest {
        val session = makeSession()
        coEvery { repository.login(any()) } returns Result.success(session)
        sut.handle(LoginIntent.DeviceNameChanged("Device1"))
        sut.handle(LoginIntent.PasswordChanged("pass123"))

        sut.handle(LoginIntent.Submit)
        advanceUntilIdle()

        val state = sut.state.value
        assertTrue(state.status is LoginStatus.Success)
        assertEquals(session, (state.status as LoginStatus.Success).session)
        assertNull(state.errorMessage)
    }

    @Test
    fun `submit goes through loading then success`() = runTest {
        coEvery { repository.login(any()) } returns Result.success(makeSession())
        sut.handle(LoginIntent.DeviceNameChanged("Device1"))
        sut.handle(LoginIntent.PasswordChanged("pass123"))

        sut.handle(LoginIntent.Submit)
        // Before advancing: should be loading
        assertEquals(LoginStatus.Loading, sut.state.value.status)

        advanceUntilIdle()
        assertTrue(sut.state.value.status is LoginStatus.Success)
    }

    // MARK: - Submit failure

    @Test
    fun `submit failure sets errorMessage`() = runTest {
        coEvery { repository.login(any()) } returns Result.failure(AuthError.InvalidCredentials)
        sut.handle(LoginIntent.DeviceNameChanged("Device1"))
        sut.handle(LoginIntent.PasswordChanged("wrong"))

        sut.handle(LoginIntent.Submit)
        advanceUntilIdle()

        val state = sut.state.value
        assertTrue(state.status is LoginStatus.Failure)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun `submit when canSubmit is false does nothing`() = runTest {
        sut.handle(LoginIntent.Submit)
        advanceUntilIdle()

        assertEquals(LoginStatus.Idle, sut.state.value.status)
    }

    // MARK: - DismissError

    @Test
    fun `DismissError clears errorMessage and resets to Idle`() = runTest {
        coEvery { repository.login(any()) } returns Result.failure(AuthError.InvalidCredentials)
        sut.handle(LoginIntent.DeviceNameChanged("Device1"))
        sut.handle(LoginIntent.PasswordChanged("wrong"))
        sut.handle(LoginIntent.Submit)
        advanceUntilIdle()

        sut.handle(LoginIntent.DismissError)

        assertNull(sut.state.value.errorMessage)
        assertEquals(LoginStatus.Idle, sut.state.value.status)
    }

    // MARK: - Helpers

    private fun makeSession() = AuthSession(
        accessToken = "tok_test",
        refreshToken = "refresh",
        expiresAt = Long.MAX_VALUE,
        user = User("u1", "test@test.com", "Test", "scanner")
    )
}
