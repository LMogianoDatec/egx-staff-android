package com.datec.egx.staff.feature.events.domain.model

enum class EventStatus {
    IN_PROGRESS, ASSIGNED, FINISHED;

    val badgeText: String
        get() = when (this) {
            IN_PROGRESS -> "En curso"
            ASSIGNED -> "Asignado"
            FINISHED -> "Finalizado"
        }
}
