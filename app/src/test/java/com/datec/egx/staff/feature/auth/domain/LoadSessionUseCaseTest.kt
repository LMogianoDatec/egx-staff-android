package com.datec.egx.staff.feature.auth.domain

import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.domain.model.User
import com.datec.egx.staff.feature.auth.domain.repository.AuthRepository
import com.datec.egx.staff.feature.auth.domain.usecase.LoadSessionUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class LoadSessionUseCaseTest {

    private lateinit var repository: AuthRepository
    private lateinit var sut: LoadSessionUseCase

    @Before
    fun setUp() {
        repository = mockk()
        sut = LoadSessionUseCase(repository)
    }

    @Test
    fun `returns session when one exists`() = runTest {
        val session = makeSession()
        coEvery { repository.loadSession() } returns session

        val result = sut()

        assertEquals(session, result)
    }

    @Test
    fun `returns null when no session exists`() = runTest {
        coEvery { repository.loadSession() } returns null

        val result = sut()

        assertNull(result)
    }

    private fun makeSession() = AuthSession(
        accessToken = "tok_valid",
        refreshToken = "refresh",
        expiresAt = Long.MAX_VALUE,
        user = User("u1", "test@test.com", "Test User", "scanner")
    )
}
