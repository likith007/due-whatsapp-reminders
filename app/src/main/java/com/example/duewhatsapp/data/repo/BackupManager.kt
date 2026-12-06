package com.example.duewhatsapp.data.repo

import android.content.Context
import android.net.Uri
import com.example.duewhatsapp.data.db.SavedCustomer
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader
import java.io.OutputStreamWriter

class BackupManager(private val context: Context) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    fun exportToUri(uri: Uri, customers: List<SavedCustomer>) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            OutputStreamWriter(out, Charsets.UTF_8).use { writer ->
                gson.toJson(customers, writer)
            }
        } ?: error("Unable to open destination for backup.")
    }

    fun importFromUri(uri: Uri): List<SavedCustomer> {
        context.contentResolver.openInputStream(uri)?.use { input ->
            InputStreamReader(input, Charsets.UTF_8).use { reader ->
                val type = object : TypeToken<List<SavedCustomer>>() {}.type
                val list: List<SavedCustomer>? = gson.fromJson(reader, type)
                return (list ?: emptyList())
                    .filter { it.customerNo.isNotBlank() && it.customerName.isNotBlank() }
                    .map {
                        it.copy(
                            customerNo = it.customerNo.trim(),
                            customerName = it.customerName.trim(),
                            city = it.city.trim(),
                            asmName = it.asmName.trim(),
                            phoneNumber = it.phoneNumber.filter { c -> c.isDigit() },
                        )
                    }
            }
        } ?: error("Unable to open selected backup file.")
    }
}
