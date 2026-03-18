package com.emergency.finder.models

data class Place(
    val placeId: String,
    val name: String,
    val address: String,
    val rating: Double,
    val lat: Double,
    val lng: Double,
    val isOpen: Boolean?,
    val phone: String? = null
) {
    var distanceMeters: Float = 0f
    val distanceText: String
        get() = if (distanceMeters >= 1000)
            String.format("%.1f km", distanceMeters / 1000)
        else
            "${distanceMeters.toInt()} m"

    val ratingText: String
        get() = if (rating > 0) "Rating: $rating" else "No rating"
}

data class PlacesResponse(
    val results: List<PlaceResult>,
    val status: String
)

data class PlaceResult(
    val place_id: String,
    val name: String,
    val vicinity: String,
    val rating: Double = 0.0,
    val geometry: Geometry,
    val opening_hours: OpeningHours?
)

data class Geometry(val location: LatLngResult)
data class LatLngResult(val lat: Double, val lng: Double)
data class OpeningHours(val open_now: Boolean)
