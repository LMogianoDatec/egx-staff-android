package com.datec.egx.staff.feature.events.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datec.egx.staff.feature.events.domain.usecase.FetchAssignedEventsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class EventsViewModel(
    private val fetchEvents: FetchAssignedEventsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(EventsState())
    val state: StateFlow<EventsState> = _state.asStateFlow()

    fun handle(intent: EventsIntent) {
        when (intent) {
            EventsIntent.Appeared -> load()
            EventsIntent.Retry -> load()
            EventsIntent.Refresh -> refresh()
            is EventsIntent.QueryChanged -> _state.update { it.copy(query = intent.query) }
            is EventsIntent.SelectEvent -> _state.update { it.copy(selectedEventId = intent.eventId) }
        }
    }

    private fun load() {
        _state.update { it.copy(status = EventsStatus.Loading) }
        fetch()
    }

    // Pull-to-refresh: mantiene la lista visible y muestra el spinner nativo.
    private fun refresh() {
        if (_state.value.isRefreshing) return
        _state.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            delay(800)
            fetch()
        }
    }

    private fun fetch() {
        viewModelScope.launch {
            fetchEvents().fold(
                onSuccess = { events ->
                    _state.update {
                        it.copy(status = EventsStatus.Loaded, events = events, isRefreshing = false)
                    }
                },
                onFailure = { error ->
                    _state.update {
                        if (it.events.isEmpty()) {
                            it.copy(
                                status = EventsStatus.Failure(error.message ?: "Error al cargar eventos"),
                                isRefreshing = false
                            )
                        } else {
                            // Refresh fallido con datos previos: conserva la lista.
                            it.copy(isRefreshing = false)
                        }
                    }
                }
            )
        }
    }
}
