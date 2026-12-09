package com.example.duewhatsapp.util

import com.example.duewhatsapp.data.money.MoneyFormat
import com.example.duewhatsapp.data.money.Paise
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

object Formatters {
    private val inLocale = Locale("en", "IN")
    private val inrFormat: NumberFormat = NumberFormat.getInstance(inLocale).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    /** Legacy display for double rupees (kept for compatibility). */
    fun inr(amount: Double): String {
        if (amount == 0.0) return "₹0"
        return "₹${inrFormat.format(amount.roundToLong())}"
    }
    fun inrPaise(paise: Long): String = MoneyFormat.inr(paise)
    fun inrPaise(paise: Paise): String = MoneyFormat.inr(paise.value)

    fun normalizeCustomerNo(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val t = raw.trim()
        return if (t.matches(Regex("""\d+\.0+"""))) {
            t.substringBefore('.')
        } else if (t.matches(Regex("""\d+(\.\d+)?E\+?\d+""", RegexOption.IGNORE_CASE))) {
            try { java.math.BigDecimal(t).toPlainString().substringBefore('.') } catch (_: Exception) { t }
        } else t
    }

    fun normalizePhone(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        var digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        if (digits.startsWith("00")) digits = digits.drop(2)
        digits = when {
            digits.length == 12 && digits.startsWith("91") -> digits
            digits.length == 11 && digits.startsWith("0") -> "91" + digits.drop(1)
            digits.length == 10 -> "91$digits"
            digits.length == 13 && digits.startsWith("091") -> digits.drop(1)
            digits.length > 12 && digits.startsWith("91") -> digits.take(12)
            else -> digits
        }
        return digits.takeIf { it.length >= 10 }
    }

    fun displayPhone(phone91: String): String {
        val d = phone91.filter { it.isDigit() }
        return if (d.length == 12 && d.startsWith("91")) "+91 ${d.substring(2, 7)} ${d.substring(7)}" else "+$d"
    }

    fun cooldownLabel(lastSentTimestamp: Long?, now: Long = System.currentTimeMillis()): String? {
        if (lastSentTimestamp == null) return null
        val diff = now - lastSentTimestamp
        if (diff < 0) return "Sent just now"
        val minutes = diff / 60_000
        val hours = diff / 3_600_000
        val days = diff / 86_400_000
        return when {
            minutes < 1 -> "Sent just now"
            minutes < 60 -> "Sent ${minutes}m ago"
            hours < 24 -> "Sent ${hours}h ago"
            days == 1L -> "Sent 1d ago"
            else -> "Sent ${days}d ago"
        }
    }

    fun isSentWithin24Hours(lastSentTimestamp: Long?, now: Long = System.currentTimeMillis()): Boolean {
        if (lastSentTimestamp == null) return false
        val diff = now - lastSentTimestamp
        return diff in 0..86_400_000L
    }
    fun isSentToday(lastSentTimestamp: Long?, now: Long = System.currentTimeMillis()): Boolean = isSentWithin24Hours(lastSentTimestamp, now)

    fun reportUploadedLabel(savedAt: Long?, now: Long = System.currentTimeMillis()): String {
        if (savedAt == null) return "No file uploaded"
        val diff = now - savedAt
        if (diff in 0..10 * 60_000L) return "Now"
        val calNow = java.util.Calendar.getInstance(inLocale).apply { timeInMillis = now }
        val calThen = java.util.Calendar.getInstance(inLocale).apply { timeInMillis = savedAt }
        val sameYear = calNow.get(java.util.Calendar.YEAR) == calThen.get(java.util.Calendar.YEAR)
        val dayNow = calNow.get(java.util.Calendar.DAY_OF_YEAR)
        val dayThen = calThen.get(java.util.Calendar.DAY_OF_YEAR)
        return when {
            sameYear && dayNow == dayThen -> "Today"
            sameYear && dayNow - dayThen == 1 -> "Yesterday"
            else -> SimpleDateFormat("dd MMM yyyy", inLocale).format(Date(savedAt))
        }
    }

    fun timeAgo(ts: Long, now: Long = System.currentTimeMillis()): String {
        val diff = (now - ts).coerceAtLeast(0L)
        val mins = diff / 60000L
        val hrs = mins / 60L
        val days = hrs / 24L
        return when {
            mins < 1 -> "just now"
            mins < 60 -> "${mins}m ago"
            hrs < 24 -> "${hrs}h ago"
            days == 1L -> "1 day ago"
            else -> "${days} days ago"
        }
    }

    fun dateTime(ts: Long): String = SimpleDateFormat("dd MMM yyyy, hh:mm a", inLocale).format(Date(ts))
    fun dateOnly(ts: Long): String = SimpleDateFormat("dd MMM yyyy", inLocale).format(Date(ts))
}
