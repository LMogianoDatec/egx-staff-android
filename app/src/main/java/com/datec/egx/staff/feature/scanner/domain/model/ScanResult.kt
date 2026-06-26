package com.datec.egx.staff.feature.scanner.domain.model

data class ScanResult(
    val outcome: AccessOutcome,
    val scannedAt: Long,
    val rawPayload: String
)
