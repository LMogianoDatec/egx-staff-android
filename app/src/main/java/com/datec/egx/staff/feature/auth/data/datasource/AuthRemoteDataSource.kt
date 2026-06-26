package com.datec.egx.staff.feature.auth.data.datasource

import android.util.Log
import com.datec.egx.staff.core.networking.ApiClient
import com.datec.egx.staff.core.networking.failure.Failure
import com.datec.egx.staff.feature.auth.data.dto.LoginRequestDTO
import com.datec.egx.staff.feature.auth.data.dto.LoginResponseDTO

private const val TAG = "AuthDataSource"

class AuthRemoteDataSource(apiClient: ApiClient) {

    private val service: AuthApiService = apiClient.create()

    suspend fun login(request: LoginRequestDTO): Result<LoginResponseDTO> {
        return try {
            val response = service.login(request)
            Log.d(TAG, "Login OK → ${response.email}")
            Log.d(TAG, "TOKEN: ${response.token}")
            Result.success(response)
        } catch (e: Exception) {
            val failure = Failure.from(e)
            Log.e(TAG, "Login failed → ${failure.statusCode} ${failure.message}")
            Result.failure(failure)
        }
    }
}
