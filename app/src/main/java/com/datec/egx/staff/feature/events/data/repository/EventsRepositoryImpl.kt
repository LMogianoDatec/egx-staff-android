package com.datec.egx.staff.feature.events.data.repository

import com.datec.egx.staff.feature.events.data.datasource.EventsRemoteDataSource
import com.datec.egx.staff.feature.events.domain.model.Event
import com.datec.egx.staff.feature.events.domain.model.EventSession
import com.datec.egx.staff.feature.events.domain.repository.EventsRepository
import java.util.Date

class EventsRepositoryImpl(
    private val remote: EventsRemoteDataSource
) : EventsRepository {
    override suspend fun fetchAssignedEvents(): Result<List<Event>> =
        remote.fetchAssignedEvents().map { dtos -> dtos.map { it.toDomain()/*.withMockSessions()*/ } }
}

// TODO: eliminar cuando el API devuelva suficientes sesiones reales
private fun Event.withMockSessions(): Event {
    val now = System.currentTimeMillis()
    val h = 3_600_000L
    val extra = listOf(
        EventSession(
            id = "${id}_m1",
            name = "Acreditación y registro",
            start = Date(now - 2 * h), end = Date(now - h),
            accessStart = Date(now - 2 * h), accessEnd = Date(now - h)
        ),
        EventSession(
            id = "${id}_m2",
            name = "Desayuno & Keynote de apertura",
            start = Date(now + h), end = Date(now + 3 * h),
            accessStart = Date(now + 45 * 60_000), accessEnd = Date(now + 3 * h + 15 * 60_000)
        ),
        EventSession(
            id = "${id}_m3",
            name = "Panel de cierre & Networking",
            start = Date(now - 5 * h), end = Date(now - 3 * h),
            accessStart = Date(now - 5 * h), accessEnd = Date(now - 3 * h)
        )
    )
    return copy(sessions = sessions + extra)
}
