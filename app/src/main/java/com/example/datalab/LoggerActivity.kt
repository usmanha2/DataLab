package com.example.datalab

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.datalab.databinding.ActivityLoggerBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlin.math.sqrt

class LoggerActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityLoggerBinding
    private lateinit var sensorManager: SensorManager
    private lateinit var locationClient: FusedLocationProviderClient
    private var accelerometer: Sensor? = null

    private val readings = mutableListOf<Reading>()
    private var lastAccelMs = 0L

    private val askLocation = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result -> startLogging(withLocation = result.values.any { it }) }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val loc = result.lastLocation ?: return
            addReading("lat", loc.latitude)
            addReading("lon", loc.longitude)
            addReading("acc_m", loc.accuracy.toDouble())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoggerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarPadding()

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        locationClient = LocationServices.getFusedLocationProviderClient(this)
        if (accelerometer == null) binding.tvStatus.text = "No accelerometer"

        binding.btnStart.setOnClickListener { onStartClicked() }
        binding.btnStop.setOnClickListener { stopLogging() }
    }

    override fun onPause() {
        super.onPause()
        stopLogging()
    }

    private fun onStartClicked() {
        if (hasLocationPermission()) {
            startLogging(withLocation = true)
        } else {
            showRationale()
        }
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    private fun showRationale() {
        AlertDialog.Builder(this)
            .setTitle("Why is location needed?")
            .setMessage(
                "Location is logged with acceleration. " +
                    "The data stays on this phone."
            )
            .setPositiveButton("Continue") { _, _ ->
                askLocation.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
            .setNegativeButton("Without location") { _, _ ->
                startLogging(withLocation = false)
            }
            .show()
    }

    @SuppressLint("MissingPermission")
    private fun startLogging(withLocation: Boolean) {
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        if (withLocation) {
            val request = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 5_000L
            ).build()
            locationClient.requestLocationUpdates(
                request, locationCallback, Looper.getMainLooper()
            )
        }
        binding.tvStatus.text = when {
            accelerometer == null && withLocation -> "No accelerometer (logging location only)"
            accelerometer == null -> "No accelerometer"
            withLocation -> "Logging acceleration and location"
            else -> "Logging acceleration only"
        }
    }

    private fun stopLogging() {
        sensorManager.unregisterListener(this)
        locationClient.removeLocationUpdates(locationCallback)
        binding.tvStatus.text = "Stopped: ${readings.size} readings"
    }

    override fun onSensorChanged(event: SensorEvent) {
        val now = System.currentTimeMillis()
        if (now - lastAccelMs < 1_000L) return
        lastAccelMs = now
        val ax = event.values[0]
        val ay = event.values[1]
        val az = event.values[2]
        val magnitude = sqrt((ax * ax + ay * ay + az * az).toDouble())
        addReading("accel", magnitude)
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}

    private fun addReading(type: String, value: Double) {
        readings.add(Reading(System.currentTimeMillis(), type, value))
        binding.tvLog.text = readings.takeLast(20).reversed()
            .joinToString("\n") { "${it.time}  ${it.type}  %.5f".format(it.value) }
    }
}
