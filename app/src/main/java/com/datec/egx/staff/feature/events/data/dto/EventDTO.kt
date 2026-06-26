package com.datec.egx.staff.feature.events.data.dto

import com.datec.egx.staff.feature.events.domain.model.Event
import com.datec.egx.staff.feature.events.domain.model.EventSession
import com.datec.egx.staff.feature.events.domain.model.EventStatus
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.time.Instant
import java.util.Date

@JsonClass(generateAdapter = true)
data class SessionDTO(
    @Json(name = "session_id") val sessionId: String,
    @Json(name = "session_name") val sessionName: String,
    @Json(name = "session_start") val sessionStart: String? = null,
    @Json(name = "session_end") val sessionEnd: String? = null,
    @Json(name = "access_start") val accessStart: String? = null,
    @Json(name = "access_end") val accessEnd: String? = null
) {
    fun toDomain(): EventSession? {
        val start = sessionStart?.let { parseDate(it) } ?: return null
        val end = sessionEnd?.let { parseDate(it) } ?: return null
        val aStart = accessStart?.let { parseDate(it) }
        val aEnd = accessEnd?.let { parseDate(it) }
        return EventSession(
            id = sessionId,
            name = sessionName,
            start = start,
            end = end,
            accessStart = aStart,
            accessEnd = aEnd
        )
    }

    private fun parseDate(value: String): Date? = runCatching {
        Date.from(Instant.parse(value))
    }.getOrNull()
}

@JsonClass(generateAdapter = true)
data class EventDTO(
    @Json(name = "event_id") val eventId: String,
    @Json(name = "event_name") val eventName: String,
    @Json(name = "event_description") val eventDescription: String?,
    @Json(name = "logo_url") val logoUrl: String?,
    @Json(name = "status") val status: String? = null,
    @Json(name = "assigned_at") val assignedAt: String? = null,
    @Json(name = "sessions") val sessions: List<SessionDTO>? = null
) {
    fun toDomain(): Event = Event(
        id = eventId,
        name = eventName,
        summary = eventDescription ?: "",
        logoUrl = logoUrl,
        status = when (status?.lowercase()) {
            "in_progress" -> EventStatus.IN_PROGRESS
            "finished" -> EventStatus.FINISHED
            else -> EventStatus.ASSIGNED
        },
        assignedAt = assignedAt?.let { parseDate(it) },
        sessions = sessions?.mapNotNull { it.toDomain() }?.sortedBy { it.start } ?: emptyList()
    )

    private fun parseDate(value: String): Date? = runCatching {
        Date.from(Instant.parse(value))
    }.getOrNull()
}
