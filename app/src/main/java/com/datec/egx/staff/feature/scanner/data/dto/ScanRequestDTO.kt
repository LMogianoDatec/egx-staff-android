package com.datec.egx.staff.feature.scanner.data.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ScanRequestDTO(
    @Json(name = "user_event_id") val userEventId: String,
    @Json(name = "event_id") val eventId: String,
    @Json(name = "scan_method") val scanMethod: String,
    @Json(name = "device_id") val deviceId: String,
    @Json(name = "notes") val notes: String
)
