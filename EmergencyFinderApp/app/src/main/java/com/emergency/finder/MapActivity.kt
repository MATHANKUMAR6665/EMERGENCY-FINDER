package com.emergency.finder

import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.emergency.finder.utils.Constants
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap
    private var userLat = 0.0
    private var userLng = 0.0
    private var placeNames = listOf<String>()
    private var placeLats = doubleArrayOf()
    private var placeLngs = doubleArrayOf()
    private var placeDistances = listOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        supportActionBar?.apply {
            title = "Map View"
            setDisplayHomeAsUpEnabled(true)
        }

        userLat = intent.getDoubleExtra(Constants.KEY_LAT, 0.0)
        userLng = intent.getDoubleExtra(Constants.KEY_LNG, 0.0)
        placeNames = intent.getStringArrayListExtra("place_names") ?: emptyList()
        placeLats = intent.getDoubleArrayExtra("place_lats") ?: doubleArrayOf()
        placeLngs = intent.getDoubleArrayExtra("place_lngs") ?: doubleArrayOf()
        placeDistances = intent.getStringArrayListExtra("place_distances") ?: emptyList()

        val mapFragment = supportFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        val userLatLng = LatLng(userLat, userLng)

        googleMap.addMarker(
            MarkerOptions()
                .position(userLatLng)
                .title("You are here")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
        )

        googleMap.addCircle(
            CircleOptions()
                .center(userLatLng)
                .radius(Constants.SEARCH_RADIUS.toDouble())
                .strokeColor(Color.parseColor("#4285F4"))
                .fillColor(Color.parseColor("#204285F4"))
                .strokeWidth(2f)
        )

        val boundsBuilder = LatLngBounds.Builder()
        boundsBuilder.include(userLatLng)

        for (i in placeNames.indices) {
            if (i < placeLats.size && i < placeLngs.size) {
                val placeLatLng = LatLng(placeLats[i], placeLngs[i])
                val distance = if (i < placeDistances.size) placeDistances[i] else ""
                googleMap.addMarker(
                    MarkerOptions()
                        .position(placeLatLng)
                        .title(placeNames[i])
                        .snippet("Distance: $distance")
                        .icon(BitmapDescriptorFactory.defaultMarker(
                            if (i == 0) BitmapDescriptorFactory.HUE_GREEN
                            else BitmapDescriptorFactory.HUE_RED
                        ))
                )
                boundsBuilder.include(placeLatLng)
            }
        }

        try {
            val bounds = boundsBuilder.build()
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150))
        } catch (e: Exception) {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 13f))
        }

        try { googleMap.isMyLocationEnabled = true } catch (e: SecurityException) {}

        googleMap.setOnMarkerClickListener { marker ->
            marker.showInfoWindow()
            true
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
