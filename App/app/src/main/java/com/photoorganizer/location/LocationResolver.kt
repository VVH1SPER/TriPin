package com.photoorganizer.location

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class PlaceSuggestion(
    val name: String,
    val locality: String?
)

suspend fun resolveCity(
    context: Context,
    latitude: Double,
    longitude: Double
): String? = withContext(Dispatchers.IO) {
    resolveCityFromMap(latitude, longitude)?.let { return@withContext it }
    if (!Geocoder.isPresent()) return@withContext null

    try {
        @Suppress("DEPRECATION")
        Geocoder(context, Locale.getDefault())
            .getFromLocation(latitude, longitude, 1)
            ?.firstOrNull()
            ?.locality
            ?.takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

suspend fun resolvePlaceSuggestion(
    context: Context,
    latitude: Double,
    longitude: Double
): PlaceSuggestion? = withContext(Dispatchers.IO) {
    if (!Geocoder.isPresent()) return@withContext null

    try {
        @Suppress("DEPRECATION")
        val address = Geocoder(context, Locale.getDefault())
            .getFromLocation(latitude, longitude, 1)
            ?.firstOrNull()
            ?: return@withContext null

        val name = address.featureName?.trim()?.takeIf { it.isNotBlank() }
            ?: address.premises?.trim()?.takeIf { it.isNotBlank() }
        val locality = address.locality?.trim()?.takeIf { it.isNotBlank() }

        if (
            name == null ||
            name.equals(locality, ignoreCase = true) ||
            name.matches(Regex("^\\d+[\\s-]*[A-Za-zА-Яа-я]?$") )
        ) {
            null
        } else {
            PlaceSuggestion(name = name, locality = locality)
        }
    } catch (_: Exception) {
        null
    }
}
