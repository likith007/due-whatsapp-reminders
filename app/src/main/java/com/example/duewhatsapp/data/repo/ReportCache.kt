package com.example.duewhatsapp.data.repo

import android.content.Context
import com.example.duewhatsapp.data.model.CustomerRow
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

data class CachedReport(
    val fileName: String?,
    val savedAt: Long = System.currentTimeMillis(),
    val rows: List<CustomerRow> = emptyList(),
    val snapshotId: Long? = null,
)

class ReportCache(context: Context) {
    private val gson = Gson()
    private val file = File(context.filesDir, "last_report_cache.json")

    fun save(fileName: String?, rows: List<CustomerRow>, snapshotId: Long? = null): Long {
        val savedAt = System.currentTimeMillis()
        runCatching {
            val payload = CachedReport(fileName = fileName, savedAt = savedAt, rows = rows, snapshotId = snapshotId)
            synchronized(this) {
                val tmp = File(file.parentFile, file.name + ".tmp")
                tmp.writeText(gson.toJson(payload))
                if (!tmp.renameTo(file)) {
                    file.writeText(gson.toJson(payload))
                    runCatching { tmp.delete() }
                }
            }
        }
        return savedAt
    }

    fun load(): CachedReport? {
        return runCatching {
            if (!file.exists()) return null
            val type = object : TypeToken<CachedReport>() {}.type
            gson.fromJson<CachedReport>(file.readText(), type)
        }.getOrNull()
    }

    fun clear() { runCatching { if (file.exists()) file.delete() } }
}
