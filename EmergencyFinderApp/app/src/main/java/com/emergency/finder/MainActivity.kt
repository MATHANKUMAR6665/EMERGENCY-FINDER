package com.emergency.finder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.emergency.finder.utils.Constants
import com.emergency.finder.utils.LocationHelper
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var locationHelper: LocationHelper
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var btnLayout: LinearLayout
    private lateinit var btnEmergency: Button

    private var currentLat: Double = 0.0
    private var currentLng: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        locationHelper = LocationHelper(this)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)
        btnLayout = findViewById(R.id.btnLayout)
        btnEmergency = findViewById(R.id.btnEmergency)

        findViewById<Button>(R.id.btnHospital).setOnClickListener { openResults(Constants.TYPE_HOSPITAL, "Hospitals") }
        findViewById<Button>(R.id.btnFood).setOnClickListener { openResults(Constants.TYPE_FOOD, "Food & Restaurants") }
        findViewById<Button>(R.id.btnPetrol).setOnClickListener { openResults(Constants.TYPE_PETROL, "Petrol Stations") }
        findViewById<Button>(R.id.btnRepair).setOnClickListener { openResults(Constants.TYPE_REPAIR, "Repair Shops") }
        findViewById<Button>(R.id.btnPolice).setOnClickListener { openResults(Constants.TYPE_POLICE, "Police Stations") }
        findViewById<Button>(R.id.btnPharmacy).setOnClickListener { openResults(Constants.TYPE_PHARMACY, "Pharmacies") }
        btnEmergency.setOnClickListener { openEmergencyMode() }

        checkPermissionAndGetLocation()
    }

    private fun checkPermissionAndGetLocation() {
        if (locationHelper.hasLocationPermission()) {
            fetchLocation()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                Constants.LOCATION_PERMISSION_REQUEST
            )
        }
    }

    private fun fetchLocation() {
        showLoading(true)
        tvStatus.text = "Getting your location..."
        lifecycleScope.launch {
            try {
                val location = locationHelper.getCurrentLocation()
                currentLat = location.latitude
                currentLng = location.longitude
                showLoading(false)
                tvStatus.text = "Location found! Tap a category."
                btnLayout.visibility = View.VISIBLE
                btnEmergency.visibility = View.VISIBLE
            } catch (e: Exception) {
                showLoading(false)
                tvStatus.text = "Location failed. Check GPS."
                Toast.makeText(this@MainActivity, "Enable GPS and try again", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openResults(type: String, label: String) {
        if (currentLat == 0.0) {
            Toast.makeText(this, "Waiting for location...", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(this, ResultsActivity::class.java).apply {
            putExtra(Constants.KEY_CATEGORY, type)
            putExtra(Constants.KEY_CATEGORY_LABEL, label)
            putExtra(Constants.KEY_LAT, currentLat)
            putExtra(Constants.KEY_LNG, currentLng)
        }
        startActivity(intent)
    }

    private fun openEmergencyMode() {
        if (currentLat == 0.0) {
            Toast.makeText(this, "Waiting for location...", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(this, ResultsActivity::class.java).apply {
            putExtra(Constants.KEY_CATEGORY, "emergency")
            putExtra(Constants.KEY_CATEGORY_LABEL, "Emergency Services")
            putExtra(Constants.KEY_LAT, currentLat)
            putExtra(Constants.KEY_LNG, currentLng)
        }
        startActivity(intent)
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        if (show) {
            btnLayout.visibility = View.GONE
            btnEmergency.visibility = View.GONE
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == Constants.LOCATION_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchLocation()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Permission Required")
                    .setMessage("Location permission is needed to find nearby services.")
                    .setPositiveButton("Grant") { _, _ -> checkPermissionAndGetLocation() }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }
}
