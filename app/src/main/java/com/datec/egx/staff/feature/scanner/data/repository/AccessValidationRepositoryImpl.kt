package com.datec.egx.staff.feature.scanner.data.repository

import com.datec.egx.staff.feature.scanner.data.datasource.ScannerRemoteDataSource
import com.datec.egx.staff.feature.scanner.domain.model.Attendee
import com.datec.egx.staff.feature.scanner.domain.repository.ScannerRepository

class ScannerRepositoryImpl(
    private val remote: ScannerRemoteDataSource
) : ScannerRepository {

    override suspend fun check(idn: String, sessionId: String): Attendee =
        remote.check(idn, sessionId).getOrThrow().toDomain()

    override suspend fun confirmScan(userEventId: String, eventId: String) =
        remote.confirmScan(userEventId, eventId).getOrThrow()
}
