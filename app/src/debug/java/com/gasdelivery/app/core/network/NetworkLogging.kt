package com.gasdelivery.app.core.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

/**
 * Debug-only HTTP body logger. Compiled only into debug builds so release APKs
 * carry zero okhttp-logging bytecode or transitive classes.
 */
internal fun OkHttpClient.Builder.addDebugLogging(): OkHttpClient.Builder =
    addInterceptor(
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    )
