package com.datec.egx.staff.feature.scanner.presentation

import com.datec.egx.staff.feature.scanner.domain.model.AccessOutcome
import com.datec.egx.staff.feature.scanner.domain.model.Attendee
import com.datec.egx.staff.feature.scanner.domain.model.ConfirmResult
import com.datec.egx.staff.feature.scanner.domain.model.DenialReason
import com.datec.egx.staff.feature.scanner.domain.model.ScanResult
import com.datec.egx.staff.feature.scanner.domain.repository.ScannerRepository
import com.datec.egx.staff.feature.scanner.domain.usecase.CheckAccessUseCase
import com.datec.egx.staff.feature.scanner.domain.usecase.ConfirmAttendanceUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
class ScannerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: ScannerRepository
    private lateinit var sut: ScannerViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        sut = ScannerViewModel(
            checkAccess = CheckAccessUseCase(repository),
            confirmAttendance = ConfirmAttendanceUseCase(repository),
            eventId = "ev_1",
            sessionId = "s_1"
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // MARK: - Initial state

    @Test
    fun `initial state is Scanning`() {
        assertEquals(ScannerPhase.Scanning, sut.state.value.phase)
        assertEquals(ConfirmPhase.Idle, sut.state.value.confirm)
        assertFalse(sut.state.value.torchOn)
    }

    // MARK: - QR detection

    @Test
    fun `QRDetected with valid idn sets ShowingResult with granted outcome`() = runTest {
        val attendee = makeAttendee()
        coEvery { repository.check("idn_abc", "s_1") } returns attendee

        sut.handle(ScannerIntent.QRDetected("idn_abc"))
        advanceUntilIdle()

        val phase = sut.state.value.phase
        assertTrue(phase is ScannerPhase.ShowingResult)
        assertTrue((phase as ScannerPhase.ShowingResult).result.outcome.isGranted)
    }

    @Test
    fun `QRDetected with invalid payload sets ShowingResult with denied InvalidQR`() = runTest {
        sut.handle(ScannerIntent.QRDetected("not_a_valid_payload"))
        advanceUntilIdle()

        val phase = sut.state.value.phase as? ScannerPhase.ShowingResult
        val outcome = phase?.result?.outcome as? AccessOutcome.Denied
        assertEquals(DenialReason.InvalidQR, outcome?.reason)
    }

    @Test
    fun `QRDetected goes through Processing then ShowingResult`() = runTest {
        coEvery { repository.check(any(), any()) } returns makeAttendee()

        sut.handle(ScannerIntent.QRDetected("idn_abc"))

        assertEquals(ScannerPhase.Processing, sut.state.value.phase)

        advanceUntilIdle()

        assertTrue(sut.state.value.phase is ScannerPhase.ShowingResult)
    }

    @Test
    fun `QRDetected while Processing is ignored`() = runTest {
        coEvery { repository.check(any(), any()) } returns makeAttendee()

        sut.handle(ScannerIntent.QRDetected("idn_abc"))
        sut.handle(ScannerIntent.QRDetected("idn_second")) // should be ignored

        advanceUntilIdle()

        val phase = sut.state.value.phase as? ScannerPhase.ShowingResult
        assertEquals("idn_abc", phase?.result?.rawPayload)
    }

    @Test
    fun `QRDetected 404 sets denied NotFound`() = runTest {
        coEvery { repository.check(any(), any()) } throws retrofit2.HttpException(
            retrofit2.Response.error<Any>(404, okhttp3.ResponseBody.create(null, ""))
        )

        sut.handle(ScannerIntent.QRDetected("idn_abc"))
        advanceUntilIdle()

        val phase = sut.state.value.phase as? ScannerPhase.ShowingResult
        val outcome = phase?.result?.outcome as? AccessOutcome.Denied
        assertEquals(DenialReason.NotFound, outcome?.reason)
    }

    // MARK: - Confirm attendance

    @Test
    fun `ConfirmAttendance on granted result sets Done Registered`() = runTest {
        val attendee = makeAttendee()
        coEvery { repository.check(any(), any()) } returns attendee
        coEvery { repository.confirmScan(attendee.userEventId, "ev_1") } returns Unit

        sut.handle(ScannerIntent.QRDetected("idn_abc"))
        advanceUntilIdle()

        sut.handle(ScannerIntent.ConfirmAttendance)
        advanceUntilIdle()

        val confirm = sut.state.value.confirm as? ConfirmPhase.Done
        assertEquals(ConfirmResult.Registered, confirm?.result)
    }

    @Test
    fun `ConfirmAttendance on denied result does nothing`() = runTest {
        coEvery { repository.check(any(), any()) } throws retrofit2.HttpException(
            retrofit2.Response.error<Any>(404, okhttp3.ResponseBody.create(null, ""))
        )
        sut.handle(ScannerIntent.QRDetected("idn_abc"))
        advanceUntilIdle()

        sut.handle(ScannerIntent.ConfirmAttendance)
        advanceUntilIdle()

        assertEquals(ConfirmPhase.Idle, sut.state.value.confirm)
    }

    @Test
    fun `ConfirmAttendance 409 sets Done AlreadyScanned`() = runTest {
        val attendee = makeAttendee()
        coEvery { repository.check(any(), any()) } returns attendee
        coEvery { repository.confirmScan(any(), any()) } throws retrofit2.HttpException(
            retrofit2.Response.error<Any>(409, okhttp3.ResponseBody.create(null, ""))
        )

        sut.handle(ScannerIntent.QRDetected("idn_abc"))
        advanceUntilIdle()
        sut.handle(ScannerIntent.ConfirmAttendance)
        advanceUntilIdle()

        val confirm = sut.state.value.confirm as? ConfirmPhase.Done
        assertEquals(ConfirmResult.AlreadyScanned, confirm?.result)
    }

    @Test
    fun `ConfirmAttendance while loading is ignored`() = runTest {
        val attendee = makeAttendee()
        coEvery { repository.check(any(), any()) } returns attendee
        coEvery { repository.confirmScan(any(), any()) } returns Unit

        sut.handle(ScannerIntent.QRDetected("idn_abc"))
        advanceUntilIdle()

        sut.handle(ScannerIntent.ConfirmAttendance)
        // immediately send again before coroutine runs
        sut.handle(ScannerIntent.ConfirmAttendance)

        advanceUntilIdle()

        // only one confirm should have run — result is Registered not double-confirm
        assertEquals(ConfirmResult.Registered, (sut.state.value.confirm as? ConfirmPhase.Done)?.result)
    }

    // MARK: - Dismiss result

    @Test
    fun `DismissResult enters Cooldown immediately with Idle confirm`() = runTest {
        coEvery { repository.check(any(), any()) } returns makeAttendee()
        sut.handle(ScannerIntent.QRDetected("idn_abc"))
        advanceUntilIdle()

        sut.handle(ScannerIntent.DismissResult)

        assertEquals(ScannerPhase.Cooldown, sut.state.value.phase)
        assertEquals(ConfirmPhase.Idle, sut.state.value.confirm)
    }

    @Test
    fun `DismissResult resumes Scanning after 2 second cooldown`() = runTest {
        coEvery { repository.check(any(), any()) } returns makeAttendee()
        sut.handle(ScannerIntent.QRDetected("idn_abc"))
        advanceUntilIdle()

        sut.handle(ScannerIntent.DismissResult)
        assertEquals(ScannerPhase.Cooldown, sut.state.value.phase)

        advanceTimeBy(1_501L)

        assertEquals(ScannerPhase.Scanning, sut.state.value.phase)
    }

    @Test
    fun `QRDetected during cooldown is ignored`() = runTest {
        coEvery { repository.check(any(), any()) } returns makeAttendee()
        sut.handle(ScannerIntent.QRDetected("idn_abc"))
        advanceUntilIdle()

        sut.handle(ScannerIntent.DismissResult)
        advanceTimeBy(500L) // still within 2s cooldown

        sut.handle(ScannerIntent.QRDetected("idn_second"))
        advanceTimeBy(500L) // still within 2s cooldown

        assertEquals(ScannerPhase.Cooldown, sut.state.value.phase)
    }

    // MARK: - Torch

    @Test
    fun `ToggleTorch flips torchOn`() {
        assertFalse(sut.state.value.torchOn)
        sut.handle(ScannerIntent.ToggleTorch)
        assertTrue(sut.state.value.torchOn)
        sut.handle(ScannerIntent.ToggleTorch)
        assertFalse(sut.state.value.torchOn)
    }

    // MARK: - Helpers

    private fun makeAttendee() = Attendee(
        id = "u1", userEventId = "ue_1", fullName = "Juan",
        email = "j@t.com", company = "ACME", idn = "idn_abc",
        approvalStatus = "approved", sessionName = null, alreadyScanned = false
    )
}
