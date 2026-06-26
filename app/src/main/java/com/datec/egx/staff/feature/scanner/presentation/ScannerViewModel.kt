package com.datec.egx.staff.feature.scanner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datec.egx.staff.feature.scanner.domain.model.AccessOutcome
import com.datec.egx.staff.feature.scanner.domain.usecase.CheckAccessUseCase
import com.datec.egx.staff.feature.scanner.domain.usecase.ConfirmAttendanceUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ScannerViewModel(
    private val checkAccess: CheckAccessUseCase,
    private val confirmAttendance: ConfirmAttendanceUseCase,
    private val eventId: String,
    private val sessionId: String
) : ViewModel() {

    private val _state = MutableStateFlow(ScannerState())
    val state: StateFlow<ScannerState> = _state.asStateFlow()

    fun handle(intent: ScannerIntent) {
        when (intent) {
            ScannerIntent.Start -> _state.update { it.copy(phase = ScannerPhase.Scanning) }
            ScannerIntent.Stop -> Unit
            ScannerIntent.ToggleTorch -> _state.update { it.copy(torchOn = !it.torchOn) }
            is ScannerIntent.QRDetected -> processQR(intent.payload)
            ScannerIntent.ConfirmAttendance -> confirmCurrentAttendee()
            ScannerIntent.DismissResult -> startCooldown()
        }
    }

    private fun startCooldown() {
        _state.update { it.copy(phase = ScannerPhase.Cooldown, confirm = ConfirmPhase.Idle) }
        viewModelScope.launch {
            delay(1_500L)
            _state.update { it.copy(phase = ScannerPhase.Scanning) }
        }
    }

    private fun processQR(payload: String) {
        if (_state.value.phase !is ScannerPhase.Scanning) return
        _state.update { it.copy(phase = ScannerPhase.Processing, confirm = ConfirmPhase.Idle) }
        viewModelScope.launch {
            val result = checkAccess(payload, sessionId)
            _state.update { it.copy(phase = ScannerPhase.ShowingResult(result)) }
        }
    }

    private fun confirmCurrentAttendee() {
        val phase = _state.value.phase as? ScannerPhase.ShowingResult ?: return
        val attendee = (phase.result.outcome as? AccessOutcome.Granted)?.attendee ?: return
        if (_state.value.confirm is ConfirmPhase.Loading) return

        _state.update { it.copy(confirm = ConfirmPhase.Loading) }
        viewModelScope.launch {
            val result = confirmAttendance(attendee.userEventId, eventId)
            _state.update { it.copy(confirm = ConfirmPhase.Done(result)) }
        }
    }
}
