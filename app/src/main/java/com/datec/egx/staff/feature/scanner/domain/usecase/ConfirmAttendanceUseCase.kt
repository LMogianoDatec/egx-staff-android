package com.datec.egx.staff.feature.scanner.domain.usecase

import com.datec.egx.staff.feature.scanner.domain.model.ConfirmResult
import com.datec.egx.staff.feature.scanner.domain.repository.ScannerRepository
import retrofit2.HttpException

class ConfirmAttendanceUseCase(private val repository: ScannerRepository) {

    suspend operator fun invoke(userEventId: String, eventId: String): ConfirmResult {
        return try {
            repository.confirmScan(userEventId, eventId)
            ConfirmResult.Registered
        } catch (e: HttpException) {
            if (e.code() == 409) ConfirmResult.AlreadyScanned
            else ConfirmResult.Failure(e.message() ?: "Error al confirmar")
        } catch (e: Exception) {
            ConfirmResult.Failure(e.message ?: "Error al confirmar")
        }
    }
}
