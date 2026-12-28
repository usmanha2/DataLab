package com.example.datalab

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.datalab.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarPadding()

        showSensors()

        binding.btnLight.setOnClickListener {
            startActivity(Intent(this, LightActivity::class.java))
        }

        binding.btnLevel.setOnClickListener {
            startActivity(Intent(this, LevelActivity::class.java))
        }

        binding.btnLogger.setOnClickListener {
            startActivity(Intent(this, LoggerActivity::class.java))
        }
    }

    private fun showSensors() {
        val sm = getSystemService(SENSOR_SERVICE) as SensorManager
        val sensors: List<Sensor> = sm.getSensorList(Sensor.TYPE_ALL)

        val list = sensors.joinToString("\n\n") { s ->
            "${s.name}\nType: ${s.stringType}\n" +
                "Max range: ${s.maximumRange}\n" +
                "Resolution: ${s.resolution}\nPower: ${s.power} mA"
        }
        binding.tvOutput.text = "Sensor count: ${sensors.size}\n\n$list"
    }
}
