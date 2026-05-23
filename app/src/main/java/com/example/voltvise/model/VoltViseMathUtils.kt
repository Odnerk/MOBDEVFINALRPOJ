package com.example.voltvise.model

object VoltViseMathUtils {

    fun getStandardResistor(target: Double): Int {
        if (target <= 0) return 0
        val power = Math.floor(Math.log10(target)).toInt()
        val normalized = target / Math.pow(10.0, power.toDouble())

        val e24 = doubleArrayOf(
            1.0, 1.1, 1.2, 1.3, 1.5, 1.6, 1.8, 2.0, 2.2, 2.4, 2.7, 3.0,
            3.3, 3.6, 3.9, 4.3, 4.7, 5.1, 5.6, 6.2, 6.8, 7.5, 8.2, 9.1
        )
        var minDiff = Double.MAX_VALUE
        var bestVal = e24[0]

        for (std in e24) {
            val diff = Math.abs(normalized - std)
            if (diff < minDiff) {
                minDiff = diff
                bestVal = std
            }
        }
        val finalVal = bestVal * Math.pow(10.0, power.toDouble())
        return Math.round(finalVal).toInt()
    }

    fun getResistorColorBands(ohms: Int): List<String> {
        if (ohms <= 0) return listOf("black", "black", "black", "gold")
        var sig = ohms.toDouble()
        var multiplier = 0
        while (sig >= 100) {
            sig /= 10.0
            multiplier++
        }
        val roundedSig = Math.round(sig).toInt()
        val digit1 = roundedSig / 10
        val digit2 = roundedSig % 10
        val colors = arrayOf("black", "brown", "red", "orange", "yellow", "green", "blue", "violet", "grey", "white")

        val band1 = if (digit1 in 0..9) colors[digit1] else "black"
        val band2 = if (digit2 in 0..9) colors[digit2] else "black"

        val multColor = when (multiplier) {
            0 -> "black"   // x1
            1 -> "brown"   // x10
            2 -> "red"     // x100
            3 -> "orange"  // x1k
            4 -> "yellow"  // x10k
            5 -> "green"   // x100k
            6 -> "blue"    // x1M
            else -> "black"
        }
        return listOf(band1, band2, multColor, "gold")
    }
}
