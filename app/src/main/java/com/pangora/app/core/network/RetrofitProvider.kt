package com.pangora.app.core.network

import com.pangora.app.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object RetrofitProvider {
    val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
        isLenient = true
        // Server menolak field opsional bernilai null, jadi field kosong tidak ikut dikirim.
        explicitNulls = false
    }

    @Volatile
    var activeHostOverride: String? = null

    /**
     * Debug-only fallback: if emulator SLIRP route to 10.0.2.2 times out,
     * automatically retry against 127.0.0.1 (used with `adb reverse tcp:3000 tcp:3000`)
     * and remember it so subsequent requests incur zero timeout overhead.
     */
    private class DebugHostFallbackInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val original = chain.request()
            val override = activeHostOverride
            if (override != null && original.url.host == "10.0.2.2") {
                val rewritten = original.newBuilder()
                    .url(original.url.newBuilder().host(override).build())
                    .build()
                return chain.proceed(rewritten)
            }

            return try {
                chain.proceed(original)
            } catch (e: IOException) {
                if (original.url.host != "10.0.2.2") throw e
                val fallbackReq = original.newBuilder()
                    .url(original.url.newBuilder().host("127.0.0.1").build())
                    .build()
                val resp = chain.proceed(fallbackReq)
                activeHostOverride = "127.0.0.1"
                resp
            }
        }
    }

    fun createRetrofit(tokenVault: TokenVault, baseUrl: String = BuildConfig.API_BASE_URL): Retrofit {
        val normalizedBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }

        val okHttp = OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                // Deteksi foto bisa mencoba dua model AI, jadi butuh waktu tunggu lebih lama.
                val scan = chain.request().url.encodedPath.endsWith("/scan/detect")
                (if (scan) chain.withReadTimeout(40, TimeUnit.SECONDS) else chain).proceed(chain.request())
            }
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenVault))
            .authenticator(TokenAuthenticator(tokenVault, normalizedBase))
            .apply {
                if (BuildConfig.DEBUG) addInterceptor(DebugHostFallbackInterceptor())
            }
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(normalizedBase)
            .client(okHttp)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }
}
