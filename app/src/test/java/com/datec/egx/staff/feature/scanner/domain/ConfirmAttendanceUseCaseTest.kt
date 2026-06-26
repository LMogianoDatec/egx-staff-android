package com.datec.egx.staff.feature.scanner.domain

import com.datec.egx.staff.feature.scanner.domain.model.ConfirmResult
import com.datec.egx.staff.feature.scanner.domain.repository.ScannerRepository
import com.datec.egx.staff.feature.scanner.domain.usecase.ConfirmAttendanceUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ConfirmAttendanceUseCaseTest {

    private lateinit var repository: ScannerRepository
    private lateinit var sut: ConfirmAttendanceUseCase

    @Before
    fun setUp() {
        repository = mockk()
        sut = ConfirmAttendanceUseCase(repository)
    }

    @Test
    fun `success returns Registered`() = runTest {
        coEvery { repository.confirmScan(any(), any()) } returns Unit

        val result = sut("ue_1", "ev_1")

        assertEquals(ConfirmResult.Registered, result)
    }

    @Test
    fun `409 conflict returns AlreadyScanned`() = runTest {
        coEvery { repository.confirmScan(any(), any()) } throws makeHttpException(409)

        val result = sut("ue_1", "ev_1")

        assertEquals(ConfirmResult.AlreadyScanned, result)
    }

    @Test
    fun `other http error returns Failure with message`() = runTest {
        coEvery { repository.confirmScan(any(), any()) } throws makeHttpException(500)

        val result = sut("ue_1", "ev_1")

        assertTrue(result is ConfirmResult.Failure)
    }

    @Test
    fun `generic exception returns Failure`() = runTest {
        coEvery { repository.confirmScan(any(), any()) } throws RuntimeException("Timeout")

        val result = sut("ue_1", "ev_1")

        assertTrue(result is ConfirmResult.Failure)
        assertEquals("Timeout", (result as ConfirmResult.Failure).message)
    }

    @Test
    fun `confirmScan is called with correct arguments`() = runTest {
        coEvery { repository.confirmScan(any(), any()) } returns Unit

        sut("ue_abc", "ev_xyz")

        coVerify { repository.confirmScan("ue_abc", "ev_xyz") }
    }

    private fun makeHttpException(code: Int): HttpException {
        val response = Response.error<Any>(code, okhttp3.ResponseBody.create(null, ""))
        return HttpException(response)
    }
}
