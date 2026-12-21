package com.tahani3d.hud3

import java.util.Locale

object NavState {
    @Volatile var speedKmh: Float = 0f
    @Volatile var bearing: Float = 0f
    @Volatile var street: String = "Waiting for navigation"
    @Volatile var instruction: String = "Start a route in your map app"
    @Volatile var distance: String = "--"
    @Volatile var turn: String = "STRAIGHT"
    @Volatile var source: String = "GPS"
    @Volatile var hasNavigation: Boolean = false
    @Volatile var mirror: Boolean = true
    private val lock = Any()

    fun updateNavigation(texts: List<String>, packageName: String) {
        val clean = texts.map { it.trim() }.filter { it.length in 2..100 }.distinct()
        if (clean.isEmpty()) return
        synchronized(lock) {
            val distanceValue = clean.firstOrNull {
                Regex("(?i)(m|km|meter|meters|کیلومتر|متر)").containsMatchIn(it) && Regex("\\d").containsMatchIn(it)
            }
            val directionValue = clean.firstOrNull {
                Regex("(?i)(turn|keep|exit|merge|roundabout|left|right|straight|u-turn|پیچ|بپیچ|مستقیم|خروجی|میدان)").containsMatchIn(it)
            }
            val streetValue = clean.firstOrNull {
                it.length >= 4 && !it.equals(directionValue, true) && !it.equals(distanceValue, true) &&
                    !Regex("(?i)(gps|km/h|mph|arrive|remaining|بعد از|متر دیگر)").containsMatchIn(it)
            }
            if (directionValue != null) {
                instruction = directionValue
                turn = classifyTurn(directionValue)
                hasNavigation = true
            }
            if (distanceValue != null) distance = distanceValue
            if (streetValue != null) street = streetValue
            source = when {
                packageName.contains("balad", true) -> "BALAD"
                packageName.contains("neshan", true) -> "NESHAN"
                packageName.contains("google", true) -> "GOOGLE MAPS"
                else -> packageName.substringAfterLast('.').uppercase(Locale.ROOT)
            }
        }
    }

    fun updateNotification(texts: List<String>, packageName: String) = updateNavigation(texts, packageName)

    private fun classifyTurn(text: String): String {
        val value = text.lowercase(Locale.ROOT)
        return when {
            value.contains("u-turn") || value.contains("دور بزن") -> "UTURN"
            value.contains("left") || value.contains("چپ") -> "LEFT"
            value.contains("right") || value.contains("راست") -> "RIGHT"
            value.contains("roundabout") || value.contains("میدان") -> "ROUNDABOUT"
            else -> "STRAIGHT"
        }
    }
}
