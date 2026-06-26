package com.datec.egx.staff.feature.scanner.domain.model

sealed class AccessOutcome {
    data class Granted(val attendee: Attendee) : AccessOutcome()
    data class Denied(val reason: DenialReason) : AccessOutcome()

    val isGranted: Boolean get() = this is Granted
}

sealed class DenialReason {
    object InvalidQR : DenialReason()
    object ExpiredQR : DenialReason()
    object NotFound : DenialReason()
    object NotAssigned : DenialReason()
    object Rejected : DenialReason()
    data class Message(val text: String) : DenialReason()

    val userMessage: String
        get() = when (this) {
            is InvalidQR -> "Código QR no válido"
            is ExpiredQR -> "Este código QR ha vencido."
            is NotFound -> "Usuario no encontrado"
            is NotAssigned -> "Escáner no asignado a este evento"
            is Rejected -> "Lo sentimos, no pudimos reservarte un lugar"
            is Message -> text
        }
}
