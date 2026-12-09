package com.example.duewhatsapp

import com.example.duewhatsapp.data.money.Paise
import com.example.duewhatsapp.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyFormattersTest {
    @Test fun parseRupeesString() {
        assertEquals(123456L, Paise.fromRupeesString("1234.56").value)
        assertEquals(123400L, Paise.fromRupeesString("₹1,234").value)
        assertEquals(0L, Paise.fromRupeesString("").value)
    }
    @Test(expected = IllegalArgumentException::class)
    fun invalidAmountThrows() { Paise.fromRupeesString("abc") }

    @Test fun additionIsExact() {
        val a = Paise.fromRupeesString("0.10")
        val b = Paise.fromRupeesString("0.20")
        assertEquals(30L, (a + b).value)
    }

    @Test fun normalizeCustomerNo() {
        assertEquals("99230090", Formatters.normalizeCustomerNo("99230090.0"))
        assertEquals("12345", Formatters.normalizeCustomerNo("1.2345E4"))
    }

    @Test fun normalizePhone() {
        assertEquals("919876543210", Formatters.normalizePhone("9876543210"))
        assertEquals("919876543210", Formatters.normalizePhone("+91 98765 43210"))
        assertEquals("919876543210", Formatters.normalizePhone("09876543210"))
        assertNull(Formatters.normalizePhone("123"))
    }
}
