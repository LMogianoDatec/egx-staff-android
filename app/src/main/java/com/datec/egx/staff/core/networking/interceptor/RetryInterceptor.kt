package com.datec.egx.staff.core.networking.interceptor

import com.datec.egx.staff.core.networking.NetworkConfig
import okhttp3.Interceptor
import okhttp3.Response
class RetryInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var attempt = 0
        var lastException: Exception? = null
        var response: Response? = null

        while (attempt <= NetworkConfig.MAX_RETRIES) {
            try {
                if (attempt > 0) response?.close()
                response = chain.proceed(chain.request())
                if (response.isSuccessful) return response
                if (response.code in 400..499) return response // client errors no retry
                attempt++
                if (attempt <= NetworkConfig.MAX_RETRIES) {
                    Thread.sleep((500L * (1 shl (attempt - 1))).coerceAtMost(4000L))
                    response.close()
                }
            } catch (e: Exception) {
                lastException = e
                attempt++
                if (attempt <= NetworkConfig.MAX_RETRIES) {
                    Thread.sleep((500L * (1 shl (attempt - 1))).coerceAtMost(4000L))
                }
            }
        }
        return response ?: throw lastException ?: Exception("Request failed after ${NetworkConfig.MAX_RETRIES} retries")
    }
}
