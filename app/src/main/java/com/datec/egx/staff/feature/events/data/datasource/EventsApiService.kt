package com.datec.egx.staff.feature.events.data.datasource

import com.datec.egx.staff.core.networking.BaseResponse
import com.datec.egx.staff.feature.events.data.dto.EventDTO
import retrofit2.http.GET

interface EventsApiService {
    @GET("api/v1/scanner/events")
    suspend fun fetchAssignedEvents(): BaseResponse<List<EventDTO>>
}
