package com.datec.egx.staff.feature.auth.data.repository

import com.datec.egx.staff.feature.auth.data.datasource.AuthLocalDataSource
import com.datec.egx.staff.feature.auth.data.datasource.AuthRemoteDataSource
import com.datec.egx.staff.feature.auth.data.dto.LoginRequestDTO
import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.domain.model.Credentials
import com.datec.egx.staff.feature.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val remote: AuthRemoteDataSource,
    private val local: AuthLocalDataSource
) : AuthRepository {

    override suspend fun login(credentials: Credentials): Result<AuthSession> {
        val result = remote.login(LoginRequestDTO(credentials.deviceName, credentials.password))
        return result.map { dto ->
            val session = dto.toDomain()
            local.saveSession(session)
            session
        }
    }

    override suspend fun logout() = local.clearSession()

    override suspend fun loadSession(): AuthSession? = local.loadSession()
}
