package com.example.duewhatsapp.data.repo

import android.content.Context
import android.net.Uri
import com.example.duewhatsapp.data.db.AppDatabase
import com.example.duewhatsapp.data.db.SavedCustomer
import com.example.duewhatsapp.data.model.CustomerRow
import com.example.duewhatsapp.util.ExcelParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CustomerRepository(context: Context) {
    private val dao = AppDatabase.get(context).savedCustomerDao()
    private val backupManager = BackupManager(context)
    private val reportCache = ReportCache(context)
    private val appContext = context.applicationContext

    fun observeSaved(): Flow<List<SavedCustomer>> = dao.observeAll()

    suspend fun getSaved(): List<SavedCustomer> = dao.getAll()

    suspend fun upsertSaved(customer: SavedCustomer) = dao.upsert(customer)

    suspend fun deleteSaved(customerNo: String) = dao.deleteById(customerNo)

    suspend fun markSent(customerNo: String, timestamp: Long) = dao.markSent(customerNo, timestamp)

    suspend fun updateNote(customerNo: String, note: String?) = dao.updateNote(customerNo, note)

    suspend fun parseExcel(uri: Uri): List<CustomerRow> = withContext(Dispatchers.IO) {
        ExcelParser.parseFromUri(appContext, uri)
    }

    suspend fun saveLastReport(fileName: String?, rows: List<CustomerRow>): Long = withContext(Dispatchers.IO) {
        reportCache.save(fileName, rows)
    }

    suspend fun loadLastReport(): CachedReport? = withContext(Dispatchers.IO) {
        reportCache.load()
    }

    suspend fun clearLastReport() = withContext(Dispatchers.IO) {
        reportCache.clear()
    }

    suspend fun exportBackup(uri: Uri): Int = withContext(Dispatchers.IO) {
        val all = dao.getAll()
        backupManager.exportToUri(uri, all)
        all.size
    }

    suspend fun importBackup(uri: Uri): Int = withContext(Dispatchers.IO) {
        val imported = backupManager.importFromUri(uri)
        if (imported.isNotEmpty()) {
            // Merge: imported records upsert; keep existing lastSentTimestamp if imported doesn't have it
            val existing = dao.getAll().associateBy { it.customerNo }
            val merged = imported.map { inc ->
                val ex = existing[inc.customerNo]
                if (ex != null) {
                    inc.copy(
                        lastSentTimestamp = inc.lastSentTimestamp ?: ex.lastSentTimestamp,
                        followUpNote = inc.followUpNote ?: ex.followUpNote,
                        // prefer imported phone/name/city/asm as they are the backup source
                    )
                } else inc
            }
            dao.insertAll(merged)
        }
        imported.size
    }
}
