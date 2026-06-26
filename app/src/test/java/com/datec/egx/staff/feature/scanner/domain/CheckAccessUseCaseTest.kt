package com.datec.egx.staff.feature.scanner.domain

import com.datec.egx.staff.feature.scanner.domain.model.AccessOutcome
import com.datec.egx.staff.feature.scanner.domain.model.Attendee
import com.datec.egx.staff.feature.scanner.domain.model.DenialReason
import com.datec.egx.staff.feature.scanner.domain.repository.ScannerRepository
import com.datec.egx.staff.feature.scanner.domain.usecase.CheckAccessUseCase
import com.datec.egx.staff.feature.scanner.domain.util.QRPayloadParser
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class CheckAccessUseCaseTest {

    private lateinit var repository: ScannerRepository
    private lateinit var sut: CheckAccessUseCase

    @Before
    fun setUp() {
        repository = mockk()
        sut = CheckAccessUseCase(repository)
    }

    @Test
    fun `empty payload returns denied invalidQR`() = runTest {
        val result = sut("", "s1")
        assertFalse(result.outcome.isGranted)
        assertEquals(AccessOutcome.Denied(DenialReason.InvalidQR), result.outcome)
    }

    @Test
    fun `non-idn non-paseto payload returns denied invalidQR`() = runTest {
        val result = sut("random_garbage_no_dots", "s1")
        assertFalse(result.outcome.isGranted)
        assertEquals(AccessOutcome.Denied(DenialReason.InvalidQR), result.outcome)
    }

    @Test
    fun `valid idn payload with approved attendee returns granted`() = runTest {
        val attendee = makeAttendee(approvalStatus = "approved")
        coEvery { repository.check("idn_abc", "s1") } returns attendee

        val result = sut("idn_abc", "s1")

        assertTrue(result.outcome.isGranted)
        assertEquals(AccessOutcome.Granted(attendee), result.outcome)
    }

    @Test
    fun `valid idn payload with non-approved attendee returns denied with message`() = runTest {
        val attendee = makeAttendee(approvalStatus = "pending")
        coEvery { repository.check("idn_abc", "s1") } returns attendee

        val result = sut("idn_abc", "s1")

        assertFalse(result.outcome.isGranted)
        assertEquals(AccessOutcome.Denied(DenialReason.Message("Inscripción pendiente de aprobación")), result.outcome)
    }

    @Test
    fun `rejected attendee returns denied with Rejected reason`() = runTest {
        val attendee = makeAttendee(approvalStatus = "rejected")
        coEvery { repository.check("idn_abc", "s1") } returns attendee

        val result = sut("idn_abc", "s1")

        assertFalse(result.outcome.isGranted)
        assertEquals(AccessOutcome.Denied(DenialReason.Rejected), result.outcome)
    }

    @Test
    fun `rejected reason uppercase is handled`() = runTest {
        val attendee = makeAttendee(approvalStatus = "REJECTED")
        coEvery { repository.check("idn_abc", "s1") } returns attendee

        val result = sut("idn_abc", "s1")

        assertEquals(AccessOutcome.Denied(DenialReason.Rejected), result.outcome)
    }

    @Test
    fun `repository throws 403 returns denied notAssigned`() = runTest {
        coEvery { repository.check(any(), any()) } throws makeHttpException(403)

        val result = sut("idn_abc", "s1")

        assertEquals(AccessOutcome.Denied(DenialReason.NotAssigned), result.outcome)
    }

    @Test
    fun `repository throws 404 returns denied notFound`() = runTest {
        coEvery { repository.check(any(), any()) } throws makeHttpException(404)

        val result = sut("idn_abc", "s1")

        assertEquals(AccessOutcome.Denied(DenialReason.NotFound), result.outcome)
    }

    @Test
    fun `repository throws generic exception returns denied with message`() = runTest {
        coEvery { repository.check(any(), any()) } throws RuntimeException("Network error")

        val result = sut("idn_abc", "s1")

        assertTrue(result.outcome is AccessOutcome.Denied)
        val denied = result.outcome as AccessOutcome.Denied
        assertTrue(denied.reason is DenialReason.Message)
    }

    @Test
    fun `raw payload is preserved in result`() = runTest {
        coEvery { repository.check(any(), any()) } throws makeHttpException(404)

        val result = sut("idn_abc", "s1")

        assertEquals("idn_abc", result.rawPayload)
    }

    // MARK: - QR Expiry

    @Test
    fun `expired QR returns denied expiredQR without calling API`() = runTest {
        mockkObject(QRPayloadParser)
        every { QRPayloadParser.extractIdn(any()) } returns "idn_abc"
        every { QRPayloadParser.extractExp(any()) } returns "2020-01-01T00:00:00Z"

        val result = sut("fake.paseto.token", "s1")

        assertEquals(AccessOutcome.Denied(DenialReason.ExpiredQR), result.outcome)
        unmockkObject(QRPayloadParser)
    }

    @Test
    fun `non-expired QR proceeds to API and returns granted`() = runTest {
        mockkObject(QRPayloadParser)
        every { QRPayloadParser.extractIdn(any()) } returns "idn_abc"
        every { QRPayloadParser.extractExp(any()) } returns "2099-01-01T00:00:00Z"
        coEvery { repository.check("idn_abc", "s1") } returns makeAttendee()

        val result = sut("fake.paseto.token", "s1")

        assertTrue(result.outcome.isGranted)
        unmockkObject(QRPayloadParser)
    }

    @Test
    fun `payload without exp field skips expiry check and proceeds normally`() = runTest {
        val attendee = makeAttendee()
        coEvery { repository.check("idn_abc", "s1") } returns attendee

        // idn_ directo: extractExp retorna null → no hay chequeo de expiración
        val result = sut("idn_abc", "s1")

        assertTrue(result.outcome.isGranted)
    }

    @Test
    fun `malformed exp date is treated as non-expired`() = runTest {
        mockkObject(QRPayloadParser)
        every { QRPayloadParser.extractIdn(any()) } returns "idn_abc"
        every { QRPayloadParser.extractExp(any()) } returns "not-a-date"
        coEvery { repository.check("idn_abc", "s1") } returns makeAttendee()

        val result = sut("fake.paseto.token", "s1")

        // runCatching devuelve false si falla el parse → no deniega
        assertTrue(result.outcome.isGranted)
        unmockkObject(QRPayloadParser)
    }

    // MARK: - Helpers

    private fun makeAttendee(approvalStatus: String = "approved") = Attendee(
        id = "user_1",
        userEventId = "ue_1",
        fullName = "Juan Perez",
        email = "juan@test.com",
        company = "ACME",
        idn = "idn_abc",
        approvalStatus = approvalStatus,
        sessionName = "Sala A",
        alreadyScanned = false
    )

    private fun makeHttpException(code: Int): HttpException {
        val response = Response.error<Any>(code, okhttp3.ResponseBody.create(null, ""))
        return HttpException(response)
    }
}
