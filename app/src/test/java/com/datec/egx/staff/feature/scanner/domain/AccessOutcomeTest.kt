package com.datec.egx.staff.feature.scanner.domain

import com.datec.egx.staff.feature.scanner.domain.model.AccessOutcome
import com.datec.egx.staff.feature.scanner.domain.model.Attendee
import com.datec.egx.staff.feature.scanner.domain.model.DenialReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessOutcomeTest {

    // MARK: - isGranted

    @Test
    fun `Granted isGranted returns true`() {
        assertTrue(AccessOutcome.Granted(makeAttendee()).isGranted)
    }

    @Test
    fun `Denied isGranted returns false`() {
        assertFalse(AccessOutcome.Denied(DenialReason.NotFound).isGranted)
        assertFalse(AccessOutcome.Denied(DenialReason.InvalidQR).isGranted)
        assertFalse(AccessOutcome.Denied(DenialReason.NotAssigned).isGranted)
        assertFalse(AccessOutcome.Denied(DenialReason.Rejected).isGranted)
        assertFalse(AccessOutcome.Denied(DenialReason.Message("err")).isGranted)
    }

    // MARK: - DenialReason.userMessage

    @Test
    fun `InvalidQR userMessage`() {
        assertEquals("Código QR no válido", DenialReason.InvalidQR.userMessage)
    }

    @Test
    fun `NotFound userMessage`() {
        assertEquals("Usuario no encontrado", DenialReason.NotFound.userMessage)
    }

    @Test
    fun `NotAssigned userMessage`() {
        assertEquals("Escáner no asignado a este evento", DenialReason.NotAssigned.userMessage)
    }

    @Test
    fun `Rejected userMessage`() {
        assertEquals("Lo sentimos, no pudimos reservarte un lugar", DenialReason.Rejected.userMessage)
    }

    @Test
    fun `Message userMessage returns custom text`() {
        val msg = "Error personalizado"
        assertEquals(msg, DenialReason.Message(msg).userMessage)
    }

    private fun makeAttendee() = Attendee(
        id = "u1", userEventId = "ue1", fullName = "Test",
        email = "t@t.com", company = "ACME", idn = "idn_1",
        approvalStatus = "approved", sessionName = null, alreadyScanned = false
    )
}
