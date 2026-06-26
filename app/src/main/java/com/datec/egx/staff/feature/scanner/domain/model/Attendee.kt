package com.datec.egx.staff.feature.scanner.domain.model

data class Attendee(
    val id: String,
    val userEventId: String,
    val fullName: String,
    val email: String,
    val company: String,
    val idn: String,
    val approvalStatus: String,
    val sessionName: String?,
    val alreadyScanned: Boolean
) {
    val isApproved: Boolean get() = approvalStatus.lowercase() == "approved"
}
