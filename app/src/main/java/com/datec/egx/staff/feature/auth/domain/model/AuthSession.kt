package com.datec.egx.staff.feature.auth.domain.model

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long,
    val user: User
)
