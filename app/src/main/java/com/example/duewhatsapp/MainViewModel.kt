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
import java.time.LocalDate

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
    val searchQuery: String = "",
    val cityFilter: String = "All Cities",
    val asmFilter: String = "All ASMs",
    val selectedTab: Int = 0, // 0 = Remind, 1 = Setup
    val selectedCustomerNos: Set<String> = emptySet(),
    val pendingContact: PendingContactLink? = null,
    val manualPhoneTarget: CustomerRow? = null,
    val skippedToday: Set<String> = emptySet(),
    val hideSentToday: Boolean = false,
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
    private val searchQuery = MutableStateFlow("")
    private val cityFilter = MutableStateFlow(prefs.getString("city_filter", "All Cities") ?: "All Cities")
    private val asmFilter = MutableStateFlow(prefs.getString("asm_filter", "All ASMs") ?: "All ASMs")
    private val selectedTab = MutableStateFlow(0)
    private val selectedCustomerNos = MutableStateFlow<Set<String>>(emptySet())
    private val pendingContact = MutableStateFlow<PendingContactLink?>(null)
    private val manualPhoneTarget = MutableStateFlow<CustomerRow?>(null)
    private val hideSentToday = MutableStateFlow(prefs.getBoolean("hide_sent_today", false))
    private val skippedToday = MutableStateFlow(loadSkippedToday())

    private data class Core(
        val rows: List<CustomerRow>,
        val saved: List<SavedCustomer>,
        val isLoading: Boolean,
        val error: String?,
        val message: String?,
        val lastReportName: String?,
    )
    private data class Filters(
        val searchQuery: String,
        val cityFilter: String,
        val asmFilter: String,
        val selectedTab: Int,
        val selectedCustomerNos: Set<String>,
        val pendingContact: PendingContactLink?,
    )
    private data class Extras(
        val manualPhoneTarget: CustomerRow?,
        val skippedToday: Set<String>,
        val hideSentToday: Boolean,
    )

    private val coreFlow = combine(
        reportRows, repo.observeSaved(), loading, error, message, lastReportName
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        Core(
            rows = values[0] as List<CustomerRow>,
            saved = values[1] as List<SavedCustomer>,
            isLoading = values[2] as Boolean,
            error = values[3] as String?,
            message = values[4] as String?,
            lastReportName = values[5] as String?,
        )
    }

    private val filtersFlow = combine(
        searchQuery, cityFilter, asmFilter, selectedTab, selectedCustomerNos, pendingContact
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        Filters(
            searchQuery = values[0] as String,
            cityFilter = values[1] as String,
            asmFilter = values[2] as String,
            selectedTab = values[3] as Int,
            selectedCustomerNos = values[4] as Set<String>,
            pendingContact = values[5] as PendingContactLink?,
        )
    }

    private val extrasFlow = combine(manualPhoneTarget, skippedToday, hideSentToday) { m, s, hs ->
        Extras(m, s, hs)
    }

    val uiState: StateFlow<UiState> = combine(coreFlow, filtersFlow, extrasFlow) { c, f, e ->
        UiState(
            reportRows = c.rows,
            savedCustomers = c.saved,
            isLoading = c.isLoading,
            error = c.error,
            message = c.message,
            lastReportName = c.lastReportName,
            searchQuery = f.searchQuery,
            cityFilter = f.cityFilter,
            asmFilter = f.asmFilter,
            selectedTab = f.selectedTab,
            selectedCustomerNos = f.selectedCustomerNos,
            pendingContact = f.pendingContact,
            manualPhoneTarget = e.manualPhoneTarget,
            skippedToday = e.skippedToday,
            hideSentToday = e.hideSentToday,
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
                val validNos = cached.rows.filter { it.hasAnyOutstanding() }.map { it.customerNo }.toSet()
                selectedCustomerNos.value = selectedCustomerNos.value.intersect(validNos)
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
    fun setHideSentToday(v: Boolean) {
        hideSentToday.value = v
        prefs.edit().putBoolean("hide_sent_today", v).apply()
    }

    fun importExcel(uri: Uri, displayName: String?) {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            try {
                val rows = repo.parseExcel(uri)
                reportRows.value = rows
                lastReportName.value = displayName ?: "Report.xlsx"
                val validNos = rows.filter { it.hasAnyOutstanding() }.map { it.customerNo }.toSet()
                selectedCustomerNos.value = selectedCustomerNos.value.intersect(validNos)
                skippedToday.value = loadSkippedToday()
                runCatching { repo.saveLastReport(lastReportName.value, rows) }
                message.value = "Report loaded. ${rows.size} customers found with amount."
            } catch (e: Exception) {
                error.value = "Could not read Excel: ${e.message ?: "unknown error"}"
            } finally {
                loading.value = false
            }
        }
    }

    fun toggleSelection(customerNo: String) {
        val current = selectedCustomerNos.value.toMutableSet()
        if (!current.add(customerNo)) current.remove(customerNo)
        selectedCustomerNos.value = current
    }

    fun selectAllVisible(customerNos: List<String>) {
        selectedCustomerNos.value = customerNos.toSet()
    }

    fun selectUnsentVisible(items: List<DueCustomer>) {
        selectedCustomerNos.value = items
            .filter { !it.phoneNumber.isNullOrBlank() && !Formatters.isSentToday(it.saved?.lastSentTimestamp) }
            .map { it.customerNo }
            .toSet()
    }

    fun clearSelection() { selectedCustomerNos.value = emptySet() }

    fun deselect(customerNo: String) {
        selectedCustomerNos.value = selectedCustomerNos.value - customerNo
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

    fun confirmContactLink() {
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
        }
    }

    fun openManualPhone(row: CustomerRow) { manualPhoneTarget.value = row }
    fun closeManualPhone() { manualPhoneTarget.value = null }

    fun saveManualPhone(row: CustomerRow, phoneRaw: String) {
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
        }
    }

    fun removeDedicated(customerNo: String) {
        viewModelScope.launch {
            repo.deleteSaved(customerNo)
            selectedCustomerNos.value = selectedCustomerNos.value - customerNo
            message.value = "Customer removed from My List."
        }
    }

    fun markSent(customerNo: String) {
        viewModelScope.launch { repo.markSent(customerNo, System.currentTimeMillis()) }
    }

    fun toggleSkippedToday(customerNo: String) {
        val next = skippedToday.value.toMutableSet().also {
            if (!it.add(customerNo)) it.remove(customerNo)
        }
        skippedToday.value = next
        persistSkippedToday(next)
    }

    private fun skippedKey(): String = "skipped_" + LocalDate.now().toString()
    private fun loadSkippedToday(): Set<String> = prefs.getStringSet(skippedKey(), emptySet())?.toSet() ?: emptySet()
    private fun persistSkippedToday(set: Set<String>) { prefs.edit().putStringSet(skippedKey(), set).apply() }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            try {
                val count = repo.exportBackup(uri)
                message.value = "Backup saved ($count customers)."
            } catch (e: Exception) {
                error.value = "Backup export failed: ${e.message ?: "unknown error"}"
            } finally {
                loading.value = false
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            try {
                val count = repo.importBackup(uri)
                message.value = "Backup restored ($count customers)."
            } catch (e: Exception) {
                error.value = "Backup import failed: ${e.message ?: "unknown error"}"
            } finally {
                loading.value = false
            }
        }
    }
}
