package com.datec.egx.staff.feature.scanner.data.datasource

import com.datec.egx.staff.core.networking.BaseResponse
import com.datec.egx.staff.feature.scanner.data.dto.CheckResponseDTO
import com.datec.egx.staff.feature.scanner.data.dto.ScanRequestDTO
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ScannerApiService {
    @GET("api/v1/scanner/v2/check/{idn}")
    suspend fun check(
        @Path("idn") idn: String,
        @Query("session_id") sessionId: String
    ): BaseResponse<CheckResponseDTO>

    @POST("api/v1/scanner/scan")
    suspend fun confirmScan(@Body request: ScanRequestDTO): Response<ResponseBody>
}
