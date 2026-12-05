package com.photoorganizer.location

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class PlaceSearchResult(
    val name: String,
    val displayName: String,
    val latitude: Double,
    val longitude: Double
)

suspend fun resolveCityFromMap(latitude: Double, longitude: Double): String? = withContext(Dispatchers.IO) {
    val connection = (URL(
        "https://photon.komoot.io/reverse?lat=$latitude&lon=$longitude&limit=1"
    ).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 5_000
        readTimeout = 5_000
        setRequestProperty("User-Agent", "TriPin/1.0 (Android photo organizer)")
    }

    try {
        if (connection.responseCode !in 200..299) return@withContext null
        val response = connection.inputStream.bufferedReader().use { it.readText() }
        val feature = JSONObject(response)
            .optJSONArray("features")
            ?.optJSONObject(0)
            ?: return@withContext null
        val properties = feature.optJSONObject("properties") ?: return@withContext null
        listOf("city", "town", "municipality")
            .firstNotNullOfOrNull { key -> properties.optString(key).trim().takeIf { it.isNotEmpty() } }
    } catch (_: Exception) {
        null
    } finally {
        connection.disconnect()
    }
}

suspend fun searchPlaces(
    query: String,
    latitude: Double?,
    longitude: Double?
): List<PlaceSearchResult> = withContext(Dispatchers.IO) {
    val normalizedQuery = query.trim()
    if (normalizedQuery.length < 3) return@withContext emptyList()

    val builder = Uri.parse("https://photon.komoot.io/api/").buildUpon()
        .appendQueryParameter("q", normalizedQuery)
        .appendQueryParameter("limit", "5")
    if (latitude != null && longitude != null) {
        builder.appendQueryParameter("lat", latitude.toString())
        builder.appendQueryParameter("lon", longitude.toString())
    }

    val connection = (URL(builder.build().toString()).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 5_000
        readTimeout = 5_000
        setRequestProperty("User-Agent", "TriPin/1.0 (Android photo organizer)")
    }

    try {
        if (connection.responseCode !in 200..299) return@withContext emptyList()
        val response = connection.inputStream.bufferedReader().use { it.readText() }
        val features = JSONObject(response).optJSONArray("features") ?: return@withContext emptyList()
        buildList {
            for (index in 0 until features.length()) {
                val feature = features.optJSONObject(index) ?: continue
                val properties = feature.optJSONObject("properties") ?: continue
                val coordinates = feature.optJSONObject("geometry")
                    ?.optJSONArray("coordinates") ?: continue
                val name = properties.optString("name").trim().ifEmpty {
                    properties.optString("street").trim()
                }
                if (name.isEmpty()) continue
                val displayName = listOfNotNull(
                    properties.optString("name").takeIf { it.isNotBlank() },
                    properties.optString("city").takeIf { it.isNotBlank() },
                    properties.optString("country").takeIf { it.isNotBlank() }
                ).distinct().joinToString(", ")
                add(
                    PlaceSearchResult(
                        name = name,
                        displayName = displayName,
                        longitude = coordinates.optDouble(0),
                        latitude = coordinates.optDouble(1)
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    } finally {
        connection.disconnect()
    }
}
