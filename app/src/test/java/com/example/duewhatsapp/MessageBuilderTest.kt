package com.example.duewhatsapp

import com.example.duewhatsapp.data.model.CustomerRow
import com.example.duewhatsapp.util.MessageBuilder
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageBuilderTest {
    private fun row(over90: Long = 0, overdue: Long = 0, notDue: Long = 10000): CustomerRow = CustomerRow(
        asmName="ASM", customerNo="C1", customerName="Acme", city="BLR",
        due0To15Paise=notDue, due16To30Paise=0, due31To45Paise=overdue, due46To60Paise=0, due61To90Paise=0, dueAbove90Paise=over90,
        virtualAccountNo="123", bankIfsc="IFSC", beneficiaryName="BEN", bankName="BANK"
    )

    @Test fun includesNameAndAmounts() {
        val msg = MessageBuilder.build(row())
        assertTrue(msg.contains("Acme"))
        assertTrue(msg.contains("A/C: 123"))
        assertTrue(msg.contains("₹"))
    }
    @Test fun templatePlaceholders() {
        val msg = MessageBuilder.build(row(), "Hello {{name}} {{total}} {{missing}}")
        assertTrue(msg.contains("Hello Acme"))
        assertTrue(msg.contains("{{missing}}")) // unknown placeholder preserved
    }
}
