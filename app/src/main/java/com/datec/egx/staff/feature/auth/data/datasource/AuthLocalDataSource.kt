package com.datec.egx.staff.feature.auth.data.datasource

import com.datec.egx.staff.core.storage.SecureStorage
import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.domain.model.User
import javax.inject.Inject

class AuthLocalDataSource @Inject constructor(
    private val storage: SecureStorage
) {
    fun saveSession(session: AuthSession) {
        storage.accessToken = session.accessToken
        storage.refreshToken = session.refreshToken
        storage.tokenExpiresAt = session.expiresAt
        storage.userId = session.user.id
        storage.userProfileJson = "${session.user.fullName}|${session.user.email}|${session.user.role}"
    }

    fun loadSession(): AuthSession? {
        val token = storage.accessToken ?: return null
        val refresh = storage.refreshToken ?: return null
        val userId = storage.userId ?: return null
        val profile = storage.userProfileJson ?: return null
        val parts = profile.split("|")
        if (parts.size < 3) return null
        return AuthSession(
            accessToken = token,
            refreshToken = refresh,
            expiresAt = storage.tokenExpiresAt,
            user = User(id = userId, fullName = parts[0], email = parts[1], role = parts[2])
        )
    }

    fun clearSession() = storage.clear()
}
