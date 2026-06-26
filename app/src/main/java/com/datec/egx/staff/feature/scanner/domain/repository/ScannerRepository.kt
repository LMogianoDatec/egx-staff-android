package com.datec.egx.staff.feature.scanner.domain.repository

import com.datec.egx.staff.feature.scanner.domain.model.Attendee

interface ScannerRepository {
    suspend fun check(idn: String, sessionId: String): Attendee
    suspend fun confirmScan(userEventId: String, eventId: String)
}
