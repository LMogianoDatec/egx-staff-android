package com.datec.egx.staff.feature.auth.data.datasource

import com.datec.egx.staff.feature.auth.data.dto.LoginRequestDTO
import com.datec.egx.staff.feature.auth.data.dto.LoginResponseDTO
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("api/v1/mobile")
    suspend fun login(@Body request: LoginRequestDTO): LoginResponseDTO
}
