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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
    val clipboard = LocalClipboardManager.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var pendingPickRow by remember { mutableStateOf<CustomerRow?>(null) }
    var pendingDelete by remember { mutableStateOf<CustomerRow?>(null) }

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
    ) { uri -> if (uri != null) vm.exportBackup(uri) }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) vm.importBackup(uri) }

    LaunchedEffect(state.error) {
        state.error?.let { snackbar.showSnackbar(it); vm.clearError() }
    }
    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); vm.clearMessage() }
    }

    val savedByNo = remember(state.savedCustomers) { state.savedCustomers.associateBy { it.customerNo } }
    val allRows = state.reportRows

    val savedReportRows = remember(state.reportRows, state.savedCustomers) {
        val savedNos = state.savedCustomers.associateBy { it.customerNo }
        state.reportRows.filter { savedNos.containsKey(it.customerNo) }
    }
    val dueCustomers = remember(savedReportRows, state.savedCustomers) {
        val savedNos = state.savedCustomers.associateBy { it.customerNo }
        savedReportRows
            .filter { it.hasOverdue() }
            .map { row -> DueCustomer(row = row, saved = savedNos[row.customerNo]) }
            .sortedWith(compareByDescending<DueCustomer> { it.row.dueAbove90 }.thenByDescending { it.row.overdue31Plus })
    }

    val totalNotDue = remember(savedReportRows) { savedReportRows.sumOf { it.notDue0To30 } }
    val totalOverdue = remember(savedReportRows) { savedReportRows.sumOf { it.overdue31Plus } }
    val totalOutstanding = remember(savedReportRows) { savedReportRows.sumOf { it.totalOutstanding } }
    val sentToday = remember(dueCustomers) { dueCustomers.count { Formatters.isSentToday(it.saved?.lastSentTimestamp) } }

    val cities = remember(allRows) {
        listOf("All Cities") + allRows.map { it.city.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val asms = remember(allRows) {
        listOf("All ASMs") + allRows.map { it.asmName.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }

    fun matchesFilters(row: CustomerRow): Boolean {
        val q = state.searchQuery.trim().lowercase()
        val matchesQuery = q.isBlank() || row.customerNo.lowercase().contains(q) || row.customerName.lowercase().contains(q)
        val matchesCity = state.cityFilter == "All Cities" || row.city == state.cityFilter
        val matchesAsm = state.asmFilter == "All ASMs" || row.asmName == state.asmFilter
        return matchesQuery && matchesCity && matchesAsm
    }

    var bucket by rememberSaveable { mutableStateOf("overdue") } // overdue | notdue | all
    LaunchedEffect(bucket) { vm.clearSelection() }

    val baseDueCustomers = remember(savedReportRows, state.savedCustomers, bucket) {
        val savedNos = state.savedCustomers.associateBy { it.customerNo }
        val rows = when (bucket) {
            "notdue" -> savedReportRows.filter { it.notDue0To30 > 0.0 && !it.hasOverdue() }
            "all" -> savedReportRows.filter { it.hasAnyOutstanding() }
            else -> savedReportRows.filter { it.hasOverdue() }
        }
        rows.map { row -> DueCustomer(row = row, saved = savedNos[row.customerNo]) }
            .sortedWith(
                compareByDescending<DueCustomer> { it.row.dueAbove90 }
                    .thenByDescending { it.row.overdue31Plus }
                    .thenByDescending { it.row.totalOutstanding }
                    .thenBy { it.row.customerName.lowercase() }
            )
    }

    val filteredDue = remember(baseDueCustomers, state.searchQuery, state.cityFilter, state.asmFilter, state.hideSentToday, state.hideSkippedToday, state.skippedToday) {
        baseDueCustomers.filter { item ->
            matchesFilters(item.row) &&
                (!state.hideSentToday || !Formatters.isSentToday(item.saved?.lastSentTimestamp)) &&
                (!state.hideSkippedToday || !state.skippedToday.contains(item.customerNo))
        }
    }
    val filteredAll = remember(allRows, state.searchQuery, state.cityFilter, state.asmFilter, state.savedCustomers) {
        allRows.filter { matchesFilters(it) }
            .sortedWith(compareBy<CustomerRow> { !savedByNo.containsKey(it.customerNo) }
                .thenByDescending { it.overdue31Plus }
                .thenByDescending { it.totalOutstanding }
                .thenBy { it.customerName.lowercase() })
    }

    val selectedDueItems = remember(filteredDue, state.selectedCustomerNos) {
        filteredDue.filter { state.selectedCustomerNos.contains(it.customerNo) }
    }
    val selectedTotal = remember(selectedDueItems, bucket) {
        when (bucket) {
            "notdue" -> selectedDueItems.sumOf { it.row.notDue0To30 }
            "all" -> selectedDueItems.sumOf { it.row.totalOutstanding }
            else -> selectedDueItems.sumOf { it.row.overdue31Plus }
        }
    }
    val nextPending = remember(selectedDueItems) { selectedDueItems.firstOrNull { it.phoneNumber != null } }

    // Contact link confirmation
    val pending = state.pendingContact
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { vm.cancelContactLink() },
            icon = { Icon(Icons.Default.ContactPhone, contentDescription = null) },
            title = { Text("Confirm Contact Link") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Save this mobile number for the selected customer?")
                    Spacer(Modifier.height(4.dp))
                    InfoLine("Customer Name", pending.customerName)
                    InfoLine("Customer Code", pending.customerNo)
                    InfoLine("City", pending.city.ifBlank { "-" })
                    InfoLine("Mobile Number", Formatters.displayPhone(pending.pickedPhone), valueColor = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = { Button(onClick = { vm.confirmContactLink() }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { vm.cancelContactLink() }) { Text("Cancel") } }
        )
    }

    // Manual phone dialog
    val manualTarget = state.manualPhoneTarget
    if (manualTarget != null) {
        ManualPhoneDialog(
            row = manualTarget,
            initialPhone = savedByNo[manualTarget.customerNo]?.phoneNumber ?: "",
            onDismiss = { vm.closeManualPhone() },
            onSave = { phone -> vm.saveManualPhone(manualTarget, phone) }
        )
    }

    // Delete confirmation
    val del = pendingDelete
    if (del != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            icon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Remove dedicated customer?") },
            text = { Text("Remove ${del.customerName} (${del.customerNo}) from your saved list? You can add again later.") },
            confirmButton = {
                Button(onClick = { vm.removeDedicated(del.customerNo); pendingDelete = null }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Due Reminders", fontWeight = FontWeight.Bold)
                        Text(
                            state.lastReportName ?: "No report uploaded",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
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
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            AnimatedVisibility(
                visible = state.selectedTab == 0 && nextPending != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ExtendedFloatingActionButton(
                    onClick = {
                        val item = nextPending ?: return@ExtendedFloatingActionButton
                        val phone = item.phoneNumber ?: return@ExtendedFloatingActionButton
                        sendWhatsApp(context, phone, MessageBuilder.build(item.row))
                        vm.markSent(item.customerNo)
                        vm.deselect(item.customerNo)
                        val remaining = selectedDueItems.count { it.customerNo != item.customerNo && it.phoneNumber != null }
                        if (remaining > 0) {
                            Toast.makeText(context, "Opened WhatsApp for ${item.row.customerName}. $remaining left.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null) },
                    text = {
                        val count = selectedDueItems.count { it.phoneNumber != null }
                        Text("Send next ($count)")
                    }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                AnimatedVisibility(visible = state.isLoading) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Working...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                SummaryCard(
                    reportName = state.lastReportName,
                    totalDedicated = state.savedCustomers.size,
                    totalNotDue = totalNotDue,
                    totalOverdue = totalOverdue,
                    totalOutstanding = totalOutstanding,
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
                TabRow(
                    selectedTabIndex = state.selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = state.selectedTab == 0,
                        onClick = { vm.onTabChange(0) },
                        text = { Text("Remind") },
                        icon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null) }
                    )
                    Tab(
                        selected = state.selectedTab == 1,
                        onClick = { vm.onTabChange(1) },
                        text = { Text("Setup") },
                        icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) }
                    )
                }
            }

            if (state.selectedTab == 0) {
                item {
                    BucketTiles(
                        selected = bucket,
                        notDueAmount = totalNotDue,
                        overdueAmount = totalOverdue,
                        totalAmount = totalOutstanding,
                        notDueCount = savedReportRows.count { it.notDue0To30 > 0.0 && !it.hasOverdue() },
                        overdueCount = savedReportRows.count { it.hasOverdue() },
                        totalCount = savedReportRows.count { it.hasAnyOutstanding() },
                        onSelect = { bucket = it }
                    )
                }
                item {
                    DailyDueActions(
                        hasReport = state.reportRows.isNotEmpty(),
                        bucket = bucket,
                        selectedCount = state.selectedCustomerNos.size,
                        selectedTotal = selectedTotal,
                        selectableCount = filteredDue.count { it.phoneNumber != null },
                        hideSentToday = state.hideSentToday,
                        hideSkippedToday = state.hideSkippedToday,
                        onToggleHideSent = { vm.setHideSentToday(!state.hideSentToday) },
                        onToggleHideSkipped = { vm.setHideSkippedToday(!state.hideSkippedToday) },
                        onSelectAll = { vm.selectAllDue(filteredDue) },
                        onSelectUnsent = { vm.selectUnsentDue(filteredDue) },
                        onClear = { vm.clearSelection() },
                    )
                }

                if (state.reportRows.isEmpty()) {
                    item { EmptyState("Upload today's Excel report to see your dedicated customers with dues.") }
                } else if (filteredDue.isEmpty()) {
                    item {
                        val msg = when (bucket) {
                            "notdue" -> "No saved customers with 0–30 day amount (not due yet) in this report."
                            "all" -> "No saved customers with outstanding amount in this report."
                            else -> "No saved customers with 31+ day overdue. Try another tile or clear filters."
                        }
                        EmptyState(msg)
                    }
                } else {
                    items(filteredDue, key = { "due_${it.customerNo}" }) { item ->
                        DueCustomerCard(
                            item = item,
                            selected = state.selectedCustomerNos.contains(item.customerNo),
                            skippedToday = state.skippedToday.contains(item.customerNo),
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
                                if (phone.isNullOrBlank()) Toast.makeText(context, "Link a phone number first.", Toast.LENGTH_SHORT).show()
                                else dialNumber(context, phone)
                            },
                            onPickContact = {
                                pendingPickRow = item.row
                                contactPicker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
                            },
                            onManualPhone = { vm.openManualPhone(item.row) },
                            onCopyPhone = {
                                item.phoneNumber?.let {
                                    clipboard.setText(AnnotatedString(Formatters.displayPhone(it)))
                                    Toast.makeText(context, "Phone copied", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onToggleSkip = { vm.toggleSkippedToday(item.customerNo) },
                            onRemove = { pendingDelete = item.row }
                        )
                    }
                }
            } else {
                item { SetupHint(hasReport = state.reportRows.isNotEmpty()) }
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
                            onManualPhone = { vm.openManualPhone(row) },
                            onRemove = { pendingDelete = row },
                            onCall = { saved?.phoneNumber?.let { dialNumber(context, it) } },
                            onSend = {
                                val phone = saved?.phoneNumber
                                if (phone == null) Toast.makeText(context, "Link a phone number first.", Toast.LENGTH_SHORT).show()
                                else { sendWhatsApp(context, phone, MessageBuilder.build(row)); vm.markSent(row.customerNo) }
                            },
                            onCopyPhone = {
                                saved?.phoneNumber?.let {
                                    clipboard.setText(AnnotatedString(Formatters.displayPhone(it)))
                                    Toast.makeText(context, "Phone copied", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row {
        Text("$label: ", fontWeight = FontWeight.SemiBold)
        Text(value, color = valueColor)
    }
}

@Composable
private fun ManualPhoneDialog(
    row: CustomerRow,
    initialPhone: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var phone by rememberSaveable(initialPhone) { mutableStateOf(initialPhone) }
    val normalized = Formatters.normalizePhone(phone)
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Phone, contentDescription = null) },
        title = { Text("Add / Edit Mobile Number") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(row.customerName, fontWeight = FontWeight.SemiBold)
                Text("Code: ${row.customerNo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile number") },
                    placeholder = { Text("9876543210") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    supportingText = {
                        Text(if (normalized != null) "Will save as: ${Formatters.displayPhone(normalized)}" else "Enter 10-digit mobile number")
                    }
                )
            }
        },
        confirmButton = { Button(onClick = { onSave(phone) }, enabled = normalized != null) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SummaryCard(
    reportName: String?,
    totalDedicated: Int,
    totalNotDue: Double,
    totalOverdue: Double,
    totalOutstanding: Double,
    sentToday: Int,
    onUpload: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Payment Reminder", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        if (reportName.isNullOrBlank()) "Upload today's Excel report to start" else reportName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalButton(onClick = onUpload) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upload")
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox("0–30 (Not due)", Formatters.inr(totalNotDue), Modifier.weight(1f), Color(0xFF2E7D32))
                StatBox("31–90+ (Overdue)", Formatters.inr(totalOverdue), Modifier.weight(1f), Color(0xFFC62828))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox("Total Outstanding", Formatters.inr(totalOutstanding), Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                StatBox("Sent today / Dedicated", "$sentToday / $totalDedicated", Modifier.weight(1f), MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Tip: pick a bucket below, select customers, then tap “Send next”.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
            shape = RoundedCornerShape(16.dp),
            label = { Text("Search code or name") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { onSearchChange("") }) { Icon(Icons.Default.Clear, contentDescription = "Clear") }
                }
            }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FilterDropdown(label = "City", value = cityFilter, options = cities, onSelect = onCityChange, modifier = Modifier.weight(1f))
            FilterDropdown(label = "ASM", value = asmFilter, options = asms, onSelect = onAsmChange, modifier = Modifier.weight(1f))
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
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BucketTiles(
    selected: String,
    notDueAmount: Double,
    overdueAmount: Double,
    totalAmount: Double,
    notDueCount: Int,
    overdueCount: Int,
    totalCount: Int,
    onSelect: (String) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Buckets (tap to view / send)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BucketTile(
                title = "0–30 Days",
                subtitle = "Not due yet",
                amount = Formatters.inr(notDueAmount),
                count = "$notDueCount customers",
                selected = selected == "notdue",
                accent = Color(0xFF2E7D32),
                onClick = { onSelect("notdue") },
                modifier = Modifier.weight(1f)
            )
            BucketTile(
                title = "31–Above 90",
                subtitle = "Overdue",
                amount = Formatters.inr(overdueAmount),
                count = "$overdueCount customers",
                selected = selected == "overdue",
                accent = Color(0xFFC62828),
                onClick = { onSelect("overdue") },
                modifier = Modifier.weight(1f)
            )
        }
        BucketTile(
            title = "Total Outstanding",
            subtitle = "0–30 + 31–Above 90",
            amount = Formatters.inr(totalAmount),
            count = "$totalCount customers",
            selected = selected == "all",
            accent = MaterialTheme.colorScheme.primary,
            onClick = { onSelect("all") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BucketTile(
    title: String,
    subtitle: String,
    amount: String,
    count: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (selected) accent.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(accent))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = accent, modifier = Modifier.weight(1f))
                if (selected) {
                    SmallPill("Selected", bg = accent.copy(alpha = 0.15f), fg = accent)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Text(amount, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(count, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyDueActions(
    hasReport: Boolean,
    bucket: String,
    selectedCount: Int,
    selectedTotal: Double,
    selectableCount: Int,
    hideSentToday: Boolean,
    hideSkippedToday: Boolean,
    onToggleHideSent: () -> Unit,
    onToggleHideSkipped: () -> Unit,
    onSelectAll: () -> Unit,
    onSelectUnsent: () -> Unit,
    onClear: () -> Unit,
) {
    val bucketLabel = when (bucket) {
        "notdue" -> "0–30 days (not due yet)"
        "all" -> "total outstanding"
        else -> "31–Above 90 days (overdue)"
    }
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Showing $bucketLabel for your saved dedicated customers. Tap a tile to switch bucket. Send uses the correct message (urgent when Above 90 days is due).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = hideSentToday, onClick = onToggleHideSent, label = { Text("Hide sent today") })
            FilterChip(selected = hideSkippedToday, onClick = onToggleHideSkipped, label = { Text("Hide skipped") })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onSelectUnsent, enabled = hasReport && selectableCount > 0, modifier = Modifier.weight(1f)) { Text("Select unsent") }
            OutlinedButton(onClick = onSelectAll, enabled = hasReport && selectableCount > 0, modifier = Modifier.weight(1f)) { Text("Select all") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("$selectableCount with phone in this list", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            TextButton(onClick = onClear, enabled = selectedCount > 0) { Text("Clear selection") }
        }
        AnimatedVisibility(visible = selectedCount > 0) {
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DoneAll, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "$selectedCount selected • ${Formatters.inr(selectedTotal)} (${when(bucket){"notdue"->"0–30"; "all"->"total"; else->"31–90+"}})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun SetupHint(hasReport: Boolean) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(
            "One-time setup: pick a customer and link a mobile number (Contact picker or manual). Mapping is saved permanently by Customer Code.",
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
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.padding(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DueCustomerCard(
    item: DueCustomer,
    selected: Boolean,
    skippedToday: Boolean,
    onToggleSelect: () -> Unit,
    onSend: () -> Unit,
    onCall: () -> Unit,
    onPickContact: () -> Unit,
    onManualPhone: () -> Unit,
    onCopyPhone: () -> Unit,
    onToggleSkip: () -> Unit,
    onRemove: () -> Unit,
) {
    val row = item.row
    val saved = item.saved
    val hasPhone = !item.phoneNumber.isNullOrBlank()

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggleSelect() },
                enabled = hasPhone
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        row.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (skippedToday) {
                        SmallPill(text = "Skipped", bg = Color(0xFFFFF3E0), fg = Color(0xFFEF6C00))
                    }
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CodeBadge(row.customerNo)
                    if (Formatters.isSentToday(saved?.lastSentTimestamp)) {
                        SmallPill(text = "Sent today", bg = Color(0xFFDFF5E6), fg = Color(0xFF1B6B3A), icon = Icons.Default.CheckCircle)
                    } else {
                        saved?.lastSentTimestamp?.let { ts ->
                            Formatters.cooldownLabel(ts)?.let { SmallPill(text = it, bg = Color(0xFFFFF8E1), fg = Color(0xFF8D6E00)) }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "${row.city.ifBlank { "-" }} • ${row.asmName.ifBlank { "-" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                DueAmountBlock(row = row, hasPhone = hasPhone, onSend = onSend)

                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasPhone) {
                        AssistChip(
                            onClick = onManualPhone,
                            label = { Text(Formatters.displayPhone(saved!!.phoneNumber), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        IconButton(onClick = onCopyPhone) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy number") }
                    } else {
                        AssistChip(
                            onClick = onPickContact,
                            label = { Text("+ Link contact") },
                            leadingIcon = { Icon(Icons.Default.AddLink, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            colors = AssistChipDefaults.assistChipColors(labelColor = MaterialTheme.colorScheme.primary)
                        )
                        TextButton(onClick = onManualPhone) { Text("Type number") }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCall, enabled = hasPhone) { Icon(Icons.Default.Call, contentDescription = "Call") }
                    IconButton(onClick = onPickContact) { Icon(Icons.Default.Link, contentDescription = "Pick contact") }
                    IconButton(onClick = onManualPhone) { Icon(Icons.Default.Edit, contentDescription = "Edit number") }
                    TextButton(onClick = onToggleSkip) { Text(if (skippedToday) "Unskip" else "Skip today") }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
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
    onManualPhone: () -> Unit,
    onRemove: () -> Unit,
    onCall: () -> Unit,
    onSend: () -> Unit,
    onCopyPhone: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(row.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CodeBadge(row.customerNo)
                        if (saved != null) {
                            SmallPill("Saved", bg = Color(0xFFDFF5E6), fg = Color(0xFF1B6B3A), icon = Icons.Default.CheckCircle)
                        } else {
                            SmallPill("Not saved", bg = MaterialTheme.colorScheme.surfaceVariant, fg = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (saved == null) {
                    FilledTonalButton(onClick = onPickContact) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add")
                    }
                } else {
                    TextButton(onClick = onRemove) { Text("Remove", color = MaterialTheme.colorScheme.error) }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "${row.city.ifBlank { "-" }} • ${row.asmName.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("0–30: ${Formatters.inr(row.notDue0To30)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                Text("31–90+: ${Formatters.inr(row.overdue31Plus)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC62828), fontWeight = FontWeight.SemiBold)
                Text("Total: ${Formatters.inr(row.totalOutstanding)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }
            if (row.hasAbove90()) {
                Spacer(Modifier.height(4.dp))
                SmallPill("Above 90: ${Formatters.inr(row.dueAbove90)} (urgent)", bg = Color(0xFFFFEBEE), fg = Color(0xFFC62828))
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (saved?.phoneNumber != null) {
                    AssistChip(
                        onClick = onManualPhone,
                        label = { Text(Formatters.displayPhone(saved.phoneNumber), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    IconButton(onClick = onCopyPhone) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy") }
                } else {
                    AssistChip(
                        onClick = onPickContact,
                        label = { Text("+ Link contact") },
                        leadingIcon = { Icon(Icons.Default.AddLink, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    TextButton(onClick = onManualPhone) { Text("Type number") }
                }
                Spacer(Modifier.weight(1f))
                if (saved != null) {
                    IconButton(onClick = onCall) { Icon(Icons.Default.Call, contentDescription = "Call") }
                    IconButton(onClick = onSend) { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color(0xFF1B6B3A)) }
                }
            }
        }
    }
}

@Composable
private fun CodeBadge(code: String) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = "Code: $code",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SmallPill(text: String, bg: Color, fg: Color, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(text, style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Medium)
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
    return runCatching {
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        context.contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            if (cursor.moveToFirst() && idx >= 0) {
                val n = cursor.getString(idx)
                if (!n.isNullOrBlank()) return@runCatching n
            }
        }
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
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply { setPackage("com.whatsapp") }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open WhatsApp: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

private fun dialNumber(context: Context, phone91Digits: String) {
    val number = if (phone91Digits.startsWith("+")) phone91Digits else "+$phone91Digits"
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
    runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(context, "Could not open dialer.", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun DueAmountBlock(row: CustomerRow, hasPhone: Boolean, onSend: () -> Unit) {
    val isUrgent = row.hasAbove90()
    val bg = when {
        isUrgent -> Color(0xFFFFEBEE)
        row.hasOverdue() -> Color(0xFFFFF3E0)
        else -> Color(0xFFE8F5E9)
    }
    val accent = when {
        isUrgent -> Color(0xFFC62828)
        row.hasOverdue() -> Color(0xFFEF6C00)
        else -> Color(0xFF2E7D32)
    }
    Surface(shape = RoundedCornerShape(14.dp), color = bg.copy(alpha = 0.75f)) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        when {
                            isUrgent -> "Overdue (31–Above 90) • URGENT"
                            row.hasOverdue() -> "Overdue (31–Above 90)"
                            else -> "Not due yet (0–30 days)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        Formatters.inr(
                            when {
                                row.hasOverdue() -> row.overdue31Plus
                                else -> row.notDue0To30
                            }
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                }
                if (hasPhone) {
                    FilledTonalButton(onClick = onSend) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniAmount("0–15", row.due0To15, Modifier.weight(1f))
                MiniAmount("16–30", row.due16To30, Modifier.weight(1f))
                MiniAmount("31–45", row.due31To45, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniAmount("46–60", row.due46To60, Modifier.weight(1f))
                MiniAmount("61–90", row.due61To90, Modifier.weight(1f))
                MiniAmount("90+", row.dueAbove90, Modifier.weight(1f), highlight = row.dueAbove90 > 0)
            }
            HorizontalDivider(color = accent.copy(alpha = 0.2f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total outstanding", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Text(Formatters.inr(row.totalOutstanding), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = accent)
            }
        }
    }
}

@Composable
private fun MiniAmount(label: String, value: Double, modifier: Modifier = Modifier, highlight: Boolean = false) {
    val color = when {
        highlight && value > 0 -> Color(0xFFC62828)
        value > 0 -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    }
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            Formatters.inr(value),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (value > 0) FontWeight.SemiBold else FontWeight.Normal,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
