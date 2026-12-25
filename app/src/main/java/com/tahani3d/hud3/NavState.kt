package com.tahani3d.hud3

import java.util.Locale

object NavState {
    @Volatile var speedKmh: Float = 0f
    @Volatile var bearing: Float = 0f
    @Volatile var street: String = "در انتظار نام خیابان"
    @Volatile var instruction: String = ""
    @Volatile var distance: String = ""
    @Volatile var turn: String = "STRAIGHT"
    @Volatile var source: String = ""
    @Volatile var hasNavigation: Boolean = false
    @Volatile var mirror: Boolean = true
    private val lock = Any()

    private val persianPattern = Regex("[\\u0600-\\u06FF]")
    private val noisePattern = Regex("(?i)(مسیریابی|راهنمای مسیر|جستجو|تنظیمات|مسیرهای جایگزین|ترافیک|موقعیت فعلی|شروع|توقف|ادامه|سرعت|مقصد|زمان|GPS)")
    private val instructionPattern = Regex("(مستقیم|به چپ|به راست|از چپ|از راست|دور بزنید|دور بزن|دوربرگردان|بپیچید|بپیچ|وارد شوید|خروجی|کیلومتر|متر|دقیقه|دیگر|بعد)")
    private val roadLabels = listOf("خیابان", "بلوار", "کوچه", "بزرگراه", "آزادراه", "جاده", "میدان", "کمربندی", "اتوبان")

    fun updateNavigation(texts: List<String>, packageName: String) {
        val clean = texts.map { it.trim().replace(Regex("\\s+"), " ") }
            .filter { it.length in 2..90 }
            .distinct()
        if (clean.isEmpty()) return

        synchronized(lock) {
            val directionValue = clean.firstOrNull {
                it.contains("چپ") || it.contains("راست") || it.contains("مستقیم") ||
                    it.contains("دور بزن") || it.contains("میدان") || it.contains("دوربرگردان")
            }
            val candidates = clean.map { candidate ->
                candidate.replace(instructionPattern, " ")
                    .replace(Regex("[0-9۰-۹]+"), " ")
                    .replace(Regex("\\s+"), " ")
                    .trim(' ', '،', ',', '-', '؛', ';', ':')
            }.filter { candidate ->
                persianPattern.containsMatchIn(candidate) &&
                    candidate.length in 3..55 &&
                    candidate.count { it in '\u0600'..'\u06FF' } >= 3 &&
                    !noisePattern.containsMatchIn(candidate) &&
                    candidate != directionValue
            }
            val streetValue = candidates.maxByOrNull { streetScore(it) }
            if (directionValue != null) {
                instruction = ""
                turn = classifyTurn(directionValue)
                hasNavigation = true
            }
            if (streetValue != null && streetScore(streetValue) >= 3) {
                street = streetValue
                hasNavigation = true
            }
            source = when {
                packageName.contains("balad", true) -> "بلد"
                packageName.contains("neshan", true) -> "نشان"
                packageName.contains("google", true) -> "گوگل مپ"
                else -> ""
            }
        }
    }

    fun updateNotification(texts: List<String>, packageName: String) {
        updateNavigation(texts, packageName)
    }

    private fun streetScore(value: String): Int {
        var score = value.count { it in '\u0600'..'\u06FF' }
        if (roadLabels.any { value.contains(it) }) score += 25
        if (value.length > 38) score -= 6
        return score
    }

    private fun classifyTurn(text: String): String {
        return when {
            text.contains("دور بزن") || text.contains("دوربرگردان") -> "UTURN"
            text.contains("میدان") -> "ROUNDABOUT"
            text.contains("چپ") -> "LEFT"
            text.contains("راست") -> "RIGHT"
            else -> "STRAIGHT"
        }
    }
}
