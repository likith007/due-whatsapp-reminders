package com.example.duewhatsapp.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

object Formatters {
    private val inLocale = Locale("en", "IN")

    /** Formats amount in Indian numbering format with ₹ and no decimals, e.g. ₹17,92,141 */
    fun inr(amount: Double): String {
        val nf = NumberFormat.getInstance(inLocale)
        nf.maximumFractionDigits = 0
        nf.minimumFractionDigits = 0
        return "₹${nf.format(amount.roundToLong())}"
    }

    /** Normalize a customer code coming from Excel (may be numeric like 99230832.0). */
    fun normalizeCustomerNo(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val t = raw.trim()
        // Handle numeric strings like "99230832.0" or scientific notation defensively.
        return if (t.matches(Regex("""\d+\.0+"""))) {
            t.substringBefore('.')
        } else if (t.matches(Regex("""\d+(\.\d+)?E\+?\d+""", RegexOption.IGNORE_CASE))) {
            try {
                java.math.BigDecimal(t).toPlainString().substringBefore('.')
            } catch (_: Exception) {
                t
            }
        } else {
            t
        }
    }

    /**
     * Clean a picked phone number and ensure 91 country code for 10-digit Indian numbers.
     * Returns digits-only string like 919876543210, or null if unusable.
     */
    fun normalizePhone(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        var digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        // Handle numbers like 0091XXXXXXXXXX
        if (digits.startsWith("00")) digits = digits.drop(2)
        // Handle +91 / 91XXXXXXXXXX / 0XXXXXXXXXX / XXXXXXXXXX
        digits = when {
            digits.length == 12 && digits.startsWith("91") -> digits
            digits.length == 11 && digits.startsWith("0") -> "91" + digits.drop(1)
            digits.length == 10 -> "91$digits"
            digits.length > 12 && digits.startsWith("91") -> digits // already has country code + extra
            digits.length == 13 && digits.startsWith("091") -> digits.drop(1)
            else -> digits // fallback: return as-is; user can confirm in dialog
        }
        return digits.takeIf { it.length >= 10 }
    }

    fun displayPhone(phone91: String): String {
        val d = phone91.filter { it.isDigit() }
        return if (d.length == 12 && d.startsWith("91")) {
            "+91 ${d.substring(2, 7)} ${d.substring(7)}"
        } else "+$d"
    }

    fun cooldownLabel(lastSentTimestamp: Long?, now: Long = System.currentTimeMillis()): String? {
        if (lastSentTimestamp == null) return null
        val diff = now - lastSentTimestamp
        if (diff < 0) return "Sent just now"
        val minutes = diff / (60_000)
        val hours = diff / (3_600_000)
        val days = diff / (86_400_000)
        return when {
            minutes < 1 -> "Sent just now"
            minutes < 60 -> "Sent ${minutes}m ago"
            hours < 24 -> "Sent ${hours}h ago"
            days == 1L -> "Sent 1d ago"
            else -> "Sent ${days}d ago"
        }
    }

    fun isSentToday(lastSentTimestamp: Long?, now: Long = System.currentTimeMillis()): Boolean {
        if (lastSentTimestamp == null) return false
        val nowCal = java.util.Calendar.getInstance(inLocale).apply { timeInMillis = now }
        val thenCal = java.util.Calendar.getInstance(inLocale).apply { timeInMillis = lastSentTimestamp }
        return nowCal.get(java.util.Calendar.YEAR) == thenCal.get(java.util.Calendar.YEAR) &&
            nowCal.get(java.util.Calendar.DAY_OF_YEAR) == thenCal.get(java.util.Calendar.DAY_OF_YEAR)
    }
}
