package com.example.duewhatsapp.data.money

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

/** Monetary values are stored as integer paise (Long). */
@JvmInline
value class Paise(val value: Long) : Comparable<Paise> {
    operator fun plus(other: Paise): Paise = Paise(Math.addExact(value, other.value))
    operator fun minus(other: Paise): Paise = Paise(Math.subtractExact(value, other.value))
    operator fun unaryMinus(): Paise = Paise(Math.negateExact(value))
    override fun compareTo(other: Paise): Int = value.compareTo(other.value)
    fun isPositive(): Boolean = value > 0
    fun isZero(): Boolean = value == 0L
    fun toRupeesBigDecimal(): BigDecimal = BigDecimal.valueOf(value, 2)
    companion object {
        val ZERO = Paise(0L)
        fun fromRupeesString(raw: String?): Paise {
            val t = raw?.trim().orEmpty()
            if (t.isBlank()) return ZERO
            val cleaned = t
                .replace(",", "")
                .replace("₹", "")
                .replace("Rs.", "", ignoreCase = true)
                .replace("Rs", "", ignoreCase = true)
                .replace("INR", "", ignoreCase = true)
                .trim()
            if (cleaned.isBlank()) return ZERO
            val bd = try { BigDecimal(cleaned) } catch (e: NumberFormatException) {
                throw IllegalArgumentException("Invalid amount: $raw")
            }
            val scaled = bd.setScale(2, RoundingMode.UNNECESSARY)
            return Paise(scaled.movePointRight(2).longValueExact())
        }
        fun fromRupeesDoubleLegacy(value: Double): Paise { // migration only
            val bd = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP)
            return Paise(bd.movePointRight(2).longValueExact())
        }
    }
}

object MoneyFormat {
    private val inLocale = Locale("en", "IN")
    private val nf: NumberFormat = NumberFormat.getInstance(inLocale).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }
    fun inr(paise: Long): String {
        if (paise == 0L) return "₹0"
        val absRupees = (kotlin.math.abs(paise) + 50) / 100 // round to nearest rupee for display
        val sign = if (paise < 0) "-" else ""
        return "${sign}₹${nf.format(absRupees)}"
    }
    fun inrExact(paise: Long): String {
        val sign = if (paise < 0) "-" else ""
        val abs = kotlin.math.abs(paise)
        val rupees = abs / 100
        val p = abs % 100
        return if (p == 0L) "${sign}₹${nf.format(rupees)}" else "${sign}₹${nf.format(rupees)}.${p.toString().padStart(2,'0')}"
    }
}
