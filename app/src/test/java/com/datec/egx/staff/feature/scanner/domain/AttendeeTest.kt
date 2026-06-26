package com.datec.egx.staff.feature.scanner.domain

import com.datec.egx.staff.feature.scanner.domain.model.Attendee
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AttendeeTest {

    @Test
    fun `isApproved true for approved lowercase`() {
        assertTrue(makeAttendee("approved").isApproved)
    }

    @Test
    fun `isApproved true for APPROVED uppercase`() {
        assertTrue(makeAttendee("APPROVED").isApproved)
    }

    @Test
    fun `isApproved true for mixed case`() {
        assertTrue(makeAttendee("Approved").isApproved)
    }

    @Test
    fun `isApproved false for pending`() {
        assertFalse(makeAttendee("pending").isApproved)
    }

    @Test
    fun `isApproved false for rejected`() {
        assertFalse(makeAttendee("rejected").isApproved)
    }

    @Test
    fun `isApproved false for empty`() {
        assertFalse(makeAttendee("").isApproved)
    }

    private fun makeAttendee(approvalStatus: String) = Attendee(
        id = "u1",
        userEventId = "ue1",
        fullName = "Test",
        email = "t@t.com",
        company = "ACME",
        idn = "idn_1",
        approvalStatus = approvalStatus,
        sessionName = null,
        alreadyScanned = false
    )
}
