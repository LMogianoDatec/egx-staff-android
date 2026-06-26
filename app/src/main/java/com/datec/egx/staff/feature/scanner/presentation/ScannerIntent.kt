package com.datec.egx.staff.feature.scanner.presentation

sealed class ScannerIntent {
    object Start : ScannerIntent()
    object Stop : ScannerIntent()
    object ToggleTorch : ScannerIntent()
    data class QRDetected(val payload: String) : ScannerIntent()
    object ConfirmAttendance : ScannerIntent()
    object DismissResult : ScannerIntent()
}
