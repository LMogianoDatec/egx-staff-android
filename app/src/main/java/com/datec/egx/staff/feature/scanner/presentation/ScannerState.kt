package com.datec.egx.staff.feature.scanner.presentation

import androidx.compose.runtime.Immutable
import com.datec.egx.staff.feature.scanner.domain.model.ConfirmResult
import com.datec.egx.staff.feature.scanner.domain.model.ScanResult

@Immutable
sealed class ScannerPhase {
    data object Scanning : ScannerPhase()
    data object Cooldown : ScannerPhase()
    data object Processing : ScannerPhase()
    data class ShowingResult(val result: ScanResult) : ScannerPhase()
}

@Immutable
sealed class ConfirmPhase {
    data object Idle : ConfirmPhase()
    data object Loading : ConfirmPhase()
    data class Done(val result: ConfirmResult) : ConfirmPhase()
}

@Immutable
data class ScannerState(
    val phase: ScannerPhase = ScannerPhase.Scanning,
    val torchOn: Boolean = false,
    val confirm: ConfirmPhase = ConfirmPhase.Idle
)
