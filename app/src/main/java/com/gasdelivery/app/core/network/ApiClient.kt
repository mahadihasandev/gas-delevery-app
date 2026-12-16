package com.gasdelivery.app.core.network

import com.gasdelivery.app.core.common.dispatcher.DispatcherProvider
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Reusable HTTP client wrapping OkHttp + kotlinx.serialization + SafeApiCall.
 * All feature remote data sources share these typed request methods without
 * duplicating request building, JSON serialization, or error mapping.
 */
class ApiClient(
    @PublishedApi internal val okHttpClient: OkHttpClient,
    @PublishedApi internal val json: Json,
    @PublishedApi internal val dispatchers: DispatcherProvider,
    @PublishedApi internal val baseUrl: String = ApiConfig.baseUrl,
    private val onUnauthorized: (suspend () -> Unit)? = null,
    @PublishedApi internal val isNetworkAvailable: () -> Boolean = { true }
) {
    @PublishedApi
    internal val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend inline fun <reified Res> get(
        path: String,
        queryParams: Map<String, String> = emptyMap()
    ): AppResult<Res> = request(
        method = "GET",
        path = path,
        queryParams = queryParams,
        bodyJson = null
    )

    suspend inline fun <reified Res> post(path: String): AppResult<Res> = request(
        method = "POST",
        path = path,
        bodyJson = null
    )

    suspend inline fun <reified Req, reified Res> post(
        path: String,
        body: Req
    ): AppResult<Res> = request(
        method = "POST",
        path = path,
        bodyJson = json.encodeToString(body)
    )

    suspend inline fun <reified Req, reified Res> put(
        path: String,
        body: Req
    ): AppResult<Res> = request(
        method = "PUT",
        path = path,
        bodyJson = json.encodeToString(body)
    )

    suspend inline fun <reified Res> patch(path: String): AppResult<Res> =
        request(method = "PATCH", path = path, bodyJson = null)

    suspend inline fun <reified Res> delete(path: String): AppResult<Res> =
        request(method = "DELETE", path = path, bodyJson = null)

    suspend inline fun <reified Res> request(
        method: String,
        path: String,
        queryParams: Map<String, String> = emptyMap(),
        bodyJson: String?
    ): AppResult<Res> = withContext(dispatchers.io) {
        val urlBuilder = (baseUrl + path.trimStart('/')).toHttpUrl().newBuilder()
        queryParams.forEach { (key, value) ->
            urlBuilder.addQueryParameter(key, value)
        }
        val requestBody = when {
            bodyJson != null -> bodyJson.toRequestBody(jsonMediaType)
            method == "POST" || method == "PUT" || method == "PATCH" -> ByteArray(0).toRequestBody(null)
            else -> null
        }
        val request = Request.Builder()
            .url(urlBuilder.build())
            .method(method, requestBody)
            .build()

        val result = SafeApiCall.execute(
            json = json,
            isNetworkAvailable = isNetworkAvailable,
            call = { okHttpClient.newCall(request).execute() },
            decode = { raw -> json.decodeFromString<Res>(raw) }
        )
        notifyUnauthorizedIfNeeded(result)
        result
    }

    @PublishedApi
    internal suspend fun notifyUnauthorizedIfNeeded(result: AppResult<*>) {
        if (result is AppResult.Error && result.error == AppError.Unauthorized) {
            onUnauthorized?.invoke()
        }
    }
}
