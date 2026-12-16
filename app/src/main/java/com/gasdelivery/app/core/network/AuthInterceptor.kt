package com.gasdelivery.app.core.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Single OkHttp interceptor that attaches standard JSON headers and the
 * active Bearer token across all authenticated API calls.
 */
class AuthInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")

        val token = tokenProvider()
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
