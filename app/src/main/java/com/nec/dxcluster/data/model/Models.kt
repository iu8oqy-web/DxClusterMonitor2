package com.nec.dxcluster.data.model

import java.util.Date
import java.util.UUID

data class DXSpot(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Date = Date(),
    val frequency: Double = 0.0,
    val dxCall: String = "",
    val dxCountry: String = "Unknown",
    val dxFlag: String = "🏳️",
    val spotter: String = "",
    val spotterCountry: String = "Unknown",
    val spotterFlag: String = "🏳️",
    val comment: String = "",
    val band: String = "Unknown",
    val mode: String = "Unknown",
    val cluster: String = ""
)

data class DXCluster(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val host: String,
    val port: Int,
    var enabled: Boolean = true,
    var connected: Boolean = false
)

object BandUtil {
    fun fromFrequency(freq: Double): String {
        return when {
            freq in 1800.0..2000.0 -> "160m"
            freq in 3500.0..4000.0 -> "80m"
            freq in 5250.0..5450.0 -> "60m"
            freq in 7000.0..7300.0 -> "40m"
            freq in 10100.0..10150.0 -> "30m"
            freq in 14000.0..14350.0 -> "20m"
            freq in 18068.0..18168.0 -> "17m"
            freq in 21000.0..21450.0 -> "15m"
            freq in 24890.0..24990.0 -> "12m"
            freq in 28000.0..29700.0 -> "10m"
            freq in 50000.0..54000.0 -> "6m"
            freq in 144000.0..148000.0 -> "2m"
            freq in 430000.0..440000.0 -> "70cm"
            else -> "?"
        }
    }
}

object ModeUtil {
    fun fromComment(comment: String, freq: Double): String {
        val upper = comment.uppercase()
        return when {
            upper.contains("FT8") -> "FT8"
            upper.contains("FT4") -> "FT4"
            upper.contains("VARAC") -> "VarAC"
            upper.contains("RTTY") -> "RTTY"
            upper.contains("PSK") -> "PSK"
            upper.contains("JS8") -> "JS8"
            upper.contains("CW") -> "CW"
            upper.contains("SSB") || upper.contains("USB") || upper.contains("LSB") -> "SSB"
            isFT8Frequency(freq) -> "FT8"
            isCWFrequency(freq) -> "CW"
            else -> "SSB"
        }
    }

    private fun isFT8Frequency(freq: Double): Boolean {
        val ft8Freqs = listOf(1840.0, 3573.0, 7074.0, 10136.0, 14074.0, 18100.0, 21074.0, 24915.0, 28074.0, 50313.0)
        return ft8Freqs.any { kotlin.math.abs(freq - it) < 3.0 }
    }

    private fun isCWFrequency(freq: Double): Boolean {
        return freq < 7040.0 && freq > 7000.0 ||
               freq < 14070.0 && freq > 14000.0 ||
               freq < 21070.0 && freq > 21000.0
    }
}
