package com.gasdelivery.app.core.network

import okhttp3.OkHttpClient

/**
 * Release no-op: no HTTP logging interceptor is packaged in production builds.
 */
internal fun OkHttpClient.Builder.addDebugLogging(): OkHttpClient.Builder = this
