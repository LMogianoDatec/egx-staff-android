package com.datec.egx.staff.feature.auth.data.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequestDTO(
    @Json(name = "device_name") val deviceName: String,
    @Json(name = "password") val password: String
)
