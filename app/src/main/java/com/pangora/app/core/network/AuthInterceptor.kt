package com.pangora.app.core.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

class AuthInterceptor(private val tokenVault: TokenVault) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = tokenVault.getAccessToken()
        if (token.isNullOrBlank() || original.header("Authorization") != null) {
            return chain.proceed(original)
        }
        val req = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(req)
    }
}

class TokenAuthenticator(
    private val tokenVault: TokenVault,
    private val baseUrl: String
) : Authenticator {
    private val json = Json { ignoreUnknownKeys = true }
    private val refreshClient = OkHttpClient()

    private fun refreshBaseUrl(): String =
        RetrofitProvider.activeHostOverride?.let { baseUrl.replace("10.0.2.2", it) } ?: baseUrl

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.header("X-Retry-Auth") != null) return null
        val path = response.request.url.encodedPath
        if (path.contains("/auth/login") || path.contains("/auth/refresh")) return null

        val refreshToken = tokenVault.getRefreshToken() ?: return null
        return synchronized(this) {
            val currentAccess = tokenVault.getAccessToken()
            val reqAuth = response.request.header("Authorization")
            if (!currentAccess.isNullOrBlank() && reqAuth != "Bearer $currentAccess") {
                return@synchronized response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccess")
                    .header("X-Retry-Auth", "1")
                    .build()
            }

            val body = """{"refreshToken":"$refreshToken"}"""
                .toRequestBody("application/json".toMediaType())
            val refreshReq = Request.Builder()
                .url("${refreshBaseUrl().trimEnd('/')}/auth/refresh")
                .post(body)
                .build()

            val refreshResp = runCatching { refreshClient.newCall(refreshReq).execute() }.getOrNull()
                ?: return@synchronized null
            refreshResp.use { r ->
                if (!r.isSuccessful) {
                    // Hanya penolakan dari server yang mengakhiri sesi, bukan gangguan sementara.
                    if (r.code in 400..499) tokenVault.clear()
                    return@synchronized null
                }
                val text = r.body?.string().orEmpty()
                val obj = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull()
                    ?: return@synchronized null
                val newAccess = obj["accessToken"]?.jsonPrimitive?.content ?: return@synchronized null
                val newRefresh = obj["refreshToken"]?.jsonPrimitive?.content ?: refreshToken
                tokenVault.saveTokens(newAccess, newRefresh)
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccess")
                    .header("X-Retry-Auth", "1")
                    .build()
            }
        }
    }
}
