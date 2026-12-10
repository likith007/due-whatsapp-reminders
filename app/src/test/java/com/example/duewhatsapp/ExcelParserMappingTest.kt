package com.example.duewhatsapp

import com.example.duewhatsapp.util.ExcelParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExcelParserMappingTest {

    private val typicalHeaders = listOf(
        "S.No", "ASM Name", "Customer Code", "Customer Name", "City",
        "0-15 Days", "16-30 Days", "31-45 Days", "46-60 Days", "61-90 Days", "Above 90 Days",
        "Total Outstanding", "Virtual Account No", "IFSC", "Beneficiary Name", "Bank Name"
    )

    @Test
    fun detectsHeaderRowAfterTitleRows() {
        val rows = listOf(
            listOf("POCO Collections Report", "", "", ""),
            listOf("Generated on 09 Dec 2026", "", "", ""),
            typicalHeaders,
            listOf("1", "Ravi", "C001", "Acme", "BLR", "100", "0", "0", "0", "0", "0", "100")
        )
        assertEquals(2, ExcelParser.detectHeaderRow(rows))
    }

    @Test
    fun autoMapsTypicalHeaders() {
        val m = ExcelParser.autoMap(typicalHeaders)
        assertEquals(2, m.customerNo)
        assertEquals(3, m.customerName)
        assertEquals(1, m.asm)
        assertEquals(4, m.city)
        assertEquals(5, m.due0To15)
        assertEquals(6, m.due16To30)
        assertEquals(7, m.due31To45)
        assertEquals(8, m.due46To60)
        assertEquals(9, m.due61To90)
        assertEquals(10, m.dueAbove90)
        assertEquals(11, m.totalOutstanding)
        assertEquals(12, m.virtualAccountNo)
        assertEquals(13, m.bankIfsc)
        assertEquals(14, m.beneficiaryName)
        assertEquals(15, m.bankName)
    }

    @Test
    fun mapsCompactRangeHeaders() {
        val headers = listOf("Cust No", "Party Name", "0to15", "16 to 30", "31_45", "46-60", "61 - 90", "90+", "Total Due")
        val m = ExcelParser.autoMap(headers)
        assertEquals(0, m.customerNo)
        assertEquals(1, m.customerName)
        assertEquals(2, m.due0To15)
        assertEquals(3, m.due16To30)
        assertEquals(4, m.due31To45)
        assertEquals(5, m.due46To60)
        assertEquals(6, m.due61To90)
        assertEquals(7, m.dueAbove90)
        assertEquals(8, m.totalOutstanding)
    }

    @Test
    fun doesNotConfuseVirtualAccountWithCustomerNumber() {
        val headers = listOf("Customer No", "Customer Name", "Virtual Account No")
        val m = ExcelParser.autoMap(headers)
        assertEquals(0, m.customerNo)
        assertEquals(2, m.virtualAccountNo)
    }

    @Test
    fun doesNotConfuseBeneficiaryOrBankWithCustomerName() {
        val headers = listOf("Customer No", "Beneficiary Name", "Bank Name")
        val m = ExcelParser.autoMap(headers)
        assertEquals(0, m.customerNo)
        assertNull(m.customerName)
        assertEquals(1, m.beneficiaryName)
        assertEquals(2, m.bankName)
    }

    @Test
    fun mapsHeaderWithOnlyCustomerAndName() {
        val headers = listOf("Customer", "Total Balance")
        val m = ExcelParser.autoMap(headers)
        assertEquals(0, m.customerName)
        assertEquals(1, m.totalOutstanding)
        assertTrue(!m.hasAgingBuckets())
    }

    @Test
    fun returnsNoHeaderForDataOnlyRows() {
        val rows = listOf(
            listOf("1", "Ravi", "C001", "Acme"),
            listOf("2", "Sita", "C002", "Beta")
        )
        assertEquals(-1, ExcelParser.detectHeaderRow(rows))
    }

    @Test
    fun summaryListsDetectedColumns() {
        val m = ExcelParser.autoMap(typicalHeaders)
        val summary = m.summary(typicalHeaders)
        assertTrue(summary.contains("Customer Code"))
        assertTrue(summary.contains("Customer Name"))
        assertTrue(summary.contains("Above 90 Days"))
    }
}
