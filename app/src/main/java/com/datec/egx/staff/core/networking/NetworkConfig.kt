package com.datec.egx.staff.core.networking

object NetworkConfig {
    val BASE_URL: String get() = com.datec.egx.staff.BuildConfig.BASE_URL
    const val TIMEOUT_CONNECT_SECONDS = 20L
    const val TIMEOUT_READ_SECONDS = 35L
    const val MAX_RETRIES = 2
}
