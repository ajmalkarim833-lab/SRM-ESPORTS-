package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object Formatters {
    private val inLocale = Locale("en", "IN")
    private val uidRegex = Regex("^\\d{8,12}$")

    fun formatINR(amount: Int): String {
        if (amount == 0) return "Free"
        val formatter = NumberFormat.getIntegerInstance(inLocale)
        return "₹${formatter.format(amount)}"
    }

    fun formatDate(isoDate: String): String {
        val parsers = listOf(
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US),
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US),
            SimpleDateFormat("yyyy-MM-dd", Locale.US)
        )
        val output = SimpleDateFormat("d MMM, hh:mm a", inLocale)
        for (parser in parsers) {
            try {
                val parsed = parser.parse(isoDate)
                if (parsed != null) return output.format(parsed)
            } catch (_: Exception) {
                // try next format
            }
        }
        return isoDate
    }

    fun todayIsoDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun uid(): String = UUID.randomUUID().toString().replace("-", "").take(7)

    fun generateJoinCode(tag: String): String {
        val prefix = tag.trim().uppercase().take(3).padEnd(3, 'X')
        val suffix = UUID.randomUUID().toString().replace("-", "").take(3).uppercase()
        return "$prefix$suffix"
    }

    fun isValidFreeFireUid(uid: String): Boolean = uidRegex.matches(uid.trim())
}
