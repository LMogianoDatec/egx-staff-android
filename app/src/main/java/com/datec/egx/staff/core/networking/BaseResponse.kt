package com.datec.egx.staff.core.networking

import com.squareup.moshi.Json

data class BaseResponse<T>(
    @Json(name = "data") val data: T,
    @Json(name = "success") val success: Boolean = true
)
