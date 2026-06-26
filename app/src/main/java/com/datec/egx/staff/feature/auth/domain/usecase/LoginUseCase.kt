package com.datec.egx.staff.feature.auth.domain.usecase

import com.datec.egx.staff.feature.auth.domain.errors.AuthError
import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.domain.model.Credentials
import com.datec.egx.staff.feature.auth.domain.repository.AuthRepository

class LoginUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(credentials: Credentials): Result<AuthSession> {
        if (credentials.deviceName.isBlank() || credentials.password.isBlank()) {
            return Result.failure(AuthError.EmptyFields)
        }
        return repository.login(credentials)
    }
}
