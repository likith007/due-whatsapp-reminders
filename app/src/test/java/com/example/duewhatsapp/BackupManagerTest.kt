package com.example.duewhatsapp

import com.example.duewhatsapp.data.db.SavedCustomer
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupManagerParseTest {
    @Test fun parseLegacyArray() {
        val json = """[{"customerNo":"C1","customerName":"Acme","city":"BLR","asmName":"A","phoneNumber":"919999999999","lastSentTimestamp":null,"followUpNote":null}]"""
        val type = object : TypeToken<List<SavedCustomer>>() {}.type
        val list: List<SavedCustomer> = Gson().fromJson(json, type)
        assertEquals(1, list.size)
        assertEquals("C1", list[0].customerNo)
    }
}
