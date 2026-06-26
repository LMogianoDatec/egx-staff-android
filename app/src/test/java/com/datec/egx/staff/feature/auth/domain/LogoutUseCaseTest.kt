package com.datec.egx.staff.feature.auth.domain

import com.datec.egx.staff.feature.auth.domain.repository.AuthRepository
import com.datec.egx.staff.feature.auth.domain.usecase.LogoutUseCase
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class LogoutUseCaseTest {

    private lateinit var repository: AuthRepository
    private lateinit var sut: LogoutUseCase

    @Before
    fun setUp() {
        repository = mockk()
        sut = LogoutUseCase(repository)
    }

    @Test
    fun `invoke calls repository logout`() = runTest {
        coEvery { repository.logout() } returns Unit

        sut()

        coVerify { repository.logout() }
    }
}
