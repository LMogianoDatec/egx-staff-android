package com.datec.egx.staff.feature.auth.domain.repository

import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.domain.model.Credentials

interface AuthRepository {
    suspend fun login(credentials: Credentials): Result<AuthSession>
    suspend fun logout()
    suspend fun loadSession(): AuthSession?
}
