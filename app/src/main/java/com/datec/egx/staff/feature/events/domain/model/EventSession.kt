package com.datec.egx.staff.feature.events.domain.model

import java.util.Date

data class EventSession(
    val id: String,
    val name: String,
    val start: Date,
    val end: Date,
    val accessStart: Date?,
    val accessEnd: Date?
) {
    enum class AccessState { OpenNow, Upcoming, Closed, Unknown }

    fun accessState(): AccessState {
        if (accessStart == null || accessEnd == null) return AccessState.Unknown
        val now = Date()
        return when {
            now.before(accessStart) -> AccessState.Upcoming
            now.after(accessEnd) -> AccessState.Closed
            else -> AccessState.OpenNow
        }
    }

    fun isScannable(): Boolean {
        val state = accessState()
        return state == AccessState.OpenNow || state == AccessState.Unknown
    }
}
