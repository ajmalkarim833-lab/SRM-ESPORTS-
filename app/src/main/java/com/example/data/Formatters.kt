package com.example.data

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object Formatters {
    private val inLocale = Locale("en", "IN")
    private val uidRegex = Regex("^\\d{8,12}$")
    private val mobileRegex = Regex("^\\+?\\d{10,15}$")

    fun deriveSrmPlayerId(uuid: String): String {
        val clean = uuid.replace("-", "").trim()
        return if (clean.isEmpty()) "SRM-UNASSIGNED" else "SRM-${clean.take(8).uppercase()}"
    }

    fun formatDate(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "TBD"
        val normalized = isoDate.trim()
        val parsers = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd"
        )
        val output = SimpleDateFormat("d MMM, hh:mm a", inLocale)
        for (pattern in parsers) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (pattern.endsWith("'Z'")) {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = sdf.parse(normalized)
                if (parsed != null) return output.format(parsed)
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return normalized
    }

    fun parseIsoMillis(isoDate: String?): Long? {
        if (isoDate.isNullOrBlank()) return null
        val normalized = isoDate.trim()
        val parsers = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd"
        )
        for (pattern in parsers) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (pattern.endsWith("'Z'")) {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = sdf.parse(normalized)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return null
    }

    fun formatCountdown(targetIso: String?, nowMillis: Long = System.currentTimeMillis()): String? {
        val targetMillis = parseIsoMillis(targetIso) ?: return null
        val diff = targetMillis - nowMillis
        if (diff <= 0L) return "00m 00s"
        val totalSeconds = diff / 1000L
        val days = totalSeconds / 86400L
        val hours = (totalSeconds % 86400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return when {
            days > 0 -> String.format(Locale.US, "%dd %02dh %02dm %02ds", days, hours, minutes, seconds)
            hours > 0 -> String.format(Locale.US, "%02dh %02dm %02ds", hours, minutes, seconds)
            else -> String.format(Locale.US, "%02dm %02ds", minutes, seconds)
        }
    }

    fun isValidFreeFireUid(uid: String): Boolean = uidRegex.matches(uid.trim())

    fun isValidMobile(mobile: String): Boolean = mobileRegex.matches(mobile.trim().replace(" ", ""))

    fun nowUtcIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(java.util.Date())
    }
}
