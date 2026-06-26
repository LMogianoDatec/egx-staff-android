package com.datec.egx.staff.feature.scanner.domain.usecase

import com.datec.egx.staff.feature.scanner.domain.model.AccessOutcome
import com.datec.egx.staff.feature.scanner.domain.model.DenialReason
import com.datec.egx.staff.feature.scanner.domain.model.ScanResult
import com.datec.egx.staff.feature.scanner.domain.repository.ScannerRepository
import com.datec.egx.staff.feature.scanner.domain.util.QRPayloadParser
import retrofit2.HttpException
import java.time.Instant

class CheckAccessUseCase(private val repository: ScannerRepository) {

    suspend operator fun invoke(rawPayload: String, sessionId: String): ScanResult {
        val now = System.currentTimeMillis()

        val idn = QRPayloadParser.extractIdn(rawPayload)
            ?: return ScanResult(
                outcome = AccessOutcome.Denied(DenialReason.InvalidQR),
                scannedAt = now,
                rawPayload = rawPayload
            )

        val exp = QRPayloadParser.extractExp(rawPayload)
        if (exp != null) {
            val expired = runCatching { Instant.parse(exp).toEpochMilli() < now }.getOrDefault(false)
            if (expired) return ScanResult(
                outcome = AccessOutcome.Denied(DenialReason.ExpiredQR),
                scannedAt = now,
                rawPayload = rawPayload
            )
        }

        return try {
            val attendee = repository.check(idn, sessionId)
            if (!attendee.isApproved) {
                val reason = if (attendee.approvalStatus.lowercase() == "rejected") {
                    DenialReason.Rejected
                } else {
                    DenialReason.Message("Inscripción pendiente de aprobación")
                }
                return ScanResult(
                    outcome = AccessOutcome.Denied(reason),
                    scannedAt = now,
                    rawPayload = rawPayload
                )
            }
            ScanResult(outcome = AccessOutcome.Granted(attendee), scannedAt = now, rawPayload = rawPayload)
        } catch (e: HttpException) {
            val reason = when (e.code()) {
                403 -> DenialReason.NotAssigned
                404 -> DenialReason.NotFound
                else -> DenialReason.Message(e.message() ?: "Error de red")
            }
            ScanResult(outcome = AccessOutcome.Denied(reason), scannedAt = now, rawPayload = rawPayload)
        } catch (e: Exception) {
            ScanResult(
                outcome = AccessOutcome.Denied(DenialReason.Message(e.message ?: "Error de red")),
                scannedAt = now,
                rawPayload = rawPayload
            )
        }
    }
}
