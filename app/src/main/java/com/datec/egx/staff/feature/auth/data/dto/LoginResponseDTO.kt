package com.datec.egx.staff.feature.auth.data.dto

import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.domain.model.User
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.time.Instant

@JsonClass(generateAdapter = true)
data class LoginResponseDTO(
    @Json(name = "token") val token: String,
    @Json(name = "email") val email: String,
    @Json(name = "id") val id: String,
    @Json(name = "duration") val duration: String?
) {
    fun toDomain(): AuthSession = AuthSession(
        accessToken = token,
        refreshToken = "",
        expiresAt = parseDuration(duration),
        user = User(id = id, email = email, fullName = email, role = "scanner")
    )

    private fun parseDuration(raw: String?): Long {
        if (raw == null) return defaultExpiry()
        return runCatching { Instant.parse(raw).toEpochMilli() }.getOrElse { defaultExpiry() }
    }

    private fun defaultExpiry() = System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L
}
