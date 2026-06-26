package com.datec.egx.staff.core.navigation

import kotlinx.serialization.Serializable

object Route {
    @Serializable data object Events
    @Serializable data object Sessions
    @Serializable data class Scanner(val eventId: String, val sessionId: String)
}
