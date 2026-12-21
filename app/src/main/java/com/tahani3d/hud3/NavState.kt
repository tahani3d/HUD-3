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

    private val distancePattern = Regex("(?i)(\\d+(?:[.,]\\d+)?\\s*(?:m|km|meter|meters|کیلومتر|متر))")
    private val instructionPattern = Regex("(?i)(turn|keep|exit|merge|roundabout|left|right|straight|u.?turn|continue|پیچ|بپیچ|مستقیم|خروجی|میدان|دور بزن|حرکت کنید)")
    private val noisePattern = Regex("(?i)(gps|km/h|mph|arrive|remaining|search|settings|settings|route options|overview|report|traffic|speed camera|بعد از|متر دیگر|دقیقه|رسیدن|جستجو|تنظیمات|مسیرهای جایگزین|ترافیک|موقعیت فعلی|شروع|توقف|ادامه)")

    fun updateNavigation(texts: List<String>, packageName: String) {
        val clean = texts.map { it.trim().replace(Regex("\\s+"), " ") }
            .filter { it.length in 2..100 }
            .distinct()
        if (clean.isEmpty()) return

        synchronized(lock) {
            val distanceValue = clean.firstOrNull { distancePattern.containsMatchIn(it) }
            val directionValue = clean.firstOrNull { instructionPattern.containsMatchIn(it) }
            val streetCandidates = clean.filter { candidate ->
                candidate.length in 3..70 &&
                    candidate != directionValue &&
                    candidate != distanceValue &&
                    !distancePattern.containsMatchIn(candidate) &&
                    !instructionPattern.containsMatchIn(candidate) &&
                    !noisePattern.containsMatchIn(candidate) &&
                    !candidate.contains(Regex("\\d")) &&
                    candidate.count { it.isLetter() } >= 3
            }
            val streetValue = streetCandidates.maxByOrNull { streetScore(it) }

            if (directionValue != null) {
                instruction = directionValue
                turn = classifyTurn(directionValue)
                hasNavigation = true
            }
            if (distanceValue != null) distance = distanceValue
            if (streetValue != null && streetScore(streetValue) >= 3) street = streetValue

            source = when {
                packageName.contains("balad", true) -> "BALAD"
                packageName.contains("neshan", true) -> "NESHAN"
                packageName.contains("google", true) -> "GOOGLE MAPS"
                else -> packageName.substringAfterLast('.').uppercase(Locale.ROOT)
            }
        }
    }

    fun updateNotification(texts: List<String>, packageName: String) {
        updateNavigation(texts, packageName)
    }

    private fun streetScore(value: String): Int {
        val lower = value.lowercase(Locale.ROOT)
        var score = value.count { it.isLetter() }
        if (lower.contains("خیابان") || lower.contains("بلوار") || lower.contains("کوچه") ||
            lower.contains("بزرگراه") || lower.contains("آزادراه") || lower.contains("جاده") ||
            lower.contains("street") || lower.contains("avenue") || lower.contains("road") ||
            lower.contains("highway")) score += 20
        if (value.length > 45) score -= 8
        return score
    }

    private fun classifyTurn(text: String): String {
        val value = text.lowercase(Locale.ROOT)
        return when {
            value.contains("u-turn") || value.contains("u turn") || value.contains("دور بزن") -> "UTURN"
            value.contains("left") || value.contains("چپ") -> "LEFT"
            value.contains("right") || value.contains("راست") -> "RIGHT"
            value.contains("roundabout") || value.contains("میدان") -> "ROUNDABOUT"
            else -> "STRAIGHT"
        }
    }
}
