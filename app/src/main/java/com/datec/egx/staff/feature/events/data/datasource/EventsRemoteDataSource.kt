package com.datec.egx.staff.feature.events.data.datasource

import android.util.Log
import com.datec.egx.staff.core.networking.ApiClient
import com.datec.egx.staff.feature.events.data.dto.EventDTO
import retrofit2.HttpException

private const val TAG = "EventsDataSource"

class EventsRemoteDataSource(apiClient: ApiClient) {

    private val service: EventsApiService = apiClient.create()

    suspend fun fetchAssignedEvents(): Result<List<EventDTO>> {
        return try {
            val response = service.fetchAssignedEvents()
            Log.d(TAG, "OK → ${response.data.size} eventos")
            Result.success(response.data)
        } catch (e: HttpException) {
            val body = e.response()?.errorBody()?.string() ?: "sin body"
            Log.e(TAG, "HTTP ${e.code()} ${e.message()} → $body")
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e::class.simpleName} → ${e.message}")
            Result.failure(e)
        }
    }
}
