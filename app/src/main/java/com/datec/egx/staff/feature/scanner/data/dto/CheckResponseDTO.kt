package com.datec.egx.staff.feature.scanner.data.dto

import com.datec.egx.staff.feature.scanner.domain.model.Attendee
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CheckResponseDTO(
    @Json(name = "user_id") val userId: String,
    @Json(name = "user_name") val userName: String?,
    @Json(name = "user_lastname") val userLastname: String?,
    @Json(name = "user_email") val userEmail: String?,
    @Json(name = "user_company") val userCompany: String?,
    @Json(name = "idn") val idn: String?,
    @Json(name = "user_event_id") val userEventId: String,
    @Json(name = "approval_status") val approvalStatus: String?,
    @Json(name = "session_id") val sessionId: String?,
    @Json(name = "session_name") val sessionName: String?,
    @Json(name = "already_scanned") val alreadyScanned: Boolean?
) {
    fun toDomain(): Attendee {
        val fullName = listOfNotNull(
            userName?.trim()?.takeIf { it.isNotEmpty() },
            userLastname?.trim()?.takeIf { it.isNotEmpty() }
        ).joinToString(" ").ifEmpty { userEmail ?: "Invitado" }

        return Attendee(
            id = userId,
            userEventId = userEventId,
            fullName = fullName,
            email = userEmail ?: "",
            company = userCompany ?: "",
            idn = idn ?: "",
            approvalStatus = approvalStatus ?: "",
            sessionName = sessionName,
            alreadyScanned = alreadyScanned ?: false
        )
    }
}
