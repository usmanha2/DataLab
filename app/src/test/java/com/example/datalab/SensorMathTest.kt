package com.example.datalab

import org.junit.Assert.assertEquals
import org.junit.Test

class SensorMathTest {

    @Test
    fun flat_pitch_and_roll_are_zero() {
        assertEquals(0.0, SensorMath.pitchDeg(0f, 0f, 9.81f), 0.1)
        assertEquals(0.0, SensorMath.rollDeg(0f, 9.81f), 0.1)
    }

    @Test
    fun top_edge_raised_30_degrees() {
        assertEquals(30.0, SensorMath.pitchDeg(0f, 4.905f, 8.496f), 0.1)
    }

    @Test
    fun right_edge_raised_30_degrees() {
        assertEquals(30.0, SensorMath.rollDeg(4.905f, 8.496f), 0.1)
    }

    @Test
    fun heading_west_is_270() {
        assertEquals(270.0, SensorMath.headingDeg((-Math.PI / 2).toFloat()), 0.1)
    }
}
