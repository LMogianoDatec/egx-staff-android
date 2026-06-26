package com.datec.egx.staff.feature.events.domain.model

import java.util.Date

data class Event(
    val id: String,
    val name: String,
    val summary: String,
    val logoUrl: String?,
    val status: EventStatus,
    val assignedAt: Date?,
    val sessions: List<EventSession> = emptyList()
) {
    fun activeSession(): EventSession? =
        sessions.firstOrNull { it.accessState() == EventSession.AccessState.OpenNow }
            ?: sessions.filter { it.accessState() == EventSession.AccessState.Upcoming }
                .minByOrNull { it.accessStart ?: Date(Long.MAX_VALUE) }
}
