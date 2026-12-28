package com.example.datalab

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.datalab.databinding.ActivityLevelBinding

class LevelActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityLevelBinding
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var rotationVector: Sensor? = null
    private val rotation = FloatArray(9)
    private val angles = FloatArray(3)
    private val gravity = FloatArray(3)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLevelBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarPadding()

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (accelerometer == null) binding.tvTilt.text = "No accelerometer"
        if (rotationVector == null) binding.tvHeading.text = "No rotation vector sensor"
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        rotationVector?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                for (i in 0..2) {
                    gravity[i] = SensorMath.lowPass(gravity[i], event.values[i], 0.8f)
                }
                showTilt(gravity[0], gravity[1], gravity[2])
            }
            Sensor.TYPE_ROTATION_VECTOR -> showHeading(event.values)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}

    private fun showTilt(ax: Float, ay: Float, az: Float) {
        val pitch = SensorMath.pitchDeg(ax, ay, az)
        val roll = SensorMath.rollDeg(ax, az)
        binding.tvTilt.text =
            "ax %.2f  ay %.2f  az %.2f\nPitch %.1f°  Roll %.1f°"
                .format(ax, ay, az, pitch, roll)
        moveBubble(pitch, roll)
    }

    private fun moveBubble(pitch: Double, roll: Double) {
        val maxShift = (binding.levelRing.width - binding.ivBubble.width) / 2f
        binding.ivBubble.translationX =
            (roll / 45.0).coerceIn(-1.0, 1.0).toFloat() * maxShift
        binding.ivBubble.translationY =
            -(pitch / 45.0).coerceIn(-1.0, 1.0).toFloat() * maxShift
    }

    private fun showHeading(values: FloatArray) {
        SensorManager.getRotationMatrixFromVector(rotation, values)
        SensorManager.getOrientation(rotation, angles)
        val heading = SensorMath.headingDeg(angles[0])
        binding.tvHeading.text = "Heading %.0f°".format(heading)
        binding.ivNeedle.rotation = -heading.toFloat()
    }
}
