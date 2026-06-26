package com.datec.egx.staff.feature.scanner.data.datasource

import android.util.Log
import com.datec.egx.staff.core.networking.ApiClient
import com.datec.egx.staff.feature.scanner.data.dto.CheckResponseDTO
import com.datec.egx.staff.feature.scanner.data.dto.ScanRequestDTO
import retrofit2.HttpException

private const val TAG = "ScannerDataSource"

class ScannerRemoteDataSource(apiClient: ApiClient) {

    private val service: ScannerApiService = apiClient.create()

    suspend fun check(idn: String, sessionId: String): Result<CheckResponseDTO> {
        return try {
            val response = service.check(idn, sessionId)
            Log.d(TAG, "check OK → ${response.data.userId}")
            Result.success(response.data)
        } catch (e: HttpException) {
            val body = e.response()?.errorBody()?.string() ?: "sin body"
            Log.e(TAG, "check HTTP ${e.code()} → $body")
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "check error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun confirmScan(userEventId: String, eventId: String): Result<Unit> {
        return try {
            val response = service.confirmScan(
                ScanRequestDTO(
                    userEventId = userEventId,
                    eventId = eventId,
                    scanMethod = "qr",
                    deviceId = "scanner-android",
                    notes = ""
                )
            )
            if (response.isSuccessful) {
                Log.d(TAG, "confirmScan OK")
                Result.success(Unit)
            } else {
                val body = response.errorBody()?.string() ?: "sin body"
                Log.e(TAG, "confirmScan HTTP ${response.code()} → $body")
                Result.failure(HttpException(response))
            }
        } catch (e: HttpException) {
            val body = e.response()?.errorBody()?.string() ?: "sin body"
            Log.e(TAG, "confirmScan HTTP ${e.code()} → $body")
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "confirmScan error: ${e.message}")
            Result.failure(e)
        }
    }
}
