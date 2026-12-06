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

    val dueCustomers = remember(state.reportRows, state.savedCustomers) {
        val savedNos = state.savedCustomers.associateBy { it.customerNo }
        state.reportRows
            .filter { it.total31To90 > 0.0 && savedNos.containsKey(it.customerNo) }
            .map { row -> DueCustomer(row = row, saved = savedNos[row.customerNo]) }
            .sortedByDescending { it.row.total31To90 }
    }

    val totalDue = remember(dueCustomers) { dueCustomers.sumOf { it.row.total31To90 } }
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

    val filteredDue = remember(dueCustomers, state.searchQuery, state.cityFilter, state.asmFilter, state.hideSentToday, state.hideSkippedToday, state.skippedToday) {
        dueCustomers.filter { item ->
            matchesFilters(item.row) &&
                (!state.hideSentToday || !Formatters.isSentToday(item.saved?.lastSentTimestamp)) &&
                (!state.hideSkippedToday || !state.skippedToday.contains(item.customerNo))
        }
    }
    val filteredAll = remember(allRows, state.searchQuery, state.cityFilter, state.asmFilter, state.savedCustomers) {
        allRows.filter { matchesFilters(it) }
            .sortedWith(compareBy<CustomerRow> { !savedByNo.containsKey(it.customerNo) }
                .thenByDescending { it.total31To90 }
                .thenBy { it.customerName.lowercase() })
    }

    val selectedDueItems = remember(filteredDue, state.selectedCustomerNos) {
        filteredDue.filter { state.selectedCustomerNos.contains(it.customerNo) }
    }
    val selectedTotal = remember(selectedDueItems) { selectedDueItems.sumOf { it.row.total31To90 } }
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
                            Toast.makeText(context, "Sent to ${item.row.customerName}. $remaining more selected.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null) },
                    text = {
                        val count = selectedDueItems.count { it.phoneNumber != null }
                        Text("Send next (${count})")
                    }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 96.dp)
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
                    Tab(selected = state.selectedTab == 0, onClick = { vm.onTabChange(0) }, text = { Text("My Customers (${filteredDue.size})") })
                    Tab(selected = state.selectedTab == 1, onClick = { vm.onTabChange(1) }, text = { Text("All Customers (${filteredAll.size})") })
                }
            }

            if (state.selectedTab == 0) {
                item {
                    DailyDueActions(
                        hasReport = state.reportRows.isNotEmpty(),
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
                    item { EmptyState("No matching dedicated customers with 31–90 day due. Try clearing filters or toggles.") }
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
    totalDedicated: Int,
    totalDue: Double,
    sentToday: Int,
    onUpload: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Today's Overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("31–90 days overdue only", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(onClick = onUpload) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Upload")
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox("Dedicated", totalDedicated.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                    StatBox("31–90 Due", Formatters.inr(totalDue), Modifier.weight(1.45f), Color(0xFFC62828))
                    StatBox("Sent Today", sentToday.toString(), Modifier.weight(1f), Color(0xFF1B6B3A))
                }
            }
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
private fun DailyDueActions(
    hasReport: Boolean,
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
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Daily list shows only your saved dedicated customers with 31–90 day due in today's report.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = hideSentToday, onClick = onToggleHideSent, label = { Text("Hide sent today") })
            FilterChip(selected = hideSkippedToday, onClick = onToggleHideSkipped, label = { Text("Hide skipped") })
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onSelectUnsent, enabled = hasReport && selectableCount > 0) { Text("Select unsent") }
            OutlinedButton(onClick = onSelectAll, enabled = hasReport && selectableCount > 0) { Text("Select all") }
            OutlinedButton(onClick = onClear, enabled = selectedCount > 0) { Text("Clear") }
        }
        AnimatedVisibility(visible = selectedCount > 0) {
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DoneAll, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "$selectedCount selected • ${Formatters.inr(selectedTotal)}",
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
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFEBEE).copy(alpha = 0.7f)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Overdue (31–90 days)", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8E0000))
                            Text(
                                Formatters.inr(row.total31To90),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFC62828)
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
                }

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
            Text(
                "Due (31–90d): ${Formatters.inr(row.total31To90)}",
                style = MaterialTheme.typography.bodyLarge,
                color = if (row.total31To90 > 0) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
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
