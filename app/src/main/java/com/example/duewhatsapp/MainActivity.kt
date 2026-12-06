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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.duewhatsapp.ui.theme.ThemeMode
import com.example.duewhatsapp.util.Formatters
import com.example.duewhatsapp.util.MessageBuilder
import kotlinx.coroutines.launch
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }
        val prefs = getSharedPreferences("ui_prefs", MODE_PRIVATE)
        val initialMode = ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.DARK.name) ?: ThemeMode.DARK.name)
        setContent {
            var themeMode by rememberSaveable { mutableStateOf(initialMode.name) }
            val mode = runCatching { ThemeMode.valueOf(themeMode) }.getOrElse { ThemeMode.DARK }
            DueTheme(mode = mode) {
                val state by vm.uiState.collectAsStateWithLifecycle()
                DueAppScreen(
                    state = state,
                    vm = vm,
                    themeMode = mode,
                    onThemeModeChange = {
                        themeMode = it.name
                        prefs.edit().putString("theme_mode", it.name).apply()
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(incoming: Intent?) {
        if (incoming == null) return
        val action = incoming.action
        val uri: Uri? = when (action) {
            Intent.ACTION_SEND -> {
                val extra = if (android.os.Build.VERSION.SDK_INT >= 33) {
                    incoming.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION") incoming.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                extra ?: incoming.clipData?.getItemAt(0)?.uri
            }
            Intent.ACTION_VIEW -> incoming.data
            else -> null
        }
        if (uri != null) {
            val name = queryDisplayName(this, uri) ?: incoming.getStringExtra(Intent.EXTRA_SUBJECT)
            vm.importExcel(uri, name)
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DueAppScreen(
    state: UiState,
    vm: MainViewModel,
    themeMode: ThemeMode = ThemeMode.DARK,
    onThemeModeChange: (ThemeMode) -> Unit = {},
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbar = remember { SnackbarHostState() }
    var pendingPickRow by remember { mutableStateOf<CustomerRow?>(null) }
    var pendingDelete by remember { mutableStateOf<CustomerRow?>(null) }

    val excelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importExcel(uri, queryDisplayName(context, uri))
    }
    val contactPicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val row = pendingPickRow
        pendingPickRow = null
        val contactUri = result.data?.data
        if (result.resultCode == android.app.Activity.RESULT_OK && contactUri != null && row != null) {
            val phone = resolvePhoneFromContactUri(context, contactUri)
            if (phone.isNullOrBlank()) Toast.makeText(context, "No phone number found in contact.", Toast.LENGTH_LONG).show()
            else vm.beginContactLink(row, phone)
        }
    }
    val exportBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportBackup(uri)
    }
    val importBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importBackup(uri)
    }

    LaunchedEffect(state.error) { state.error?.let { snackbar.showSnackbar(it); vm.clearError() } }
    LaunchedEffect(state.message) { state.message?.let { snackbar.showSnackbar(it); vm.clearMessage() } }

    val savedByNo = remember(state.savedCustomers) { state.savedCustomers.associateBy { it.customerNo } }
    val savedReportRows = remember(state.reportRows, state.savedCustomers) {
        val savedNos = state.savedCustomers.associateBy { it.customerNo }
        state.reportRows.filter { savedNos.containsKey(it.customerNo) }
    }

    var bucket by rememberSaveable { mutableStateOf("overdue") } // overdue | notdue | all
    LaunchedEffect(bucket) { vm.clearSelection() }

    val totalNotDue = remember(savedReportRows) { savedReportRows.sumOf { it.notDue0To30 } }
    val totalOverdue = remember(savedReportRows) { savedReportRows.sumOf { it.overdue31Plus } }
    val totalOutstanding = remember(savedReportRows) { savedReportRows.sumOf { it.totalOutstanding } }
    val sentToday = remember(savedReportRows, state.savedCustomers) {
        savedReportRows.count { row -> Formatters.isSentToday(savedByNo[row.customerNo]?.lastSentTimestamp) }
    }

    val cities = remember(state.reportRows) { listOf("All Cities") + state.reportRows.map { it.city.trim() }.filter { it.isNotBlank() }.distinct().sorted() }
    val asms = remember(state.reportRows) { listOf("All ASMs") + state.reportRows.map { it.asmName.trim() }.filter { it.isNotBlank() }.distinct().sorted() }

    fun matchesFilters(row: CustomerRow): Boolean {
        val q = state.searchQuery.trim().lowercase()
        val qOk = q.isBlank() || row.customerNo.lowercase().contains(q) || row.customerName.lowercase().contains(q)
        val cityOk = state.cityFilter == "All Cities" || row.city == state.cityFilter
        val asmOk = state.asmFilter == "All ASMs" || row.asmName == state.asmFilter
        return qOk && cityOk && asmOk
    }

    val baseDueCustomers = remember(savedReportRows, state.savedCustomers, bucket) {
        val rows = when (bucket) {
            "notdue" -> savedReportRows.filter { it.notDue0To30 > 0.0 && !it.hasOverdue() }
            "all" -> savedReportRows.filter { it.hasAnyOutstanding() }
            else -> savedReportRows.filter { it.hasOverdue() }
        }
        rows.map { row -> DueCustomer(row = row, saved = savedByNo[row.customerNo]) }
            .sortedWith(
                compareByDescending<DueCustomer> { if (bucket == "notdue") it.row.notDue0To30 else it.row.dueAbove90 }
                    .thenByDescending { if (bucket == "notdue") it.row.totalOutstanding else it.row.overdue31Plus }
                    .thenByDescending { it.row.totalOutstanding }
                    .thenBy { it.row.customerName.lowercase() }
            )
    }

    val filteredDue = remember(baseDueCustomers, state.searchQuery, state.cityFilter, state.asmFilter, state.hideSentToday) {
        baseDueCustomers.filter { item ->
            matchesFilters(item.row) &&
                (!state.hideSentToday || !Formatters.isSentToday(item.saved?.lastSentTimestamp))
        }
    }
    val filteredAll = remember(state.reportRows, state.searchQuery, state.cityFilter, state.asmFilter, state.savedCustomers) {
        state.reportRows.filter { matchesFilters(it) }
            .sortedWith(compareBy<CustomerRow> { !savedByNo.containsKey(it.customerNo) }
                .thenByDescending { it.overdue31Plus }
                .thenByDescending { it.totalOutstanding }
                .thenBy { it.customerName.lowercase() })
    }

    val selectedDueItems = remember(filteredDue, state.selectedCustomerNos) { filteredDue.filter { state.selectedCustomerNos.contains(it.customerNo) } }
    val selectedTotal = remember(selectedDueItems, bucket) {
        when (bucket) {
            "notdue" -> selectedDueItems.sumOf { it.row.notDue0To30 }
            "all" -> selectedDueItems.sumOf { it.row.totalOutstanding }
            else -> selectedDueItems.sumOf { it.row.overdue31Plus }
        }
    }
    val nextPending = remember(selectedDueItems) { selectedDueItems.firstOrNull { !it.phoneNumber.isNullOrBlank() } }
    val visibleSelectableNos = remember(filteredDue) { filteredDue.filter { !it.phoneNumber.isNullOrBlank() }.map { it.customerNo } }

    // Dialogs
    val pending = state.pendingContact
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { vm.cancelContactLink() },
            icon = { Icon(Icons.Default.ContactPhone, contentDescription = null) },
            title = { Text("Save this number?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Please check details before saving.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    InfoLine("Name", pending.customerName)
                    InfoLine("Code", pending.customerNo)
                    InfoLine("City", pending.city.ifBlank { "-" })
                    InfoLine("Mobile", Formatters.displayPhone(pending.pickedPhone), valueColor = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = { Button(onClick = { vm.confirmContactLink() }) { Text("Save Number") } },
            dismissButton = { TextButton(onClick = { vm.cancelContactLink() }) { Text("Cancel") } }
        )
    }
    val manualTarget = state.manualPhoneTarget
    if (manualTarget != null) {
        ManualPhoneDialog(
            row = manualTarget,
            initialPhone = savedByNo[manualTarget.customerNo]?.phoneNumber ?: "",
            onDismiss = { vm.closeManualPhone() },
            onSave = { phone -> vm.saveManualPhone(manualTarget, phone) }
        )
    }
    val del = pendingDelete
    if (del != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            icon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Remove from My List?") },
            text = { Text("${del.customerName}\nCode: ${del.customerNo}\n\nThis will remove saved number from this app. You can add again later.") },
            confirmButton = { Button(onClick = { vm.removeDedicated(del.customerNo); pendingDelete = null }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    var showSettings by remember { mutableStateOf(false) }
    if (showSettings) {
        SettingsDialog(
            currentMode = themeMode,
            onDismiss = { showSettings = false },
            onModeChange = { onThemeModeChange(it); }
        )
    }

    var pendingSend by remember { mutableStateOf<DueCustomer?>(null) }
    val pendingSendItem = pendingSend
    if (pendingSendItem != null) {
        val phone = pendingSendItem.phoneNumber
        val msg = MessageBuilder.build(pendingSendItem.row)
        AlertDialog(
            onDismissRequest = { pendingSend = null },
            icon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null) },
            title = { Text("Send WhatsApp reminder?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${pendingSendItem.row.customerName} (${pendingSendItem.row.customerNo})", fontWeight = FontWeight.SemiBold)
                    Text("Number: ${Formatters.displayPhone(phone ?: "")}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), shape = RoundedCornerShape(12.dp)) {
                        Text(msg, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text("WhatsApp will open. You press Send there.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (phone.isNullOrBlank()) {
                        Toast.makeText(context, "Mobile number not saved.", Toast.LENGTH_SHORT).show()
                    } else {
                        sendWhatsApp(context, phone, msg)
                        vm.markSent(pendingSendItem.customerNo)
                        vm.deselect(pendingSendItem.customerNo)
                    }
                    pendingSend = null
                }) { Text("Open WhatsApp") }
            },
            dismissButton = { TextButton(onClick = { pendingSend = null }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Payment Reminder", fontWeight = FontWeight.Bold)
                        Text(
                            if (state.lastReportName.isNullOrBlank()) "No Excel uploaded" else state.lastReportName!!,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { exportBackupLauncher.launch("due_whatsapp_backup.json") }) { Icon(Icons.Default.FileDownload, contentDescription = "Backup") }
                    IconButton(onClick = { importBackupLauncher.launch(arrayOf("application/json", "text/*", "*/*")) }) { Icon(Icons.Default.Restore, contentDescription = "Restore backup") }
                    IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, contentDescription = "Settings") }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            AnimatedVisibility(visible = state.selectedTab == 0 && nextPending != null, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        val item = nextPending ?: return@ExtendedFloatingActionButton
                        pendingSend = item
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null) },
                    text = { Text("Send Next (${selectedDueItems.count { !it.phoneNumber.isNullOrBlank() }})") }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            item {
                if (state.isLoading) {
                    LinearLoadingBar()
                }
            }

            item {
                SimpleStepCard(
                    hasReport = state.reportRows.isNotEmpty(),
                    savedCount = state.savedCustomers.size,
                    onUpload = { excelPicker.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel", "*/*")) }
                )
            }

            item {
                SummaryTiles(
                    totalNotDue = totalNotDue,
                    totalOverdue = totalOverdue,
                    totalOutstanding = totalOutstanding,
                    sentToday = sentToday,
                    totalDedicated = state.savedCustomers.size
                )
            }

            item {
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                    TabRow(selectedTabIndex = state.selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
                        Tab(
                            selected = state.selectedTab == 0,
                            onClick = { vm.onTabChange(0) },
                            text = { Text("Send Reminders", fontWeight = if (state.selectedTab == 0) FontWeight.Bold else FontWeight.Normal) }
                        )
                        Tab(
                            selected = state.selectedTab == 1,
                            onClick = { vm.onTabChange(1) },
                            text = { Text("Add / Manage Numbers", fontWeight = if (state.selectedTab == 1) FontWeight.Bold else FontWeight.Normal) }
                        )
                    }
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
                    DailyActionsCard(
                        bucket = bucket,
                        selectedCount = selectedDueItems.count { !it.phoneNumber.isNullOrBlank() },
                        selectedTotal = selectedTotal,
                        selectableCount = visibleSelectableNos.size,
                        hideSentToday = state.hideSentToday,
                        onToggleHideSent = { vm.setHideSentToday(!state.hideSentToday) },
                        onSelectAll = { vm.selectAllVisible(visibleSelectableNos) },
                        onSelectUnsent = { vm.selectUnsentVisible(filteredDue) },
                        onClear = { vm.clearSelection() },
                        onSendNext = {
                            val item = nextPending
                            if (item == null) Toast.makeText(context, "Select at least one customer with mobile number.", Toast.LENGTH_SHORT).show()
                            else pendingSend = item
                        }
                    )
                }

                item {
                    SearchAndFilters(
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

                if (!state.reportRows.isNotEmpty()) {
                    item { EmptyState("Step 1: Upload today's Excel report.\nStep 2: Add customer numbers in 'Add / Manage Numbers'.") }
                } else if (filteredDue.isEmpty()) {
                    item {
                        val msg = when (bucket) {
                            "notdue" -> "No customers in 0–30 days list."
                            "all" -> "No customers with outstanding amount."
                            else -> "No overdue customers (31 days and above)."
                        }
                        EmptyState("$msg\n\nTip: check filters or open another list.")
                    }
                } else {
                    items(filteredDue, key = { "due_${it.customerNo}_${bucket}" }) { item ->
                        DueCustomerCard(
                            item = item,
                            bucket = bucket,
                            selected = state.selectedCustomerNos.contains(item.customerNo),
                            skippedToday = state.skippedToday.contains(item.customerNo),
                            onToggleSelect = { vm.toggleSelection(item.customerNo) },
                            onSend = {
                                val phone = item.phoneNumber
                                if (phone.isNullOrBlank()) Toast.makeText(context, "Mobile number not saved. Add number first.", Toast.LENGTH_SHORT).show()
                                else pendingSend = item
                            },
                            onCall = {
                                val phone = item.phoneNumber
                                if (phone.isNullOrBlank()) Toast.makeText(context, "Mobile number not saved.", Toast.LENGTH_SHORT).show()
                                else dialNumber(context, phone)
                            },
                            onPickContact = { pendingPickRow = item.row; contactPicker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)) },
                            onManualPhone = { vm.openManualPhone(item.row) },
                            onCopyPhone = {
                                item.phoneNumber?.let { clipboard.setText(AnnotatedString(Formatters.displayPhone(it))); Toast.makeText(context, "Number copied", Toast.LENGTH_SHORT).show() }
                            },
                            onToggleSkip = { vm.toggleSkippedToday(item.customerNo) },
                            onRemove = { pendingDelete = item.row }
                        )
                    }
                }
            } else {
                item {
                    SetupHelpCard(hasReport = state.reportRows.isNotEmpty())
                }
                item {
                    SearchAndFilters(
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
                if (!state.reportRows.isNotEmpty()) {
                    item { EmptyState("Upload Excel report first.\nThen you can add customer mobile numbers.") }
                } else if (filteredAll.isEmpty()) {
                    item { EmptyState("No customer found for this search/filter.") }
                } else {
                    items(filteredAll, key = { "all_${it.customerNo}" }) { row ->
                        val saved = savedByNo[row.customerNo]
                        AllCustomerCard(
                            row = row,
                            saved = saved,
                            onPickContact = { pendingPickRow = row; contactPicker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)) },
                            onManualPhone = { vm.openManualPhone(row) },
                            onRemove = { pendingDelete = row },
                            onCall = { saved?.phoneNumber?.let { dialNumber(context, it) } },
                            onSend = {
                                val phone = saved?.phoneNumber
                                if (phone == null) Toast.makeText(context, "Add mobile number first.", Toast.LENGTH_SHORT).show()
                                else pendingSend = DueCustomer(row = row, saved = saved)
                            },
                            onCopyPhone = { saved?.phoneNumber?.let { clipboard.setText(AnnotatedString(Formatters.displayPhone(it))); Toast.makeText(context, "Number copied", Toast.LENGTH_SHORT).show() } }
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
private fun LinearLoadingBar() {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("Please wait...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}

@Composable
private fun SimpleStepCard(hasReport: Boolean, savedCount: Int, onUpload: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Simple Steps", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
            StepRow("1", "Upload today's Excel (or Share to this app)", done = hasReport)
            StepRow("2", "Add customer mobile numbers (one time)", done = savedCount > 0)
            StepRow("3", "Select list, select customers, press Send Next", done = false)
            Button(
                onClick = onUpload,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (hasReport) "Upload New Excel" else "Upload Excel Report", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun StepRow(no: String, text: String, done: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(28.dp).clip(CircleShape).background(if (done) MaterialTheme.colorScheme.primary else Color(0xFFDDE7E1)),
            contentAlignment = Alignment.Center
        ) {
            Text(no, color = if (done) Color.White else Color(0xFF234235), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun SummaryTiles(
    totalNotDue: Double,
    totalOverdue: Double,
    totalOutstanding: Double,
    sentToday: Int,
    totalDedicated: Int,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BigStatTile("0–30 Days\nNot due yet", Formatters.inr(totalNotDue), Color(0xFF1F7A45).copy(alpha=0.12f), Color(0xFF1F7A45), Modifier.weight(1f))
            BigStatTile("31+ Days\nOverdue", Formatters.inr(totalOverdue), Color(0xFFC62828).copy(alpha=0.10f), Color(0xFFC62828), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BigStatTile("Total\nOutstanding", Formatters.inr(totalOutstanding), Color(0xFF0D47A1).copy(alpha=0.10f), Color(0xFF0D47A1), Modifier.weight(1f))
            BigStatTile("Sent Today", "$sentToday / $totalDedicated", MaterialTheme.colorScheme.tertiaryContainer.copy(alpha=0.45f), Color(0xFF8A5A00), Modifier.weight(1f))
        }
    }
}

@Composable
private fun BigStatTile(title: String, value: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = fg, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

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
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Choose List", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
        BucketTile(
            title = "31+ Days Overdue",
            subtitle = "Send reminder now (includes Above 90 days)",
            amount = Formatters.inr(overdueAmount),
            count = "$overdueCount customers",
            selected = selected == "overdue",
            accent = Color(0xFFC62828),
            bg = Color(0xFFC62828).copy(alpha=0.10f),
            onClick = { onSelect("overdue") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BucketTile(
                title = "0–30 Days",
                subtitle = "Not due yet",
                amount = Formatters.inr(notDueAmount),
                count = "$notDueCount customers",
                selected = selected == "notdue",
                accent = Color(0xFF1F7A45),
                bg = Color(0xFF1F7A45).copy(alpha=0.12f),
                onClick = { onSelect("notdue") },
                modifier = Modifier.weight(1f)
            )
            BucketTile(
                title = "Total",
                subtitle = "All outstanding",
                amount = Formatters.inr(totalAmount),
                count = "$totalCount customers",
                selected = selected == "all",
                accent = Color(0xFF0D47A1),
                bg = Color(0xFF0D47A1).copy(alpha=0.10f),
                onClick = { onSelect("all") },
                modifier = Modifier.weight(1f)
            )
        }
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
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) bg else Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 2.dp else 1.dp),
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, accent) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = accent, modifier = Modifier.weight(1f))
                if (selected) SmallPill("SELECTED", accent.copy(alpha=0.15f), accent)
            }
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Text(amount, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(count, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyActionsCard(
    bucket: String,
    selectedCount: Int,
    selectedTotal: Double,
    selectableCount: Int,
    hideSentToday: Boolean,
    onToggleHideSent: () -> Unit,
    onSelectAll: () -> Unit,
    onSelectUnsent: () -> Unit,
    onClear: () -> Unit,
    onSendNext: () -> Unit,
) {
    val bucketLabel = when (bucket) {
        "notdue" -> "0–30 days (Not due yet)"
        "all" -> "Total outstanding"
        else -> "31+ days Overdue"
    }
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Send from: $bucketLabel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text("Simple: Select customers, then press GREEN button.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = hideSentToday,
                    onClick = onToggleHideSent,
                    label = { Text(if (hideSentToday) "Showing: Not sent today" else "Show all (including sent today)") }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onSelectUnsent, enabled = selectableCount > 0, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Select Unsent")
                }
                OutlinedButton(onClick = onSelectAll, enabled = selectableCount > 0, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Select All")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onClear, enabled = selectedCount > 0, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Unselect All")
                }
                Button(
                    onClick = onSendNext,
                    enabled = selectedCount > 0,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Send Next")
                }
            }
            Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.45f), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Selected: $selectedCount\nAmount: ${Formatters.inr(selectedTotal)}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text("$selectableCount\nwith number", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SearchAndFilters(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    cityFilter: String,
    cities: List<String>,
    onCityChange: (String) -> Unit,
    asmFilter: String,
    asms: List<String>,
    onAsmChange: (String) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            label = { Text("Search name or customer code") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) IconButton(onClick = { onSearchChange("") }) { Icon(Icons.Default.Clear, contentDescription = "Clear") }
            }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FilterDropdown("City", cityFilter, cities, onCityChange, Modifier.weight(1f))
            FilterDropdown("ASM", asmFilter, asms, onAsmChange, Modifier.weight(1f))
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
                DropdownMenuItem(text = { Text(option, maxLines = 1, overflow = TextOverflow.Ellipsis) }, onClick = { onSelect(option); expanded = false })
            }
        }
    }
}

@Composable
private fun SetupHelpCard(hasReport: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha=0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Add / Manage Numbers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text("1. Find customer by name or code.\n2. Press 'Add Number'.\n3. Pick from contacts or type number.\n4. Check details and Save.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!hasReport) Text("Upload Excel report first.", color = Color(0xFFB71C1C), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF60756B), modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(10.dp))
            Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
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
private fun CodeBadge(code: String) {
    Surface(color = Color(0xFFE8F0EC), shape = RoundedCornerShape(8.dp)) {
        Text(
            text = "Code: $code",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SmallPill(text: String, bg: Color, fg: Color, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(text, style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DueCustomerCard(
    item: DueCustomer,
    bucket: String,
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
    val urgent = row.hasAbove90()
    val primaryAmount = when (bucket) {
        "notdue" -> row.notDue0To30
        "all" -> row.totalOutstanding
        else -> row.overdue31Plus
    }
    val primaryLabel = when (bucket) {
        "notdue" -> "0–30 days amount"
        "all" -> "Total outstanding"
        else -> "Overdue amount (31+ days)"
    }
    val primaryColor = when {
        urgent -> Color(0xFFC62828)
        bucket == "notdue" -> Color(0xFF1F7A45)
        bucket == "all" -> Color(0xFF0D47A1)
        else -> Color(0xFFC62828)
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp).animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(row.customerName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CodeBadge(row.customerNo)
                        if (urgent) SmallPill("ABOVE 90 DAYS", Color(0xFFC62828).copy(alpha=0.10f), Color(0xFFC62828))
                        if (Formatters.isSentToday(saved?.lastSentTimestamp)) SmallPill("SENT TODAY", Color(0xFF1F7A45).copy(alpha=0.12f), Color(0xFF1F7A45), Icons.Default.CheckCircle)
                        if (skippedToday) SmallPill("SKIPPED", Color(0xFFFFF3E0), Color(0xFF8A5A00))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("${row.city.ifBlank { "-" }}  •  ${row.asmName.ifBlank { "-" }}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Select", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    Checkbox(checked = selected, onCheckedChange = { _ -> if (hasPhone) onToggleSelect() }, enabled = hasPhone)
                    if (!hasPhone) Text("Add number", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(Modifier.height(10.dp))
            Surface(color = primaryColor.copy(alpha = 0.08f), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(primaryLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Text(Formatters.inr(primaryAmount), style = MaterialTheme.typography.headlineMedium, color = primaryColor, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AmountMini("0–30", row.notDue0To30, Modifier.weight(1f), Color(0xFF1F7A45))
                        AmountMini("31–90+", row.overdue31Plus, Modifier.weight(1f), Color(0xFFC62828))
                        AmountMini("Total", row.totalOutstanding, Modifier.weight(1f), Color(0xFF0D47A1))
                    }
                    if (row.dueAbove90 > 0) {
                        Spacer(Modifier.height(6.dp))
                        Text("Above 90 days: ${Formatters.inr(row.dueAbove90)}  (urgent)", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            if (hasPhone) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.45f), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF1F7A45))
                        Spacer(Modifier.width(8.dp))
                        Text(Formatters.displayPhone(saved!!.phoneNumber), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        IconButton(onClick = onCopyPhone) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy number") }
                    }
                }
            } else {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha=0.45f), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("No mobile number saved", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onSend,
                    enabled = hasPhone,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp")
                }
                OutlinedButton(onClick = onCall, enabled = hasPhone, modifier = Modifier.height(50.dp), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Default.Call, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Call")
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onPickContact, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Change Contact") }
                OutlinedButton(onClick = onPickContact, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Change Contact") }
                OutlinedButton(onClick = onManualPhone, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Edit Number") }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onRemove) { Text("Remove from My List", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun AmountMini(label: String, value: Double, modifier: Modifier = Modifier, color: Color) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        Text(Formatters.inr(value), style = MaterialTheme.typography.titleSmall, color = if (value > 0) color else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp).animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(row.customerName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CodeBadge(row.customerNo)
                        if (saved != null) SmallPill("NUMBER SAVED", Color(0xFF1F7A45).copy(alpha=0.12f), Color(0xFF1F7A45), Icons.Default.CheckCircle)
                        else SmallPill("NO NUMBER", MaterialTheme.colorScheme.tertiaryContainer.copy(alpha=0.35f), MaterialTheme.colorScheme.onSurface)
                        if (row.hasAbove90()) SmallPill("ABOVE 90", Color(0xFFC62828).copy(alpha=0.10f), Color(0xFFC62828))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("${row.city.ifBlank { "-" }}  •  ${row.asmName.ifBlank { "-" }}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AmountMini("0–30", row.notDue0To30, Modifier.weight(1f), Color(0xFF1F7A45))
                AmountMini("31–90+", row.overdue31Plus, Modifier.weight(1f), Color(0xFFC62828))
                AmountMini("Total", row.totalOutstanding, Modifier.weight(1f), Color(0xFF0D47A1))
            }

            Spacer(Modifier.height(10.dp))
            if (saved?.phoneNumber != null) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.45f), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(Formatters.displayPhone(saved.phoneNumber), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        IconButton(onClick = onCopyPhone) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy") }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onCall, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Call") }
                    OutlinedButton(onClick = onSend, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("WhatsApp") }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onPickContact, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Change Contact") }
                    OutlinedButton(onClick = onManualPhone, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Edit Number") }
                }
                TextButton(onClick = onRemove) { Text("Remove from My List", color = MaterialTheme.colorScheme.error) }
            } else {
                Spacer(Modifier.height(4.dp))
                Button(onClick = onPickContact, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add Number (Pick Contact)")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onManualPhone, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Type Number Manually")
                }
            }
        }
    }
}

@Composable
private fun SettingsDialog(
    currentMode: ThemeMode,
    onDismiss: () -> Unit,
    onModeChange: (ThemeMode) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
        title = { Text("Settings", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                ThemeModeOption("Dark (recommended)", currentMode == ThemeMode.DARK) { onModeChange(ThemeMode.DARK) }
                ThemeModeOption("Light", currentMode == ThemeMode.LIGHT) { onModeChange(ThemeMode.LIGHT) }
                ThemeModeOption("System", currentMode == ThemeMode.SYSTEM) { onModeChange(ThemeMode.SYSTEM) }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tip: Use Share from WhatsApp/Files to upload Excel directly into this app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun ThemeModeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, modifier = Modifier.weight(1f), color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
            if (selected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
