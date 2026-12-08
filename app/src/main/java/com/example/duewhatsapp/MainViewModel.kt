package com.example.duewhatsapp

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.duewhatsapp.data.db.SavedCustomer
import com.example.duewhatsapp.data.model.CustomerRow
import com.example.duewhatsapp.data.repo.CustomerRepository
import com.example.duewhatsapp.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DueCustomer(
    val row: CustomerRow,
    val saved: SavedCustomer?,
) {
    val customerNo: String get() = row.customerNo
    val isSaved: Boolean get() = saved != null
    val phoneNumber: String? get() = saved?.phoneNumber
}

data class UiState(
    val reportRows: List<CustomerRow> = emptyList(),
    val savedCustomers: List<SavedCustomer> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val lastReportName: String? = null,
    val lastReportSavedAt: Long? = null,
    val searchQuery: String = "",
    val cityFilter: String = "All Cities",
    val asmFilter: String = "All ASMs",
    val selectedTab: Int = 0, // 0 = Reminders, 1 = Add Numbers
    val pendingContact: PendingContactLink? = null,
    val manualPhoneTarget: CustomerRow? = null,
)

data class PendingContactLink(
    val customerNo: String,
    val customerName: String,
    val city: String,
    val asmName: String,
    val pickedPhone: String,
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = CustomerRepository(app)
    private val prefs = app.getSharedPreferences("due_whatsapp_prefs", Application.MODE_PRIVATE)

    private val reportRows = MutableStateFlow<List<CustomerRow>>(emptyList())
    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val message = MutableStateFlow<String?>(null)
    private val lastReportName = MutableStateFlow<String?>(null)
    private val lastReportSavedAt = MutableStateFlow<Long?>(null)
    private val searchQuery = MutableStateFlow("")
    private val cityFilter = MutableStateFlow(prefs.getString("city_filter", "All Cities") ?: "All Cities")
    private val asmFilter = MutableStateFlow(prefs.getString("asm_filter", "All ASMs") ?: "All ASMs")
    private val selectedTab = MutableStateFlow(0)
    private val pendingContact = MutableStateFlow<PendingContactLink?>(null)
    private val manualPhoneTarget = MutableStateFlow<CustomerRow?>(null)

    private data class Core(
        val rows: List<CustomerRow>,
        val saved: List<SavedCustomer>,
        val isLoading: Boolean,
        val error: String?,
        val message: String?,
        val lastReportName: String?,
        val lastReportSavedAt: Long?,
    )
    private data class Filters(
        val searchQuery: String,
        val cityFilter: String,
        val asmFilter: String,
        val selectedTab: Int,
        val pendingContact: PendingContactLink?,
        val manualPhoneTarget: CustomerRow?,
    )

    private val coreFlow = combine(
        reportRows, repo.observeSaved(), loading, error, message, lastReportName, lastReportSavedAt
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        Core(
            rows = values[0] as List<CustomerRow>,
            saved = values[1] as List<SavedCustomer>,
            isLoading = values[2] as Boolean,
            error = values[3] as String?,
            message = values[4] as String?,
            lastReportName = values[5] as String?,
            lastReportSavedAt = values[6] as Long?,
        )
    }

    private val filtersFlow = combine(
        searchQuery, cityFilter, asmFilter, selectedTab, pendingContact, manualPhoneTarget
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        Filters(
            searchQuery = values[0] as String,
            cityFilter = values[1] as String,
            asmFilter = values[2] as String,
            selectedTab = values[3] as Int,
            pendingContact = values[4] as PendingContactLink?,
            manualPhoneTarget = values[5] as CustomerRow?,
        )
    }

    val uiState: StateFlow<UiState> = combine(coreFlow, filtersFlow) { c, f ->
        UiState(
            reportRows = c.rows,
            savedCustomers = c.saved,
            isLoading = c.isLoading,
            error = c.error,
            message = c.message,
            lastReportName = c.lastReportName,
            lastReportSavedAt = c.lastReportSavedAt,
            searchQuery = f.searchQuery,
            cityFilter = f.cityFilter,
            asmFilter = f.asmFilter,
            selectedTab = f.selectedTab,
            pendingContact = f.pendingContact,
            manualPhoneTarget = f.manualPhoneTarget,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    init {
        restoreLastReport()
    }

    private fun restoreLastReport() {
        viewModelScope.launch {
            val cached = runCatching { repo.loadLastReport() }.getOrNull() ?: return@launch
            if (cached.rows.isNotEmpty()) {
                reportRows.value = cached.rows
                lastReportName.value = cached.fileName ?: "Last report"
                message.value = "Loaded last report (${cached.rows.size} customers)."
            }
        }
    }

    fun onSearchQueryChange(v: String) { searchQuery.value = v }
    fun onCityFilterChange(v: String) {
        cityFilter.value = v
        prefs.edit().putString("city_filter", v).apply()
    }
    fun onAsmFilterChange(v: String) {
        asmFilter.value = v
        prefs.edit().putString("asm_filter", v).apply()
    }
    fun onTabChange(v: Int) { selectedTab.value = v }
    fun clearError() { error.value = null }
    fun clearMessage() { message.value = null }

    fun importExcel(uri: Uri, displayName: String?) {
        if (loading.value) return
        viewModelScope.launch {
            loading.value = true
            error.value = null
            try {
                val rows = repo.parseExcel(uri)
                reportRows.value = rows
                lastReportName.value = displayName ?: "Report.xlsx"
                val savedAt = runCatching { repo.saveLastReport(lastReportName.value, rows) }.getOrNull()
                lastReportSavedAt.value = savedAt ?: System.currentTimeMillis()
                message.value = "Report loaded. ${rows.size} customers found."
            } catch (e: Exception) {
                error.value = "Could not read Excel: ${e.message ?: "unknown error"}"
            } finally {
                loading.value = false
            }
        }
    }


    fun beginContactLink(row: CustomerRow, pickedPhoneRaw: String) {
        val normalized = Formatters.normalizePhone(pickedPhoneRaw)
        if (normalized == null) {
            error.value = "Could not read a valid phone number from contact."
            return
        }
        pendingContact.value = PendingContactLink(
            customerNo = row.customerNo,
            customerName = row.customerName,
            city = row.city,
            asmName = row.asmName,
            pickedPhone = normalized,
        )
    }

    fun cancelContactLink() { pendingContact.value = null }

    fun confirmContactLink(onSaved: (() -> Unit)? = null) {
        val p = pendingContact.value ?: return
        viewModelScope.launch {
            val existing = uiState.value.savedCustomers.find { it.customerNo == p.customerNo }
            repo.upsertSaved(
                SavedCustomer(
                    customerNo = p.customerNo,
                    customerName = p.customerName,
                    city = p.city,
                    asmName = p.asmName,
                    phoneNumber = p.pickedPhone,
                    lastSentTimestamp = existing?.lastSentTimestamp,
                    followUpNote = existing?.followUpNote,
                )
            )
            pendingContact.value = null
            message.value = "Number saved for ${p.customerName}."
            onSaved?.invoke()
        }
    }

    fun openManualPhone(row: CustomerRow) { manualPhoneTarget.value = row }
    fun closeManualPhone() { manualPhoneTarget.value = null }

    fun saveManualPhone(row: CustomerRow, phoneRaw: String, onSaved: (() -> Unit)? = null) {
        val normalized = Formatters.normalizePhone(phoneRaw)
        if (normalized == null) {
            error.value = "Enter a valid phone number (10 digits)."
            return
        }
        viewModelScope.launch {
            val existing = uiState.value.savedCustomers.find { it.customerNo == row.customerNo }
            repo.upsertSaved(
                SavedCustomer(
                    customerNo = row.customerNo,
                    customerName = row.customerName,
                    city = row.city,
                    asmName = row.asmName,
                    phoneNumber = normalized,
                    lastSentTimestamp = existing?.lastSentTimestamp,
                    followUpNote = existing?.followUpNote,
                )
            )
            manualPhoneTarget.value = null
            message.value = "Number saved for ${row.customerName}."
            onSaved?.invoke()
        }
    }

    fun removeDedicated(customerNo: String) {
        viewModelScope.launch {
            repo.deleteSaved(customerNo)
            message.value = "Customer removed from My List."
        }
    }

    fun markSent(customerNo: String) {
        viewModelScope.launch { repo.markSent(customerNo, System.currentTimeMillis()) }
    }


    fun exportBackup(uri: Uri, onDone: ((Int) -> Unit)? = null) {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            try {
                val count = repo.exportBackup(uri)
                message.value = "Backup saved ($count customers)."
                onDone?.invoke(count)
            } catch (e: Exception) {
                error.value = "Backup export failed: ${e.message ?: "unknown error"}"
            } finally {
                loading.value = false
            }
        }
    }

    fun importBackup(uri: Uri, onDone: ((Int) -> Unit)? = null) {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            try {
                val count = repo.importBackup(uri)
                message.value = "Backup restored ($count customers)."
                onDone?.invoke(count)
            } catch (e: Exception) {
                error.value = "Backup import failed: ${e.message ?: "unknown error"}"
            } finally {
                loading.value = false
            }
        }
    }

    fun clearLoadedReport() {
        viewModelScope.launch {
            runCatching { repo.clearLastReport() }
            reportRows.value = emptyList()
            lastReportName.value = null
            lastReportSavedAt.value = null
            message.value = "Loaded report cleared. Saved numbers are kept."
        }
    }
}
