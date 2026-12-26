package com.example.rotemboltpituach

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat

object LocationHelper {

    const val PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, PERMISSION) == PackageManager.PERMISSION_GRANTED

    /** The newest location the phone already knows, or null if there is none. */
    fun getLastKnownLocation(context: Context): Location? {
        if (!hasPermission(context)) return null

        val locationManager = context.getSystemService(LocationManager::class.java)
        return locationManager
            .getProviders(true)
            .mapNotNull { provider -> locationManager.getLastKnownLocation(provider) }
            .maxByOrNull { it.time }
    }
}
