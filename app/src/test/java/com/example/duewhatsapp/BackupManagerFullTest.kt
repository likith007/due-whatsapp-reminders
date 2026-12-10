package com.example.duewhatsapp

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupManagerFullTest {
    @Test
    fun parsesFullBackupJsonShape() {
        val json = """
        {
          "version": 3,
          "savedCustomers":[{"customerNo":"C1","customerName":"Acme","city":"BLR","asmName":"A","phoneNumber":"919999999999","lastSentTimestamp":null,"followUpNote":null}],
          "snapshots":[{"snapshot":{"id":1,"fileName":"r.xlsx","importedAt":100,"rowCount":1,"totalOutstandingPaise":1000,"totalOverduePaise":500},"rows":[{"id":1,"snapshotId":1,"asmName":"A","customerNo":"C1","customerName":"Acme","city":"BLR","due0To15Paise":1000,"due16To30Paise":0,"due31To45Paise":0,"due46To60Paise":0,"due61To90Paise":0,"dueAbove90Paise":0,"totalOutstandingPaise":1000,"virtualAccountNo":"","bankIfsc":"","beneficiaryName":"","bankName":""}]}],
          "payments":[{"id":5,"customerNo":"C1","customerName":"Acme","amountPaise":500,"paidAt":200,"method":"Cash","reference":null,"note":null,"snapshotId":1,"allocationPaise":500,"unallocatedPaise":0,"reversedAt":null,"reversalReason":null,"createdAt":200}],
          "allocations":[{"id":1,"paymentId":5,"customerNo":"C1","snapshotId":1,"allocatedPaise":500,"createdAt":200,"reversedAt":null,"reversalReason":null}],
          "reminders":[],
          "promises":[{"id":1,"customerNo":"C1","customerName":"Acme","promisedAmountPaise":500,"dueDate":300,"status":"OPEN","remark":null,"createdAt":200,"updatedAt":200}],
          "importHistory":[]
        }
        """.trimIndent()
        val root = JsonParser.parseString(json).asJsonObject
        assertEquals(3, root.get("version").asInt)
        assertTrue(root.getAsJsonArray("savedCustomers").size() == 1)
        val snap = root.getAsJsonArray("snapshots")[0].asJsonObject
        assertTrue(snap.has("snapshot"))
        assertTrue(snap.getAsJsonArray("rows").size() == 1)
        assertEquals(1, root.getAsJsonArray("payments").size())
        assertEquals(1, root.getAsJsonArray("allocations").size())
        assertEquals(1, root.getAsJsonArray("promises").size())
    }
}
