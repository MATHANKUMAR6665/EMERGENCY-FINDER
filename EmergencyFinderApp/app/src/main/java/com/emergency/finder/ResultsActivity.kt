package com.emergency.finder

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.emergency.finder.adapters.PlaceAdapter
import com.emergency.finder.models.Place
import com.emergency.finder.utils.Constants
import com.emergency.finder.utils.PlacesRepository
import kotlinx.coroutines.launch

class ResultsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var tvCount: TextView
    private lateinit var btnShowMap: Button
    private lateinit var adapter: PlaceAdapter

    private val repository = PlacesRepository()
    private var places = listOf<Place>()
    private var userLat = 0.0
    private var userLng = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        val category = intent.getStringExtra(Constants.KEY_CATEGORY) ?: return
        val label = intent.getStringExtra(Constants.KEY_CATEGORY_LABEL) ?: "Nearby"
        userLat = intent.getDoubleExtra(Constants.KEY_LAT, 0.0)
        userLng = intent.getDoubleExtra(Constants.KEY_LNG, 0.0)

        supportActionBar?.apply {
            title = label
            setDisplayHomeAsUpEnabled(true)
        }

        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        tvEmpty = findViewById(R.id.tvEmpty)
        tvCount = findViewById(R.id.tvCount)
        btnShowMap = findViewById(R.id.btnShowMap)

        adapter = PlaceAdapter(this, emptyList()) { place -> openGoogleMapsNavigation(place) }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnShowMap.setOnClickListener { if (places.isNotEmpty()) openMapActivity() }

        fetchPlaces(category)
    }

    private fun fetchPlaces(category: String) {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val result = if (category == "emergency") {
                    repository.fetchEmergencyPlaces(userLat, userLng)
                } else {
                    repository.fetchNearbyPlaces(userLat, userLng, category)
                }
                result.onSuccess { fetchedPlaces ->
                    places = fetchedPlaces
                    showLoading(false)
                    if (places.isEmpty()) {
                        tvEmpty.visibility = View.VISIBLE
                        tvEmpty.text = "No places found nearby."
                    } else {
                        tvEmpty.visibility = View.GONE
                        adapter.updatePlaces(places)
                        tvCount.text = "Found ${places.size} places nearby"
                        btnShowMap.visibility = View.VISIBLE
                    }
                }.onFailure { error ->
                    showLoading(false)
                    tvEmpty.visibility = View.VISIBLE
                    tvEmpty.text = "Error: ${error.message}\n\nCheck your API key and internet."
                }
            } catch (e: Exception) {
                showLoading(false)
                tvEmpty.visibility = View.VISIBLE
                tvEmpty.text = "Connection error. Check internet."
            }
        }
    }

    private fun openGoogleMapsNavigation(place: Place) {
        val uri = Uri.parse("google.navigation:q=${place.lat},${place.lng}&mode=d")
        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
        mapIntent.setPackage("com.google.android.apps.maps")
        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            val browserUri = Uri.parse("https://maps.google.com/?daddr=${place.lat},${place.lng}")
            startActivity(Intent(Intent.ACTION_VIEW, browserUri))
        }
    }

    private fun openMapActivity() {
        val intent = Intent(this, MapActivity::class.java).apply {
            putExtra(Constants.KEY_LAT, userLat)
            putExtra(Constants.KEY_LNG, userLng)
            putStringArrayListExtra("place_names", ArrayList(places.map { it.name }))
            putExtra("place_lats", DoubleArray(places.size) { places[it].lat })
            putExtra("place_lngs", DoubleArray(places.size) { places[it].lng })
            putStringArrayListExtra("place_distances", ArrayList(places.map { it.distanceText }))
        }
        startActivity(intent)
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        if (show) {
            recyclerView.visibility = View.GONE
            btnShowMap.visibility = View.GONE
        } else {
            recyclerView.visibility = View.VISIBLE
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
