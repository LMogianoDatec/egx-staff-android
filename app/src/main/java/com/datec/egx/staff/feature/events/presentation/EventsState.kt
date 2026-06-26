package com.datec.egx.staff.feature.events.presentation

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.datec.egx.staff.feature.events.domain.model.Event

@Immutable
sealed class EventsStatus {
    data object Idle : EventsStatus()
    data object Loading : EventsStatus()
    data object Loaded : EventsStatus()
    data class Failure(val message: String) : EventsStatus()
}

@Stable
data class EventsState(
    val status: EventsStatus = EventsStatus.Idle,
    val events: List<Event> = emptyList(),
    val query: String = "",
    val isRefreshing: Boolean = false,
    val selectedEventId: String? = null
) {
    val selectedEvent: Event? get() = events.find { it.id == selectedEventId }
    val isLoading: Boolean get() = status is EventsStatus.Loading && !isRefreshing
    val isEmpty: Boolean get() = status is EventsStatus.Loaded && events.isEmpty()
    val filteredEvents: List<Event>
        get() = if (query.isBlank()) events
        else events.filter { it.name.contains(query, ignoreCase = true) || it.summary.contains(query, ignoreCase = true) }
    val hasNoSearchResults: Boolean get() = query.isNotBlank() && filteredEvents.isEmpty() && events.isNotEmpty()
}
