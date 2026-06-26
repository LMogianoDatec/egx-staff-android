package com.datec.egx.staff.feature.events.presentation

sealed class EventsIntent {
    object Appeared : EventsIntent()
    object Refresh : EventsIntent()
    object Retry : EventsIntent()
    data class QueryChanged(val query: String) : EventsIntent()
    data class SelectEvent(val eventId: String) : EventsIntent()
}
