package com.pangora.app.core.location

import java.util.Locale
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.google.android.gms.location.Priority
import android.location.Geocoder
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

data class GeoPoint(val lat: Double, val lng: Double)

class LocationHelper(private val context: Context) {
    private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(context) }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    /** Titik GPS terkini, atau null kalau izin belum ada atau posisi tidak didapat. */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): GeoPoint? {
        if (!hasLocationPermission()) return null
        return runCatching {
            val fresh = withTimeoutOrNull(8_000) {
                fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await()
            }
            (fresh ?: fusedClient.lastLocation.await())?.let { GeoPoint(it.latitude, it.longitude) }
        }.getOrNull()
    }

    /** Nama jalan dan wilayah untuk sebuah titik; null kalau layanan alamat tidak tersedia. */
    @Suppress("DEPRECATION")
    suspend fun describe(point: GeoPoint): Pair<String, String>? = withContext(Dispatchers.IO) {
        runCatching {
            val found = Geocoder(context, Locale.forLanguageTag("id-ID")).getFromLocation(point.lat, point.lng, 1)?.firstOrNull()
                ?: return@runCatching null
            val label = found.thoroughfare ?: found.subLocality ?: found.locality ?: return@runCatching null
            val area = listOfNotNull(found.subLocality, found.locality, found.subAdminArea).distinct().joinToString(", ")
            label to area.ifBlank { label }
        }.getOrNull()
    }

    /** Mencari titik peta dari alamat yang diketik; null kalau tidak ditemukan. */
    @Suppress("DEPRECATION")
    suspend fun findAddress(address: String): GeoPoint? = withContext(Dispatchers.IO) {
        runCatching {
            Geocoder(context, Locale.forLanguageTag("id-ID")).getFromLocationName(address, 1)?.firstOrNull()
                ?.let { GeoPoint(it.latitude, it.longitude) }
        }.getOrNull()
    }

    companion object {
        val DEFAULT_USU = GeoPoint(3.5621, 98.6565)
    }
}
