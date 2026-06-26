package com.datec.egx.staff.feature.auth.domain.usecase

import com.datec.egx.staff.feature.auth.domain.model.AuthSession
import com.datec.egx.staff.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoadSessionUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): AuthSession? = repository.loadSession()
}
