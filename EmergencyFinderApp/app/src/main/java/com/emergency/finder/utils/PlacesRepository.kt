package com.emergency.finder.utils

import com.emergency.finder.models.Place
import com.emergency.finder.models.PlaceResult

class PlacesRepository {

    private val apiService = PlacesApiService.create()

    suspend fun fetchNearbyPlaces(lat: Double, lng: Double, type: String): Result<List<Place>> {
        return try {
            val response = apiService.getNearbyPlaces(
                location = "$lat,$lng",
                radius = Constants.SEARCH_RADIUS,
                type = type,
                apiKey = Constants.API_KEY
            )
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.status == "OK") {
                    val places = body.results.map { it.toPlace(lat, lng) }.sortedBy { it.distanceMeters }
                    Result.success(places)
                } else {
                    Result.failure(Exception("API Error: ${body?.status ?: "Unknown"}"))
                }
            } else {
                Result.failure(Exception("Network error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchEmergencyPlaces(lat: Double, lng: Double): Result<List<Place>> {
        return try {
            val combined = mutableListOf<Place>()
            fetchNearbyPlaces(lat, lng, Constants.TYPE_HOSPITAL).getOrNull()?.take(3)?.let { combined.addAll(it) }
            fetchNearbyPlaces(lat, lng, Constants.TYPE_POLICE).getOrNull()?.take(3)?.let { combined.addAll(it) }
            fetchNearbyPlaces(lat, lng, Constants.TYPE_PHARMACY).getOrNull()?.take(2)?.let { combined.addAll(it) }
            Result.success(combined.sortedBy { it.distanceMeters })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun PlaceResult.toPlace(userLat: Double, userLng: Double): Place {
        val distance = LocationHelper.calculateDistance(userLat, userLng, geometry.location.lat, geometry.location.lng)
        return Place(
            placeId = place_id,
            name = name,
            address = vicinity,
            rating = rating,
            lat = geometry.location.lat,
            lng = geometry.location.lng,
            isOpen = opening_hours?.open_now
        ).also { it.distanceMeters = distance }
    }
}
