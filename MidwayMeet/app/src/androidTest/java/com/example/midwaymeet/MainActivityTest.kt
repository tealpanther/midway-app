package com.example.midwaymeet

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.midwaymeet.databinding.ActivityMainBinding
import com.example.midwaymeet.model.LocationData
import com.example.midwaymeet.model.UserSession
import com.example.midwaymeet.utils.LocationUtils
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*

class MainActivity : AppCompatActivity(), OnMapReadyCallback {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback
    
    private var currentUser: UserSession? = null
    private var otherUserLocation: LocationData? = null
    private var midpoint: LocationData? = null
    
    private var currentLocationMarker: Marker? = null
    private var otherLocationMarker: Marker? = null
    private var midpointMarker: Marker? = null
    
    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
        private const val LOCATION_UPDATE_INTERVAL = 5000L // 5 seconds
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        initializeUI()
        setupLocationServices()
        requestLocationPermissions()
    }
    
    private fun initializeUI() {
        // Initialize map
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
        
        // Setup buttons
        binding.btnSetTarget.setOnClickListener { showTargetLocationDialog() }
        binding.btnStartSession.setOnClickListener { startMeetingSession() }
        binding.btnStopSession.setOnClickListener { stopMeetingSession() }
    }
    
    private fun setupLocationServices() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        
        locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            LOCATION_UPDATE_INTERVAL
        ).build()
        
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    updateCurrentLocation(location)
                    calculateMidpoint()
                }
            }
        }
    }
    
    private fun requestLocationPermissions() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            startLocationUpdates()
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            startLocationUpdates()
        } else {
            Toast.makeText(this, "Location permission required", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                null
            )
        }
    }
    
    private fun updateCurrentLocation(location: Location) {
        currentUser = currentUser?.copy(
            currentLocation = LocationData(location.latitude, location.longitude)
        ) ?: UserSession(
            userId = "user_${System.currentTimeMillis()}",
            userName = "User",
            currentLocation = LocationData(location.latitude, location.longitude)
        )
        
        updateMapMarkers()
    }
    
    private fun calculateMidpoint() {
        val currentLoc = currentUser?.currentLocation
        val targetLoc = currentUser?.targetLocation ?: otherUserLocation
        
        if (currentLoc != null && targetLoc != null) {
            midpoint = LocationData(
                LocationUtils.calculateMidpoint(
                    currentLoc.latitude,
                    currentLoc.longitude,
                    targetLoc.latitude,
                    targetLoc.longitude
                ).first,
                LocationUtils.calculateMidpoint(
                    currentLoc.latitude,
                    currentLoc.longitude,
                    targetLoc.latitude,
                    targetLoc.longitude
                ).second
            )
            
            updateMidpointInfo()
            updateMapMarkers()
        }
    }
    
    private fun updateMidpointInfo() {
        midpoint?.let { mid ->
            binding.tvMidpointInfo.text = 
                "Midpoint: ${String.format("%.6f", mid.latitude)}, ${String.format("%.6f", mid.longitude)}"
            
            currentUser?.currentLocation?.let { current ->
                val distance = LocationUtils.calculateDistance(
                    current.latitude, current.longitude,
                    mid.latitude, mid.longitude
                )
                binding.tvDistanceInfo.text = "Distance to midpoint: ${String.format("%.2f", distance)} km"
            }
        }
    }
    
    private fun updateMapMarkers() {
        googleMap.clear()
        
        currentUser?.currentLocation?.let { location ->
            currentLocationMarker = googleMap.addMarker(
                MarkerOptions()
                    .position(LatLng(location.latitude, location.longitude))
                    .title("Your Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
            )
        }
        
        otherUserLocation?.let { location ->
            otherLocationMarker = googleMap.addMarker(
                MarkerOptions()
                    .position(LatLng(location.latitude, location.longitude))
                    .title("Other User")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
            )
        }
        
        midpoint?.let { mid ->
            midpointMarker = googleMap.addMarker(
                MarkerOptions()
                    .position(LatLng(mid.latitude, mid.longitude))
                    .title("Meeting Point")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
            )
            
            // Move camera to show all points
            val bounds = LatLngBounds.Builder()
            currentUser?.currentLocation?.let { 
                bounds.include(LatLng(it.latitude, it.longitude))
            }
            otherUserLocation?.let {
                bounds.include(LatLng(it.latitude, it.longitude))
            }
            bounds.include(LatLng(mid.latitude, mid.longitude))
            
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 100))
        }
    }
    
    private fun showTargetLocationDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_target_location, null)
        val etLatitude = dialogView.findViewById<EditText>(R.id.etLatitude)
        val etLongitude = dialogView.findViewById<EditText>(R.id.etLongitude)
        
        AlertDialog.Builder(this)
            .setTitle("Set Target Location")
            .setView(dialogView)
            .setPositiveButton("Set") { _, _ ->
                val lat = etLatitude.text.toString().toDoubleOrNull()
                val lon = etLongitude.text.toString().toDoubleOrNull()
                
                if (lat != null && lon != null) {
                    currentUser = currentUser?.copy(
                        targetLocation = LocationData(lat, lon)
                    )
                    otherUserLocation = LocationData(lat, lon)
                    calculateMidpoint()
                    Toast.makeText(this, "Target location set", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Invalid coordinates", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun startMeetingSession() {
        if (currentUser?.currentLocation == null) {
            Toast.makeText(this, "Waiting for your location...", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (currentUser?.targetLocation == null && otherUserLocation == null) {
            Toast.makeText(this, "Please set a target location first", Toast.LENGTH_SHORT).show()
            return
        }
        
        binding.btnStartSession.isEnabled = false
        binding.btnStopSession.isEnabled = true
        
        Toast.makeText(this, "Meeting session started", Toast.LENGTH_SHORT).show()
        // Here you would connect to your real-time server
    }
    
    private fun stopMeetingSession() {
        binding.btnStartSession.isEnabled = true
        binding.btnStopSession.isEnabled = false
        
        Toast.makeText(this, "Meeting session stopped", Toast.LENGTH_SHORT).show()
        // Here you would disconnect from your real-time server
    }
    
    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        
        // Configure map
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.uiSettings.isMyLocationButtonEnabled = true
        
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}