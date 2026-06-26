package com.datec.egx.staff.core.networking.interceptor

import com.datec.egx.staff.core.networking.SessionEvents
import okhttp3.Interceptor
import okhttp3.Response

class UnauthorizedInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (response.code == 401) {
            SessionEvents.notifyUnauthorized()
        }
        return response
    }
}
