package com.nec.dxcluster.util

object CallsignUtils {

    data class CountryInfo(val country: String, val flag: String)

    private val prefixMap = mapOf(
        "I" to CountryInfo("Italy", "🇮🇹"),
        "IK" to CountryInfo("Italy", "🇮🇹"),
        "IZ" to CountryInfo("Italy", "🇮🇹"),
        "IU" to CountryInfo("Italy", "🇮🇹"),
        "IW" to CountryInfo("Italy", "🇮🇹"),
        "G" to CountryInfo("England", "🇬🇧"),
        "M" to CountryInfo("England", "🇬🇧"),
        "F" to CountryInfo("France", "🇫🇷"),
        "DL" to CountryInfo("Germany", "🇩🇪"),
        "DA" to CountryInfo("Germany", "🇩🇪"),
        "DB" to CountryInfo("Germany", "🇩🇪"),
        "DC" to CountryInfo("Germany", "🇩🇪"),
        "DD" to CountryInfo("Germany", "🇩🇪"),
        "DF" to CountryInfo("Germany", "🇩🇪"),
        "DG" to CountryInfo("Germany", "🇩🇪"),
        "DH" to CountryInfo("Germany", "🇩🇪"),
        "DJ" to CountryInfo("Germany", "🇩🇪"),
        "DK" to CountryInfo("Germany", "🇩🇪"),
        "EA" to CountryInfo("Spain", "🇪🇸"),
        "CT" to CountryInfo("Portugal", "🇵🇹"),
        "PA" to CountryInfo("Netherlands", "🇳🇱"),
        "ON" to CountryInfo("Belgium", "🇧🇪"),
        "HB" to CountryInfo("Switzerland", "🇨🇭"),
        "OE" to CountryInfo("Austria", "🇦🇹"),
        "OK" to CountryInfo("Czech Rep.", "🇨🇿"),
        "SP" to CountryInfo("Poland", "🇵🇱"),
        "SM" to CountryInfo("Sweden", "🇸🇪"),
        "LA" to CountryInfo("Norway", "🇳🇴"),
        "OH" to CountryInfo("Finland", "🇫🇮"),
        "OZ" to CountryInfo("Denmark", "🇩🇰"),
        "UA" to CountryInfo("Russia", "🇷🇺"),
        "RA" to CountryInfo("Russia", "🇷🇺"),
        "RU" to CountryInfo("Russia", "🇷🇺"),
        "UR" to CountryInfo("Ukraine", "🇺🇦"),
        "UT" to CountryInfo("Ukraine", "🇺🇦"),
        "W" to CountryInfo("USA", "🇺🇸"),
        "K" to CountryInfo("USA", "🇺🇸"),
        "N" to CountryInfo("USA", "🇺🇸"),
        "AA" to CountryInfo("USA", "🇺🇸"),
        "AB" to CountryInfo("USA", "🇺🇸"),
        "VE" to CountryInfo("Canada", "🇨🇦"),
        "VA" to CountryInfo("Canada", "🇨🇦"),
        "JA" to CountryInfo("Japan", "🇯🇵"),
        "JH" to CountryInfo("Japan", "🇯🇵"),
        "JR" to CountryInfo("Japan", "🇯🇵"),
        "HL" to CountryInfo("South Korea", "🇰🇷"),
        "BY" to CountryInfo("China", "🇨🇳"),
        "VK" to CountryInfo("Australia", "🇦🇺"),
        "ZL" to CountryInfo("New Zealand", "🇳🇿"),
        "ZS" to CountryInfo("South Africa", "🇿🇦"),
        "PY" to CountryInfo("Brazil", "🇧🇷"),
        "LU" to CountryInfo("Argentina", "🇦🇷"),
        "XE" to CountryInfo("Mexico", "🇲🇽"),
        "4X" to CountryInfo("Israel", "🇮🇱"),
        "A6" to CountryInfo("UAE", "🇦🇪"),
        "VU" to CountryInfo("India", "🇮🇳")
    )

    fun getCountryFromCallsign(callsign: String): CountryInfo {
        val upper = callsign.uppercase().replace(Regex("[^A-Z0-9]"), "")
        
        // Prova prefissi lunghi prima
        for (len in 2 downTo 1) {
            if (upper.length >= len) {
                val prefix = upper.substring(0, len)
                prefixMap[prefix]?.let { return it }
            }
        }
        
        return CountryInfo("Unknown", "🏳️")
    }

    fun isValidCallsign(callsign: String): Boolean {
        return callsign.length in 3..12 && 
               callsign.matches(Regex("^[A-Z0-9/]+$"))
    }
}
