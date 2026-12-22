package com.pangora.app.core.location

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

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocationOrDefault(): GeoPoint {
        if (!hasLocationPermission()) return DEFAULT_USU
        return runCatching {
            val loc = fusedClient.lastLocation.await()
            if (loc != null) GeoPoint(loc.latitude, loc.longitude) else DEFAULT_USU
        }.getOrElse { DEFAULT_USU }
    }

    companion object {
        val DEFAULT_USU = GeoPoint(3.5621, 98.6565)
    }
}
