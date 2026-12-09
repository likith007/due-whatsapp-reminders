package com.example.duewhatsapp.data.repo

import android.content.Context
import android.net.Uri
import com.example.duewhatsapp.data.db.*
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader
import java.io.OutputStreamWriter

class BackupManager(private val context: Context) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    fun exportToUri(uri: Uri, customers: List<SavedCustomer>) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            OutputStreamWriter(out, Charsets.UTF_8).use { writer -> gson.toJson(customers, writer) }
        } ?: error("Unable to open destination for backup.")
    }

    fun exportFullBackupToUri(uri: Uri, json: String) {
        context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
            OutputStreamWriter(out, Charsets.UTF_8).use { it.write(json) }
        } ?: error("Unable to open destination for backup.")
    }

    fun importFromUri(uri: Uri): List<SavedCustomer> {
        val text = readText(uri)
        return parseSavedCustomers(text)
    }

    fun readBackup(uri: Uri): ParsedBackup {
        val text = readText(uri)
        return parseBackup(text)
    }

    private fun readText(uri: Uri): String = context.contentResolver.openInputStream(uri)?.use { input ->
        InputStreamReader(input, Charsets.UTF_8).use { it.readText() }
    } ?: error("Unable to open selected backup file.")

    fun parseSavedCustomers(text: String): List<SavedCustomer> = parseBackup(text).savedCustomers

    fun parseBackup(text: String): ParsedBackup {
        val trimmed = text.trim()
        require(trimmed.isNotEmpty()) { "Backup file is empty." }
        if (trimmed.startsWith("[")) {
            val customers = parseCustomerArray(trimmed)
            return ParsedBackup(savedCustomers = customers)
        }
        val root = JsonParser.parseString(trimmed).asJsonObject
        val customers = when {
            root.has("savedCustomers") -> parseCustomerArray(root.get("savedCustomers").toString())
            root.has("customers") -> parseCustomerArray(root.get("customers").toString())
            else -> emptyList()
        }
        val (snapshots, snapshotRows) = parseSnapshots(root)
        val payments = parseList<PaymentEntity>(root, "payments")
        val allocations = parseList<PaymentAllocationEntity>(root, "allocations")
        val reminders = parseList<ReminderEventEntity>(root, "reminders")
        val templates = parseList<MessageTemplateEntity>(root, "templates")
        val promises = parseList<PromiseEntity>(root, "promises")
        val imports = parseList<ImportHistoryEntity>(root, "importHistory")
        return ParsedBackup(
            version = root.get("version")?.takeIf { it.isJsonPrimitive }?.asInt ?: 1,
            savedCustomers = customers,
            snapshots = snapshots,
            snapshotRows = snapshotRows,
            payments = payments,
            allocations = allocations,
            reminders = reminders,
            templates = templates,
            promises = promises,
            importHistory = imports,
        )
    }

    private fun parseSnapshots(root: JsonObject): Pair<List<ReportSnapshotEntity>, List<ReportRowEntity>> {
        if (!root.has("snapshots") || !root.get("snapshots").isJsonArray) return emptyList<ReportSnapshotEntity>() to emptyList()
        val arr = root.getAsJsonArray("snapshots")
        val snaps = mutableListOf<ReportSnapshotEntity>()
        val rows = mutableListOf<ReportRowEntity>()
        arr.forEach { el ->
            if (!el.isJsonObject) return@forEach
            val obj = el.asJsonObject
            // v2/v3 format: { snapshot: {...}, rows: [...] }
            if (obj.has("snapshot") && obj.get("snapshot").isJsonObject) {
                val snap = gson.fromJson(obj.getAsJsonObject("snapshot"), ReportSnapshotEntity::class.java)
                if (snap != null) snaps += snap
                if (obj.has("rows") && obj.get("rows").isJsonArray) {
                    val r = gson.fromJson<List<ReportRowEntity>>(obj.getAsJsonArray("rows"), object : TypeToken<List<ReportRowEntity>>() {}.type) ?: emptyList()
                    rows += r
                }
            } else if (obj.has("id") && obj.has("importedAt")) {
                // legacy/plain snapshot entity
                val snap = gson.fromJson(obj, ReportSnapshotEntity::class.java)
                if (snap != null) snaps += snap
            }
        }
        if (rows.isEmpty() && root.has("reportRows")) {
            rows += parseList<ReportRowEntity>(root, "reportRows")
        }
        return snaps to rows
    }

    private fun parseCustomerArray(arrJson: String): List<SavedCustomer> {
        val type = object : TypeToken<List<SavedCustomer>>() {}.type
        val list: List<SavedCustomer>? = gson.fromJson(arrJson, type)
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

    private inline fun <reified T> parseList(root: JsonObject, name: String): List<T> {
        if (!root.has(name) || !root.get(name).isJsonArray) return emptyList()
        return runCatching {
            gson.fromJson<List<T>>(root.get(name), object : TypeToken<List<T>>() {}.type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun exportFullJson(backup: FullBackup): String = gson.toJson(backup)

    fun validateBackupText(text: String): Int {
        val parsed = parseBackup(text)
        val hasAnything = parsed.savedCustomers.isNotEmpty() || parsed.snapshots.isNotEmpty() || parsed.payments.isNotEmpty() || parsed.reminders.isNotEmpty() || parsed.promises.isNotEmpty()
        require(hasAnything) { "Backup contains no restorable data." }
        return parsed.savedCustomers.size
    }
}

data class ParsedBackup(
    val version: Int = 1,
    val savedCustomers: List<SavedCustomer> = emptyList(),
    val snapshots: List<ReportSnapshotEntity> = emptyList(),
    val snapshotRows: List<ReportRowEntity> = emptyList(),
    val payments: List<PaymentEntity> = emptyList(),
    val allocations: List<PaymentAllocationEntity> = emptyList(),
    val reminders: List<ReminderEventEntity> = emptyList(),
    val templates: List<MessageTemplateEntity> = emptyList(),
    val promises: List<PromiseEntity> = emptyList(),
    val importHistory: List<ImportHistoryEntity> = emptyList(),
)
