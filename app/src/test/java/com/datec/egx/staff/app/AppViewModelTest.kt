package com.datec.egx.staff.app

import com.datec.egx.staff.core.networking.SessionEvents
import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.domain.model.User
import com.datec.egx.staff.feature.auth.domain.repository.AuthRepository
import com.datec.egx.staff.feature.auth.domain.usecase.LoadSessionUseCase
import com.datec.egx.staff.feature.auth.domain.usecase.LogoutUseCase
import io.mockk.coEvery
import io.mockk.coVerify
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: AuthRepository
    private lateinit var sut: AppViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // MARK: - bootstrap (runs in init)

    @Test
    fun `bootstrap with valid session sets Authenticated`() = runTest {
        val session = makeSession()
        coEvery { repository.loadSession() } returns session
        coEvery { repository.logout() } returns Unit

        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()

        assertTrue(sut.phase.value is AuthState.Authenticated)
        assertEquals(session, (sut.phase.value as AuthState.Authenticated).session)
    }

    @Test
    fun `bootstrap with no session sets Unauthenticated`() = runTest {
        coEvery { repository.loadSession() } returns null
        coEvery { repository.logout() } returns Unit

        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()

        assertEquals(AuthState.Unauthenticated, sut.phase.value)
    }

    @Test
    fun `initial phase is Launching before bootstrap completes`() = runTest {
        coEvery { repository.loadSession() } returns null
        coEvery { repository.logout() } returns Unit

        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))

        // Before advancing: bootstrap coroutine not yet run
        assertEquals(AuthState.Launching, sut.phase.value)
    }

    // MARK: - didAuthenticate

    @Test
    fun `didAuthenticate sets Authenticated phase`() = runTest {
        coEvery { repository.loadSession() } returns null
        coEvery { repository.logout() } returns Unit
        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()

        val session = makeSession(accessToken = "tok_new")
        sut.didAuthenticate(session)

        assertTrue(sut.phase.value is AuthState.Authenticated)
        assertEquals("tok_new", (sut.phase.value as AuthState.Authenticated).session.accessToken)
    }

    // MARK: - signOut

    @Test
    fun `signOut sets Unauthenticated`() = runTest {
        val session = makeSession()
        coEvery { repository.loadSession() } returns session
        coEvery { repository.logout() } returns Unit
        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()

        sut.signOut()
        advanceUntilIdle()

        assertEquals(AuthState.Unauthenticated, sut.phase.value)
    }

    @Test
    fun `signOut calls logout`() = runTest {
        coEvery { repository.loadSession() } returns makeSession()
        coEvery { repository.logout() } returns Unit
        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()

        sut.signOut()
        advanceUntilIdle()

        coVerify { repository.logout() }
    }

    // MARK: - revalidateSession

    @Test
    fun `revalidateSession session still valid keeps Authenticated`() = runTest {
        val session = makeSession()
        coEvery { repository.loadSession() } returns session
        coEvery { repository.logout() } returns Unit
        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()

        sut.revalidateSession()
        advanceUntilIdle()

        assertTrue(sut.phase.value is AuthState.Authenticated)
    }

    @Test
    fun `revalidateSession expired session triggers session expired flow`() = runTest {
        coEvery { repository.loadSession() } returnsMany listOf(makeSession(), null)
        coEvery { repository.logout() } returns Unit
        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()

        sut.revalidateSession()
        advanceUntilIdle()

        assertTrue(sut.showingSessionExpiredAlert.value)
    }

    @Test
    fun `revalidateSession when not authenticated does nothing`() = runTest {
        coEvery { repository.loadSession() } returns null
        coEvery { repository.logout() } returns Unit
        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()
        assertEquals(AuthState.Unauthenticated, sut.phase.value)

        sut.revalidateSession()
        advanceUntilIdle()

        assertEquals(AuthState.Unauthenticated, sut.phase.value)
        assertFalse(sut.showingSessionExpiredAlert.value)
    }

    // MARK: - SessionEvents (401 from network)

    @Test
    fun `unauthorized event when authenticated shows session expired alert`() = runTest {
        coEvery { repository.loadSession() } returns makeSession()
        coEvery { repository.logout() } returns Unit
        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()

        SessionEvents.notifyUnauthorized()
        advanceUntilIdle()

        assertTrue(sut.showingSessionExpiredAlert.value)
    }

    @Test
    fun `unauthorized event when not authenticated does nothing`() = runTest {
        coEvery { repository.loadSession() } returns null
        coEvery { repository.logout() } returns Unit
        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()

        SessionEvents.notifyUnauthorized()
        advanceUntilIdle()

        assertFalse(sut.showingSessionExpiredAlert.value)
    }

    // MARK: - confirmSessionExpiredAlert

    @Test
    fun `confirmSessionExpiredAlert clears alert and sets Unauthenticated`() = runTest {
        coEvery { repository.loadSession() } returns makeSession()
        coEvery { repository.logout() } returns Unit
        sut = AppViewModel(LoadSessionUseCase(repository), LogoutUseCase(repository))
        advanceUntilIdle()
        SessionEvents.notifyUnauthorized()
        advanceUntilIdle()
        assertTrue(sut.showingSessionExpiredAlert.value)

        sut.confirmSessionExpiredAlert()

        assertFalse(sut.showingSessionExpiredAlert.value)
        assertEquals(AuthState.Unauthenticated, sut.phase.value)
    }

    // MARK: - Helpers

    private fun makeSession(accessToken: String = "tok_test") = AuthSession(
        accessToken = accessToken,
        refreshToken = "refresh",
        expiresAt = Long.MAX_VALUE,
        user = User("u1", "test@test.com", "Test", "scanner")
    )
}
