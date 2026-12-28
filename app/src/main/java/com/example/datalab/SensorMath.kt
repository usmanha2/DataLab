package com.example.datalab

import kotlin.math.atan2
import kotlin.math.sqrt

object SensorMath {

    fun pitchDeg(ax: Float, ay: Float, az: Float): Double {
        return Math.toDegrees(atan2(ay.toDouble(), sqrt((ax * ax + az * az).toDouble())))
    }

    fun rollDeg(ax: Float, az: Float): Double {
        return Math.toDegrees(atan2(ax.toDouble(), az.toDouble()))
    }

    fun headingDeg(azimuthRad: Float): Double {
        val deg = Math.toDegrees(azimuthRad.toDouble())
        return (deg + 360.0) % 360.0
    }

    fun lowPass(old: Float, new: Float, alpha: Float): Float {
        return alpha * old + (1 - alpha) * new
    }
}
