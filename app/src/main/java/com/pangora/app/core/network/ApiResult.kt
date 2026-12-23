package com.pangora.app.core.network

import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val message: String, val code: Int? = null, val cause: Throwable? = null) : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val raw = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        val msg = extractErrorMessage(raw) ?: "Permintaan gagal (${e.code()})"
        ApiResult.Error(msg, code = e.code(), cause = e)
    } catch (e: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi internetmu.", cause = e)
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan.", cause = e)
    }
}

private fun extractErrorMessage(jsonBody: String?): String? {
    if (jsonBody.isNullOrBlank()) return null
    val regex = """"error"\s*:\s*"([^"]+)"""".toRegex()
    return regex.find(jsonBody)?.groupValues?.getOrNull(1)
}

/** Server tidak terjangkau, jadi permintaan boleh dicoba lagi nanti. */
val ApiResult.Error.isOffline: Boolean get() = cause is IOException && code == null
