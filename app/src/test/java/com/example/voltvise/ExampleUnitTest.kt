package com.example.voltvise
import com.example.voltvise.model.VoltViseMathUtils

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun testResistorE24Rounding() {
        assertEquals(100, VoltViseMathUtils.getStandardResistor(100.0))
        assertEquals(150, VoltViseMathUtils.getStandardResistor(152.0))
        assertEquals(220, VoltViseMathUtils.getStandardResistor(220.0))
        assertEquals(330, VoltViseMathUtils.getStandardResistor(334.0))
    }

    @Test
    fun testResistorColorBands() {
        // 220 ohm -> Red, Red, Brown, Gold
        val bands220 = VoltViseMathUtils.getResistorColorBands(220)
        assertEquals(listOf("red", "red", "brown", "gold"), bands220)

        // 10k (10000) ohm -> Brown, Black, Orange, Gold
        val bands10k = VoltViseMathUtils.getResistorColorBands(10000)
        assertEquals(listOf("brown", "black", "orange", "gold"), bands10k)

        // 330 ohm -> Orange, Orange, Brown, Gold
        val bands330 = VoltViseMathUtils.getResistorColorBands(330)
        assertEquals(listOf("orange", "orange", "brown", "gold"), bands330)
    }
}