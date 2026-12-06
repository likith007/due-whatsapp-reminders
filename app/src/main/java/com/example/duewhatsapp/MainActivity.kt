package com.example.duewhatsapp

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duewhatsapp.data.db.SavedCustomer
import com.example.duewhatsapp.data.model.CustomerRow
import com.example.duewhatsapp.ui.theme.DueTheme
import com.example.duewhatsapp.util.Formatters
import com.example.duewhatsapp.util.MessageBuilder
import kotlinx.coroutines.launch
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DueTheme {
                val state by vm.uiState.collectAsStateWithLifecycle()
                DueAppScreen(state = state, vm = vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DueAppScreen(state: UiState, vm: MainViewModel) {
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Which customer row we are picking a contact for
    var pendingPickRow by remember { mutableStateOf<CustomerRow?>(null) }

    val excelPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = queryDisplayName(context, uri)
            vm.importExcel(uri, name)
        }
    }

    val contactPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val row = pendingPickRow
        pendingPickRow = null
        val contactUri = result.data?.data
        if (result.resultCode == android.app.Activity.RESULT_OK && contactUri != null && row != null) {
            val phone = resolvePhoneFromContactUri(context, contactUri)
            if (phone.isNullOrBlank()) {
                Toast.makeText(context, "No phone number found for selected contact.", Toast.LENGTH_LONG).show()
            } else {
                vm.beginContactLink(row, phone)
            }
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) vm.exportBackup(uri)
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) vm.importBackup(uri)
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbar.showSnackbar(it)
            vm.clearError()
        }
    }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    val savedByNo = remember(state.savedCustomers) { state.savedCustomers.associateBy { it.customerNo } }
    val reportByNo = remember(state.reportRows) { state.reportRows.associateBy { it.customerNo } }

    // All customers from report (for setup tab)
    val allRows = state.reportRows

    // Daily due list: saved dedicated customers that exist in today's report and have due > 0
    val dueCustomers = remember(state.reportRows, state.savedCustomers) {
        val savedNos = state.savedCustomers.associateBy { it.customerNo }
        state.reportRows
            .filter { it.total31To90 > 0.0 && savedNos.containsKey(it.customerNo) }
            .map { row -> DueCustomer(row = row, saved = savedNos[row.customerNo]) }
            .sortedByDescending { it.row.total31To90 }
    }

    val totalDue = dueCustomers.sumOf { it.row.total31To90 }
    val sentToday = dueCustomers.count { Formatters.isSentToday(it.saved?.lastSentTimestamp) }

    // Filters
    val cities = remember(allRows) {
        listOf("All Cities") + allRows.map { it.city.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val asms = remember(allRows) {
        listOf("All ASMs") + allRows.map { it.asmName.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }

    fun matchesFilters(row: CustomerRow): Boolean {
        val q = state.searchQuery.trim().lowercase()
        val matchesQuery = q.isBlank() ||
            row.customerNo.lowercase().contains(q) ||
            row.customerName.lowercase().contains(q)
        val matchesCity = state.cityFilter == "All Cities" || row.city == state.cityFilter
        val matchesAsm = state.asmFilter == "All ASMs" || row.asmName == state.asmFilter
        return matchesQuery && matchesCity && matchesAsm
    }

    val filteredDue = remember(dueCustomers, state.searchQuery, state.cityFilter, state.asmFilter) {
        dueCustomers.filter { matchesFilters(it.row) }
    }
    val filteredAll = remember(allRows, state.searchQuery, state.cityFilter, state.asmFilter, state.savedCustomers) {
        allRows.filter { matchesFilters(it) }
            .sortedWith(compareBy<CustomerRow> { !savedByNo.containsKey(it.customerNo) }
                .thenByDescending { it.total31To90 }
                .thenBy { it.customerName.lowercase() })
    }

    // Confirmation dialog for contact linking
    val pending = state.pendingContact
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { vm.cancelContactLink() },
            title = { Text("Confirm Contact Link") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Save this mobile number for the selected customer?")
                    Spacer(Modifier.height(4.dp))
                    Text("Customer Name: ${pending.customerName}", fontWeight = FontWeight.SemiBold)
                    Text("Customer Code: ${pending.customerNo}", fontWeight = FontWeight.SemiBold)
                    Text("City: ${pending.city.ifBlank { "-" }}")
                    Text("Mobile Number: ${Formatters.displayPhone(pending.pickedPhone)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(onClick = { vm.confirmContactLink() }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { vm.cancelContactLink() }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Due Reminders", fontWeight = FontWeight.Bold)
                        state.lastReportName?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                actions = {
                    IconButton(onClick = { excelPicker.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel", "*/*")) }) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Upload Excel")
                    }
                    IconButton(onClick = { exportBackupLauncher.launch("due_whatsapp_backup.json") }) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Backup")
                    }
                    IconButton(onClick = { importBackupLauncher.launch(arrayOf("application/json", "text/*", "*/*")) }) {
                        Icon(Icons.Default.Restore, contentDescription = "Restore")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (state.isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Working...", style = MaterialTheme.typography.bodyMedium)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    SummaryCard(
                        totalDedicated = state.savedCustomers.size,
                        totalDue = totalDue,
                        sentToday = sentToday,
                        onUpload = { excelPicker.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel", "*/*")) }
                    )
                }

                item {
                    FilterSection(
                        searchQuery = state.searchQuery,
                        onSearchChange = vm::onSearchQueryChange,
                        cityFilter = state.cityFilter,
                        cities = cities,
                        onCityChange = vm::onCityFilterChange,
                        asmFilter = state.asmFilter,
                        asms = asms,
                        onAsmChange = vm::onAsmFilterChange,
                    )
                }

                item {
                    TabRow(selectedTabIndex = state.selectedTab) {
                        Tab(
                            selected = state.selectedTab == 0,
                            onClick = { vm.onTabChange(0) },
                            text = { Text("My Customers (${filteredDue.size})") }
                        )
                        Tab(
                            selected = state.selectedTab == 1,
                            onClick = { vm.onTabChange(1) },
                            text = { Text("All Customers (${filteredAll.size})") }
                        )
                    }
                }

                if (state.selectedTab == 0) {
                    item {
                        DailyDueActions(
                            hasReport = state.reportRows.isNotEmpty(),
                            selectedCount = state.selectedCustomerNos.size,
                            selectableCount = filteredDue.count { it.phoneNumber != null },
                            onSelectAll = { vm.selectAllDue(filteredDue) },
                            onClear = { vm.clearSelection() },
                            onSendSelected = {
                                val selected = filteredDue.filter { state.selectedCustomerNos.contains(it.customerNo) && it.phoneNumber != null }
                                if (selected.isEmpty()) {
                                    Toast.makeText(context, "Select customers with linked phone numbers.", Toast.LENGTH_SHORT).show()
                                } else {
                                    sendWhatsAppBatch(context, selected, onEachSent = { vm.markSent(it) })
                                }
                            }
                        )
                    }

                    if (state.reportRows.isEmpty()) {
                        item { EmptyState("Upload today's Excel report to see your dedicated customers with dues.") }
                    } else if (filteredDue.isEmpty()) {
                        item { EmptyState("No saved dedicated customers with 31–90 day due found in this report.") }
                    } else {
                        items(filteredDue, key = { "due_${it.customerNo}" }) { item ->
                            DueCustomerCard(
                                item = item,
                                selected = state.selectedCustomerNos.contains(item.customerNo),
                                onToggleSelect = { vm.toggleSelection(item.customerNo) },
                                onSend = {
                                    val phone = item.phoneNumber
                                    if (phone.isNullOrBlank()) {
                                        Toast.makeText(context, "Link a phone number first.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        sendWhatsApp(context, phone, MessageBuilder.build(item.row))
                                        vm.markSent(item.customerNo)
                                    }
                                },
                                onCall = {
                                    val phone = item.phoneNumber
                                    if (phone.isNullOrBlank()) {
                                        Toast.makeText(context, "Link a phone number first.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        dialNumber(context, phone)
                                    }
                                },
                                onPickContact = {
                                    pendingPickRow = item.row
                                    contactPicker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
                                },
                                onRemove = { vm.removeDedicated(item.customerNo) }
                            )
                        }
                    }
                } else {
                    item {
                        SetupHint(hasReport = state.reportRows.isNotEmpty())
                    }
                    if (state.reportRows.isEmpty()) {
                        item { EmptyState("Upload an Excel report to browse all customers and set up your dedicated list.") }
                    } else if (filteredAll.isEmpty()) {
                        item { EmptyState("No customers match your search/filter.") }
                    } else {
                        items(filteredAll, key = { "all_${it.customerNo}" }) { row ->
                            val saved = savedByNo[row.customerNo]
                            AllCustomerCard(
                                row = row,
                                saved = saved,
                                onPickContact = {
                                    pendingPickRow = row
                                    contactPicker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
                                },
                                onSaveWithoutPhone = {
                                    // Phone is required for reminders; prompt to link contact.
                                    Toast.makeText(context, "Pick a contact number to save this customer.", Toast.LENGTH_SHORT).show()
                                    pendingPickRow = row
                                    contactPicker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
                                },
                                onRemove = { vm.removeDedicated(row.customerNo) },
                                onCall = { saved?.phoneNumber?.let { dialNumber(context, it) } },
                                onSend = {
                                    val phone = saved?.phoneNumber
                                    if (phone == null) {
                                        Toast.makeText(context, "Link a phone number first.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        sendWhatsApp(context, phone, MessageBuilder.build(row))
                                        vm.markSent(row.customerNo)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    totalDedicated: Int,
    totalDue: Double,
    sentToday: Int,
    onUpload: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Today's Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                FilledTonalButton(onClick = onUpload) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upload Excel")
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox("Dedicated", totalDedicated.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                StatBox("31–90 Due", Formatters.inr(totalDue), Modifier.weight(1.4f), Color(0xFFB71C1C))
                StatBox("Sent Today", sentToday.toString(), Modifier.weight(1f), Color(0xFF1B6B3A))
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSection(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    cityFilter: String,
    cities: List<String>,
    onCityChange: (String) -> Unit,
    asmFilter: String,
    asms: List<String>,
    onAsmChange: (String) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Search by Customer Code or Name") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { onSearchChange("") }) { Icon(Icons.Default.Clear, contentDescription = "Clear") }
                }
            }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FilterDropdown(
                label = "City",
                value = cityFilter,
                options = cities,
                onSelect = onCityChange,
                modifier = Modifier.weight(1f)
            )
            FilterDropdown(
                label = "ASM",
                value = asmFilter,
                options = asms,
                onSelect = onAsmChange,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterDropdown(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            singleLine = true,
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DailyDueActions(
    hasReport: Boolean,
    selectedCount: Int,
    selectableCount: Int,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    onSendSelected: () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Shows only your saved dedicated customers who have 31–90 day due in today's uploaded report.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onSelectAll, enabled = hasReport && selectableCount > 0) { Text("Select All") }
            OutlinedButton(onClick = onClear, enabled = selectedCount > 0) { Text("Clear") }
            Spacer(Modifier.weight(1f))
            Button(onClick = onSendSelected, enabled = selectedCount > 0) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Send ($selectedCount)")
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun SetupHint(hasReport: Boolean) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(
            "One-time setup: pick a customer from the report and link their mobile number from Contacts. The mapping is saved permanently (by Customer Code).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!hasReport) {
            Spacer(Modifier.height(4.dp))
            Text("Upload a report first to load customers.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider()
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DueCustomerCard(
    item: DueCustomer,
    selected: Boolean,
    onToggleSelect: () -> Unit,
    onSend: () -> Unit,
    onCall: () -> Unit,
    onPickContact: () -> Unit,
    onRemove: () -> Unit,
) {
    val row = item.row
    val saved = item.saved
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggleSelect() },
                enabled = item.phoneNumber != null
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(row.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CodeBadge(row.customerNo)
                    saved?.lastSentTimestamp?.let { ts ->
                        val label = Formatters.cooldownLabel(ts)
                        if (label != null) CooldownBadge(label)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${row.city.ifBlank { "-" }} • ${row.asmName.ifBlank { "-" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Due (31–90d): ${Formatters.inr(row.total31To90)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFB71C1C),
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (saved?.phoneNumber != null) {
                        AssistChip(
                            onClick = onPickContact,
                            label = { Text(Formatters.displayPhone(saved.phoneNumber)) },
                            leadingIcon = { Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    } else {
                        AssistChip(
                            onClick = onPickContact,
                            label = { Text("+ Link Contact") },
                            leadingIcon = { Icon(Icons.Default.AddLink, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            colors = AssistChipDefaults.assistChipColors(labelColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCall, enabled = item.phoneNumber != null) {
                        Icon(Icons.Default.Call, contentDescription = "Call")
                    }
                    IconButton(onClick = onSend, enabled = item.phoneNumber != null) {
                        Icon(Icons.Default.Send, contentDescription = "Send WhatsApp", tint = if (item.phoneNumber != null) Color(0xFF1B6B3A) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f))
                    }
                    IconButton(onClick = onPickContact) {
                        Icon(Icons.Default.Link, contentDescription = "Link / Change number")
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove from dedicated", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AllCustomerCard(
    row: CustomerRow,
    saved: SavedCustomer?,
    onPickContact: () -> Unit,
    onSaveWithoutPhone: () -> Unit,
    onRemove: () -> Unit,
    onCall: () -> Unit,
    onSend: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(row.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CodeBadge(row.customerNo)
                        if (saved != null) {
                            Surface(color = Color(0xFFDFF5E6), shape = RoundedCornerShape(6.dp)) {
                                Text("Saved", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, color = Color(0xFF1B6B3A), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                if (saved == null) {
                    FilledTonalButton(onClick = onSaveWithoutPhone) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add")
                    }
                } else {
                    TextButton(onClick = onRemove) { Text("Remove", color = MaterialTheme.colorScheme.error) }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "${row.city.ifBlank { "-" }} • ${row.asmName.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Due (31–90d): ${Formatters.inr(row.total31To90)}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (row.total31To90 > 0) Color(0xFFB71C1C) else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (saved?.phoneNumber != null) {
                    AssistChip(
                        onClick = onPickContact,
                        label = { Text(Formatters.displayPhone(saved.phoneNumber)) },
                        leadingIcon = { Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                } else {
                    AssistChip(
                        onClick = onPickContact,
                        label = { Text("+ Link Contact") },
                        leadingIcon = { Icon(Icons.Default.AddLink, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
                Spacer(Modifier.weight(1f))
                if (saved != null) {
                    IconButton(onClick = onCall) { Icon(Icons.Default.Call, contentDescription = "Call") }
                    IconButton(onClick = onSend) { Icon(Icons.Default.Send, contentDescription = "Send", tint = Color(0xFF1B6B3A)) }
                }
            }
        }
    }
}

@Composable
private fun CodeBadge(code: String) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = "Code: $code",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CooldownBadge(label: String) {
    Surface(color = Color(0xFFFFF3E0), shape = RoundedCornerShape(6.dp)) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFFEF6C00), modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFEF6C00), fontWeight = FontWeight.Medium)
        }
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (c.moveToFirst() && idx >= 0) c.getString(idx) else null
        }
    }.getOrNull()
}

private fun resolvePhoneFromContactUri(context: Context, contactUri: Uri): String? {
    // ACTION_PICK for Phone.CONTENT_URI usually returns a phone-content URI with NUMBER column.
    // Handle both phone URIs and contact URIs defensively.
    return runCatching {
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        // First try: direct phone URI (expected case)
        context.contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            if (cursor.moveToFirst() && idx >= 0) {
                val n = cursor.getString(idx)
                if (!n.isNullOrBlank()) return@runCatching n
            }
        }
        // Second try: contact URI -> look up phone numbers
        val contactId = runCatching {
            context.contentResolver.query(contactUri, arrayOf(ContactsContract.Contacts._ID), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts._ID)) else null
            }
        }.getOrNull()
        if (contactId != null) {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID}=?",
                arrayOf(contactId),
                null
            )?.use { c ->
                val idx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                if (c.moveToFirst() && idx >= 0) c.getString(idx) else null
            }
        } else null
    }.getOrNull()
}

private fun sendWhatsApp(context: Context, phone91Digits: String, message: String) {
    val encoded = URLEncoder.encode(message, "UTF-8")
    val url = "https://wa.me/$phone91Digits?text=$encoded"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        // Prefer WhatsApp if installed, but fall back to any handler (browser/chooser)
        setPackage("com.whatsapp")
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            val fallback = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(fallback)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open WhatsApp: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

private fun sendWhatsAppBatch(context: Context, items: List<DueCustomer>, onEachSent: (String) -> Unit) {
    // WhatsApp doesn't support true multi-send to different numbers in one intent.
    // We send the first one and mark it; user returns and taps Send for the next.
    // This is the safest/reliable Android behavior.
    val first = items.firstOrNull() ?: return
    val phone = first.phoneNumber ?: return
    sendWhatsApp(context, phone, MessageBuilder.build(first.row))
    onEachSent(first.customerNo)
    if (items.size > 1) {
        Toast.makeText(
            context,
            "Opened WhatsApp for ${first.row.customerName}. ${items.size - 1} more selected — send them next (WhatsApp allows one chat at a time).",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun dialNumber(context: Context, phone91Digits: String) {
    val number = if (phone91Digits.startsWith("91") && phone91Digits.length == 12) "+$phone91Digits" else "+$phone91Digits"
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
    runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(context, "Could not open dialer.", Toast.LENGTH_SHORT).show()
    }
}
