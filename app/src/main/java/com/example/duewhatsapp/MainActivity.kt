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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.BookmarkAdd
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
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duewhatsapp.data.db.PaymentEntity
import com.example.duewhatsapp.data.db.SavedCustomer
import com.example.duewhatsapp.data.model.CustomerRow
import com.example.duewhatsapp.ui.theme.DueWhatsAppTheme
import com.example.duewhatsapp.ui.theme.AppThemeMode
import com.example.duewhatsapp.util.AppPrefs
import com.example.duewhatsapp.util.Formatters
import com.example.duewhatsapp.util.MessageBuilder
import com.example.duewhatsapp.util.ExcelColumnMapping
import com.example.duewhatsapp.util.ExcelImportPreview
import com.example.duewhatsapp.data.money.Paise
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.text.style.TextAlign
import com.example.duewhatsapp.util.UpdateChecker
import com.example.duewhatsapp.util.AppUpdateInfo
import com.example.duewhatsapp.BuildConfig
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.HorizontalDivider
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }
        setContent {
            val appContext = applicationContext
            val prefs = remember { AppPrefs(appContext) }
            var themeMode by remember { mutableStateOf(AppThemeMode.fromKey(prefs.themeMode)) }
            DueWhatsAppTheme(themeMode = themeMode) {
                val state by vm.uiState.collectAsStateWithLifecycle()
                DueAppScreen(
                    state = state,
                    vm = vm,
                    themeMode = themeMode,
                    onThemeChange = { mode -> themeMode = mode; prefs.themeMode = mode.key },
                    prefs = prefs
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private var lastHandledImportUri: String? = null
    private var lastHandledImportAt: Long = 0L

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
            val now = System.currentTimeMillis()
            val key = uri.toString()
            if (key == lastHandledImportUri && (now - lastHandledImportAt) < 3000L) return
            lastHandledImportUri = key
            lastHandledImportAt = now
            val name = queryDisplayName(this, uri) ?: incoming.getStringExtra(Intent.EXTRA_SUBJECT)
            vm.importExcel(uri, name)
        }
    }
}



private data class FilterPreset(
    val id: String,
    val name: String,
    val tab: Int, // 0 dashboard, 1 reminders
    val dashboardScope: String = "all",
    val dashboardDue: String = "all",
    val reminderPeriod: String = "total",
    val reminderSort: String = "name",
    val reminderCooldownDays: Int = 0,
    val reminderHideCooldown: Boolean = false,
    val city: String = "All Cities",
    val asm: String = "All ASMs",
    val query: String = "",
)

private fun encodePresets(presets: List<FilterPreset>): String {
    val arr = org.json.JSONArray()
    presets.forEach { p ->
        arr.put(org.json.JSONObject().apply {
            put("id", p.id); put("name", p.name); put("tab", p.tab)
            put("dashboardScope", p.dashboardScope); put("dashboardDue", p.dashboardDue)
            put("reminderPeriod", p.reminderPeriod); put("reminderSort", p.reminderSort)
            put("reminderCooldownDays", p.reminderCooldownDays); put("reminderHideCooldown", p.reminderHideCooldown)
            put("city", p.city); put("asm", p.asm); put("query", p.query)
        })
    }
    return arr.toString()
}


private fun matchesQuery(query: String, vararg fields: String): Boolean {
    val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
    if (tokens.isEmpty()) return true
    val hay = fields.joinToString(" ").lowercase()
    return tokens.all { hay.contains(it) }
}
private fun decodePresets(raw: String): List<FilterPreset> = runCatching {
    val arr = org.json.JSONArray(raw)
    buildList {
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val name = o.optString("name").trim()
            if (name.isBlank()) continue
            add(FilterPreset(
                id = o.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                name = name,
                tab = o.optInt("tab", 0),
                dashboardScope = o.optString("dashboardScope", "all"),
                dashboardDue = o.optString("dashboardDue", "all"),
                reminderPeriod = o.optString("reminderPeriod", "total"),
                reminderSort = o.optString("reminderSort", "name"),
                reminderCooldownDays = o.optInt("reminderCooldownDays", 0),
                reminderHideCooldown = o.optBoolean("reminderHideCooldown", false),
                city = o.optString("city", "All Cities"),
                asm = o.optString("asm", "All ASMs"),
                query = o.optString("query", ""),
            ))
        }
    }
}.getOrDefault(emptyList())
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DueAppScreen(
    state: UiState,
    vm: MainViewModel,
    themeMode: AppThemeMode = AppThemeMode.GREEN,
    onThemeChange: (AppThemeMode) -> Unit = {},
    prefs: AppPrefs? = null
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbar = remember { SnackbarHostState() }
    val importSession by vm.importSession.collectAsStateWithLifecycle()
    val ledger by vm.customerLedger.collectAsStateWithLifecycle()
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
    lateinit var exportBackupNow: (String) -> Unit
    lateinit var handleImportPicked: (Uri) -> Unit
    var showBackupReminder by remember { mutableStateOf(false) }
    val exportFullBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportFullBackup(uri)
    }
    val exportPaymentsCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) vm.exportPaymentsCsv(uri)
    }
    val exportOverdueCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) vm.exportOverdueCsv(uri)
    }
    val exportBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportBackup(uri) { _ ->
            val p = AppPrefs(context.applicationContext)
            p.lastBackupAt = System.currentTimeMillis()
            p.numbersSavedSinceBackup = 0
            showBackupReminder = false
        }
    }
    val importBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) handleImportPicked(uri)
    }

    LaunchedEffect(state.error) { state.error?.let { snackbar.showSnackbar(it); vm.clearError() } }
    LaunchedEffect(state.message) { state.message?.let { snackbar.showSnackbar(it); vm.clearMessage() } }

    var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var updateChecked by rememberSaveable { mutableStateOf(false) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var downloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var downloadedApkPath by remember { mutableStateOf<String?>(null) }

    val listScope = rememberCoroutineScope()
    fun checkUpdates(manual: Boolean) {
        if (checkingUpdate || downloadingUpdate) return
        listScope.launch {
            checkingUpdate = true
            try {
                val info = UpdateChecker.checkForUpdate()
                if (info != null) {
                    updateInfo = info
                    showUpdateDialog = true
                } else if (manual) {
                    Toast.makeText(context, "App is up to date (v${BuildConfig.VERSION_NAME})", Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                if (manual) Toast.makeText(context, "Could not check for updates.", Toast.LENGTH_SHORT).show()
            } finally {
                checkingUpdate = false
                updateChecked = true
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!updateChecked) checkUpdates(manual = false)
    }

    val savedByNo = remember(state.savedCustomers) { state.savedCustomers.associateBy { it.customerNo } }
    val savedReportRows = remember(state.reportRows, state.savedCustomers) {
        val savedNos = state.savedCustomers.associateBy { it.customerNo }
        state.reportRows.filter { savedNos.containsKey(it.customerNo) }
    }
    val appPrefs = remember { prefs ?: AppPrefs(context.applicationContext) }

    // Show the backup reminder at most once per snooze window instead of after every saved contact.
    fun maybeRemindForBackup() {
        val now = System.currentTimeMillis()
        val shouldRemind = appPrefs.numbersSavedSinceBackup >= 5 &&
            (now - appPrefs.lastBackupAt) > 3L * 24 * 60 * 60 * 1000 &&
            now > appPrefs.backupReminderSnoozedUntil
        if (shouldRemind) {
            appPrefs.backupReminderSnoozedUntil = now + 7L * 24 * 60 * 60 * 1000
            showBackupReminder = true
        }
    }
    var reminderFilter by rememberSaveable { mutableStateOf(appPrefs.reminderFilter) }
    var reminderSort by rememberSaveable { mutableStateOf(appPrefs.reminderSort) }
    var reminderCooldownDays by rememberSaveable { mutableStateOf(appPrefs.reminderCooldownDays.toString()) }
    var reminderHideCooldown by rememberSaveable { mutableStateOf(appPrefs.reminderHideCooldown) }
    var reminderSearch by rememberSaveable { mutableStateOf("") }
    var showSearchField by rememberSaveable { mutableStateOf(false) }
    var addNumberFilter by rememberSaveable { mutableStateOf("missing") } // missing|saved|all
    var customerBalanceFilter by rememberSaveable { mutableStateOf("all") } // all|outstanding|overdue|cleared
    var dashboardScope by rememberSaveable { mutableStateOf("all") } // all|saved|selected
    var dashboardDueFilter by rememberSaveable { mutableStateOf("all") } // all|outstanding|overdue|above90
    var dashboardSelected by rememberSaveable { mutableStateOf(listOf<String>()) }
    var filterPresets by remember { mutableStateOf(decodePresets(appPrefs.filterPresetsJson)) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var presetNameDraft by rememberSaveable { mutableStateOf("") }
    var showAbout by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var pendingImportCount by remember { mutableStateOf<Int?>(null) }
    exportBackupNow = { name -> exportBackupLauncher.launch(name) }
    handleImportPicked = { uri ->
        pendingImportUri = uri
        pendingImportCount = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }?.let { text ->
                val arr = org.json.JSONArray(text); arr.length()
            }
        }.getOrNull()
    }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    var navVisible by rememberSaveable { mutableStateOf(true) }
    var lastNavIndex by remember { mutableStateOf(0) }
    var lastNavOffset by remember { mutableStateOf(0) }
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset, listState.isScrollInProgress, imeVisible) {
        val index = listState.firstVisibleItemIndex
        val offset = listState.firstVisibleItemScrollOffset
        val scrollingDown = index > lastNavIndex || (index == lastNavIndex && offset > lastNavOffset + 12)
        val scrollingUp = index < lastNavIndex || (index == lastNavIndex && offset < lastNavOffset - 12)
        val atTop = index == 0 && offset < 24
        navVisible = when {
            imeVisible -> true
            atTop -> true
            scrollingDown && listState.isScrollInProgress -> false
            scrollingUp -> true
            else -> navVisible
        }
        lastNavIndex = index
        lastNavOffset = offset
    }
    LaunchedEffect(state.selectedTab) { navVisible = true }


    val cities = remember(state.reportRows) { listOf("All Cities") + state.reportRows.map { it.city.trim() }.filter { it.isNotBlank() }.distinct().sorted() }
    val asms = remember(state.reportRows) { listOf("All ASMs") + state.reportRows.map { it.asmName.trim() }.filter { it.isNotBlank() }.distinct().sorted() }

    fun matchesFilters(row: CustomerRow): Boolean {
        val qOk = matchesQuery(state.searchQuery, row.customerName, row.customerNo)
        val cityOk = state.cityFilter == "All Cities" || row.city == state.cityFilter
        val asmOk = state.asmFilter == "All ASMs" || row.asmName == state.asmFilter
        return qOk && cityOk && asmOk
    }

    val filteredAll = remember(state.reportRows, state.searchQuery, state.cityFilter, state.asmFilter) {
        state.reportRows
            .filter { matchesFilters(it) }
            .sortedWith(compareBy<CustomerRow> { it.customerName.trim().lowercase() }.thenBy { it.customerNo.lowercase() })
    }

    val reminderItems = remember(savedReportRows, savedByNo) {
        savedReportRows
            .filter { it.hasAnyOutstanding() && !savedByNo[it.customerNo]?.phoneNumber.isNullOrBlank() }
            .distinctBy { it.customerNo }
            .map { row -> DueCustomer(row = row, saved = savedByNo[row.customerNo]) }
            .sortedWith(compareBy<DueCustomer> { it.row.customerName.trim().lowercase() }.thenBy { it.row.customerNo.lowercase() })
    }

    // Dialogs
    val pending = state.pendingContact
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { vm.cancelContactLink() },
            icon = { Icon(Icons.Default.ContactPhone, contentDescription = null) },
            title = { Text("Save this number?", fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Please check details before saving.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    InfoLine("Name", pending.customerName)
                    InfoLine("Code", pending.customerNo)
                    InfoLine("City", pending.city.ifBlank { "-" })
                    InfoLine("Mobile", Formatters.displayPhone(pending.pickedPhone), valueColor = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = { Button(onClick = { 
                vm.confirmContactLink {
                    appPrefs.numbersSavedSinceBackup = appPrefs.numbersSavedSinceBackup + 1
                    maybeRemindForBackup()
                }
            }) { Text("Save Number") } },
            dismissButton = { TextButton(onClick = { vm.cancelContactLink() }) { Text("Cancel") } }
        )
    }
    val manualTarget = state.manualPhoneTarget
    if (manualTarget != null) {
        ManualPhoneDialog(
            row = manualTarget,
            initialPhone = savedByNo[manualTarget.customerNo]?.phoneNumber ?: "",
            onDismiss = { vm.closeManualPhone() },
            onSave = { phone -> vm.saveManualPhone(manualTarget, phone) {
                appPrefs.numbersSavedSinceBackup = appPrefs.numbersSavedSinceBackup + 1
                maybeRemindForBackup()
            } }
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

    var pendingSend by remember { mutableStateOf<DueCustomer?>(null) }
    var selectedDetail by remember { mutableStateOf<DueCustomer?>(null) }
    var pendingReminderAttemptId by rememberSaveable { mutableStateOf<String?>(null) }
    var showReminderConfirmFor by remember { mutableStateOf<String?>(null) }
    var showPaymentDialogFor by remember { mutableStateOf<CustomerRow?>(null) }
    var reversePaymentTarget by remember { mutableStateOf<PaymentEntity?>(null) }
    var showPromiseDialogFor by remember { mutableStateOf<CustomerRow?>(null) }
    var historyCompareA by rememberSaveable { mutableStateOf<Long?>(null) }
    var historyCompareB by rememberSaveable { mutableStateOf<Long?>(null) }

    // On resume: ask user to confirm if a WhatsApp launch was pending
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner, state.reminderEvents) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                val id = pendingReminderAttemptId ?: state.reminderEvents.firstOrNull { it.status == "WHATSAPP_LAUNCHED" }?.id
                if (id != null) { showReminderConfirmFor = id; pendingReminderAttemptId = id }
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
    val preview = state.importPreview
    if (preview != null) {
        var showMapping by remember { mutableStateOf(false) }
        val sheets = importSession?.workbook?.sheets ?: preview.sheets
        AlertDialog(
            onDismissRequest = { vm.dismissImportPreview() },
            icon = { Icon(Icons.Default.UploadFile, contentDescription = "Import Excel") },
            title = { Text("Import preview", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("File: ${preview.fileName ?: "Report"}", style = MaterialTheme.typography.bodySmall)
                    if (sheets.size > 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Sheet", style = MaterialTheme.typography.labelMedium)
                            HeaderDropdown(
                                options = sheets.map { it.name },
                                selected = preview.sheetName,
                                onSelected = { name ->
                                    val idx = sheets.indexOfFirst { it.name == name }
                                    if (idx >= 0) vm.selectImportSheet(idx)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Text("Sheet: ${preview.sheetName}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "Header row: ${preview.headerRowIndex + 1}  •  Valid customers: ${preview.rows.size}  •  Rows read: ${preview.totalRowsRead}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (preview.duplicateCustomerNos > 0) {
                        Text("Duplicate codes merged: ${preview.duplicateCustomerNos}", color = Color(0xFFE59A32), style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { showMapping = !showMapping }) {
                        Text(if (showMapping) "Hide column mapping" else "Adjust column mapping")
                    }
                    if (showMapping && importSession != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MappingEditor(
                                mapping = importSession!!.mapping,
                                headers = preview.headers,
                                onMappingChange = { vm.applyImportMapping(it) },
                                onRedetect = { vm.redetectImportColumns() }
                            )
                        }
                    } else {
                        Text(
                            preview.mapping.summary(preview.headers),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }
                    val issuesToShow = preview.issues.take(8)
                    if (issuesToShow.isNotEmpty()) {
                        Text("Warnings / issues:", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                        issuesToShow.forEach {
                            Text(
                                "• ${if (it.rowNumber > 0) "Row ${it.rowNumber}: " else ""}${it.message}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (it.blocking) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (preview.issues.size > 8) Text("…and ${preview.issues.size - 8} more", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Import saves a new report snapshot. Existing numbers, payments and history are kept.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { Button(onClick = { vm.confirmImportPreview() }, enabled = preview.rows.isNotEmpty()) { Text("Import") } },
            dismissButton = { TextButton(onClick = { vm.dismissImportPreview() }) { Text("Cancel") } }
        )
    }

    val confirmReminderId = showReminderConfirmFor
    if (confirmReminderId != null) {
        AlertDialog(
            onDismissRequest = { /* require choice */ },
            icon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null) },
            title = { Text("Did you send the WhatsApp message?") },
            text = { Text("Duesy opened WhatsApp with the prefilled message. WhatsApp doesn't confirm delivery to this app, so please confirm.") },
            confirmButton = { Button(onClick = { vm.markReminderConfirmed(confirmReminderId); pendingReminderAttemptId = null; showReminderConfirmFor = null; Toast.makeText(context, "Marked as sent.", Toast.LENGTH_SHORT).show() }) { Text("Yes, sent") } },
            dismissButton = { TextButton(onClick = { vm.markReminderNotSent(confirmReminderId); pendingReminderAttemptId = null; showReminderConfirmFor = null }) { Text("Not sent") } }
        )
    }

    val payRow = showPaymentDialogFor
    if (payRow != null) {
        ModalBottomSheet(onDismissRequest = { showPaymentDialogFor = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            PaymentSheet(row = payRow, onDismiss = { showPaymentDialogFor = null }, onSave = { amountPaise, method, ref, note, paidAt ->
                vm.addPayment(payRow.customerNo, payRow.customerName, amountPaise, method, ref, note, paidAt)
                showPaymentDialogFor = null
            })
        }
    }
    val promiseRow = showPromiseDialogFor
    if (promiseRow != null) {
        ModalBottomSheet(onDismissRequest = { showPromiseDialogFor = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            PromiseSheet(row = promiseRow, onDismiss = { showPromiseDialogFor = null }, onSave = { amountPaise, dueDate, remark ->
                vm.addPromise(promiseRow.customerNo, promiseRow.customerName, amountPaise, dueDate, remark)
                showPromiseDialogFor = null
            })
        }
    }
    val reverseTarget = reversePaymentTarget
    if (reverseTarget != null) {
        var reverseReason by rememberSaveable(reverseTarget.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reversePaymentTarget = null },
            icon = { Icon(Icons.Default.Restore, contentDescription = null) },
            title = { Text("Reverse payment?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${reverseTarget.customerName} • ${Formatters.inrPaise(reverseTarget.amountPaise)}")
                    Text("The payment is kept for audit but excluded from collected totals and balances.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = reverseReason,
                        onValueChange = { reverseReason = it },
                        label = { Text("Reason (optional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.reversePayment(reverseTarget.id, reverseReason.ifBlank { null })
                    vm.loadLedger(reverseTarget.customerNo)
                    reversePaymentTarget = null
                }) { Text("Reverse") }
            },
            dismissButton = { TextButton(onClick = { reversePaymentTarget = null }) { Text("Cancel") } }
        )
    }
    val pendingSendItem = pendingSend
    val detailItem = selectedDetail
    if (detailItem != null) {
        val r = detailItem.row
        LaunchedEffect(r.customerNo) { vm.loadLedger(r.customerNo) }
        val activeLedger = ledger?.takeIf { it.customerNo == r.customerNo }
        val custPayments = activeLedger?.payments?.take(5) ?: state.payments.filter { it.customerNo == r.customerNo }.take(5)
        AlertDialog(
            onDismissRequest = { selectedDetail = null; vm.clearLedger() },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = { Text(r.customerName, fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Code: ${r.customerNo}", style = MaterialTheme.typography.bodySmall)
                    Text("City: ${r.city.ifBlank { "-" }}  •  ASM: ${r.asmName.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    InfoLine("0-15", Formatters.inrPaise(r.due0To15Paise))
                    InfoLine("16-30", Formatters.inrPaise(r.due16To30Paise))
                    InfoLine("31-45", Formatters.inrPaise(r.due31To45Paise))
                    InfoLine("46-60", Formatters.inrPaise(r.due46To60Paise))
                    InfoLine("61-90", Formatters.inrPaise(r.due61To90Paise))
                    InfoLine("Above 90", Formatters.inrPaise(r.dueAbove90Paise), valueColor = if (r.dueAbove90Paise>0L) Color(0xFFD94848) else MaterialTheme.colorScheme.onSurface)
                    HorizontalDivider()
                    InfoLine("0-30 (Not due)", Formatters.inrPaise(r.notDue0To30Paise), valueColor = Color(0xFF16865D))
                    InfoLine("Overdue 31+", Formatters.inrPaise(r.overdue31PlusPaise), valueColor = Color(0xFFD94848))
                    InfoLine("Total Outstanding", Formatters.inrPaise(r.totalOutstandingPaise), valueColor = Color(0xFF087F5B))
                    if (activeLedger != null) {
                        HorizontalDivider()
                        Text("Reconciliation", fontWeight = FontWeight.SemiBold)
                        InfoLine("Billed (report)", Formatters.inrPaise(activeLedger.billedPaise))
                        InfoLine("Collected (this report)", Formatters.inrPaise(activeLedger.collectedAgainstLatestPaise), valueColor = Color(0xFF16865D))
                        InfoLine(
                            "Balance",
                            Formatters.inrPaise(activeLedger.balancePaise),
                            valueColor = if (activeLedger.balancePaise > 0L) Color(0xFFD94848) else Color(0xFF16865D)
                        )
                        if (activeLedger.balancePaise < 0L) {
                            Text("Advance/credit balance from payments.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        val openPromises = activeLedger.promises.filter { it.status == "OPEN" }
                        if (openPromises.isNotEmpty()) {
                            val promised = openPromises.sumOf { it.promisedAmountPaise }
                            val overdue = openPromises.count { it.dueDate < System.currentTimeMillis() }
                            InfoLine(
                                "Open promises (${openPromises.size})",
                                Formatters.inrPaise(promised) + if (overdue > 0) " • $overdue overdue" else ""
                            )
                        }
                    }
                    HorizontalDivider()
                    Text("Payment details", fontWeight = FontWeight.SemiBold)
                    Text("A/C: ${r.virtualAccountNo.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    Text("IFSC: ${r.bankIfsc.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Beneficiary: ${r.beneficiaryName.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Bank: ${r.bankName.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    val p = detailItem.phoneNumber
                    if (!p.isNullOrBlank()) Text("Mobile: ${Formatters.displayPhone(p)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    val copyDetails = listOf("Customer: ${r.customerName}", "Code: ${r.customerNo}", "Outstanding: ${Formatters.inrPaise(r.totalOutstandingPaise)}", "A/C: ${r.virtualAccountNo.ifBlank { "-" }}", "IFSC: ${r.bankIfsc.ifBlank { "-" }}", "Beneficiary: ${r.beneficiaryName.ifBlank { "-" }}", "Bank: ${r.bankName.ifBlank { "-" }}").joinToString("\n")
                    TextButton(onClick = { clipboard.setText(AnnotatedString(copyDetails)); vm.reportMessage("Payment details copied") }) { Icon(Icons.Default.ContentCopy, null); Spacer(Modifier.width(6.dp)); Text("Copy details") }
                    if (custPayments.isNotEmpty()) {
                        HorizontalDivider()
                        Text("Recent payments", fontWeight = FontWeight.SemiBold)
                        custPayments.forEach { pay ->
                            val rev = pay.reversedAt != null
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${Formatters.dateOnly(pay.paidAt)} • ${Formatters.inrPaise(pay.amountPaise)} • ${pay.method}${if (rev) " (reversed)" else ""}",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (rev) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF16865D)
                                )
                                if (!rev) {
                                    TextButton(onClick = { reversePaymentTarget = pay }) {
                                        Text("Reverse", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    val custReminders = state.reminderEvents.filter { it.customerNo == r.customerNo }.take(3)
                    if (custReminders.isNotEmpty()) {
                        HorizontalDivider()
                        Text("Recent reminders", fontWeight = FontWeight.SemiBold)
                        custReminders.forEach { ev ->
                            val label = when (ev.status) { "WHATSAPP_LAUNCHED" -> "Launched"; "USER_CONFIRMED_SENT" -> "Sent"; "NOT_SENT" -> "Not sent"; "FAILED_TO_LAUNCH" -> "Failed"; else -> ev.status }
                            Text("${Formatters.dateTime(ev.createdAt)} • $label • ${Formatters.inrPaise(ev.amountPaise)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = {
                val p = detailItem.phoneNumber
                if (!p.isNullOrBlank()) TextButton(onClick = { selectedDetail = null; pendingSend = detailItem }) { Text("Send WhatsApp") } else TextButton(onClick = { selectedDetail = null }) { Text("Close") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { selectedDetail = null; showPromiseDialogFor = detailItem.row }) { Text("Promise") }
                    TextButton(onClick = { selectedDetail = null; showPaymentDialogFor = detailItem.row }) { Text("Payment") }
                    val p = detailItem.phoneNumber
                    if (!p.isNullOrBlank()) TextButton(onClick = { dialNumber(context, p) }) { Text("Call") }
                }
            }
        )
    }
    if (pendingSendItem != null) {
        val phone = pendingSendItem.phoneNumber
        var msg by rememberSaveable(pendingSendItem.row.customerNo, pendingSendItem.phoneNumber) { mutableStateOf(MessageBuilder.build(pendingSendItem.row)) }
        ModalBottomSheet(onDismissRequest = { pendingSend = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Send WhatsApp reminder", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${pendingSendItem.row.customerName} (${pendingSendItem.row.customerNo})", fontWeight = FontWeight.SemiBold)
                Text("Number: ${Formatters.displayPhone(phone ?: "")}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = msg, onValueChange = { msg = it }, label = { Text("Message (editable)") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                Text("WhatsApp will open with this message. You press Send there.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { pendingSend = null }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(onClick = {
                        if (phone.isNullOrBlank()) {
                            Toast.makeText(context, "Mobile number not saved.", Toast.LENGTH_SHORT).show()
                        } else {
                            val attemptId = vm.createReminderEvent(pendingSendItem.row, phone, msg)
                            val opened = sendWhatsApp(context, phone, msg)
                            if (opened) {
                                vm.markReminderLaunched(attemptId)
                                pendingReminderAttemptId = attemptId
                                Toast.makeText(context, "WhatsApp opened. Confirm send when you return.", Toast.LENGTH_SHORT).show()
                            } else {
                                vm.markReminderFailed(attemptId, "Could not open WhatsApp")
                            }
                        }
                        pendingSend = null
                    }, modifier = Modifier.weight(1f), enabled = msg.isNotBlank()) { Text("Open WhatsApp") }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showUpdateDialog && updateInfo != null) {
        val info = updateInfo!!
        AlertDialog(
            onDismissRequest = { if (!downloadingUpdate) showUpdateDialog = false },
            icon = { Icon(Icons.Default.SystemUpdate, contentDescription = null) },
            title = { Text("Update available", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Current: v${BuildConfig.VERSION_NAME}")
                    Text("Latest: v${info.latestVersion}", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    if (downloadingUpdate) {
                        LinearProgressIndicator(progress = { downloadProgress / 100f }, modifier = Modifier.fillMaxWidth())
                        Text("Downloading... $downloadProgress%")
                    } else {
                        Text("Download and install the latest signed release from GitHub.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                Button(enabled = !downloadingUpdate, onClick = {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && !UpdateChecker.canInstallPackages(context)) {
                        Toast.makeText(context, "Allow app installs for Duesy, then try again.", Toast.LENGTH_LONG).show()
                        UpdateChecker.openUnknownAppSourcesSettings(context)
                        return@Button
                    }
                    downloadingUpdate = true
                    downloadProgress = 0
                    listScope.launch {
                        try {
                            val file = UpdateChecker.downloadApk(context, info) { p -> downloadProgress = p }
                            downloadedApkPath = file.absolutePath
                            UpdateChecker.installApk(context, file)
                            showUpdateDialog = false
                        } catch (e: Exception) {
                            Toast.makeText(context, "Update failed: ${e.message ?: "unknown error"}", Toast.LENGTH_LONG).show()
                        } finally {
                            downloadingUpdate = false
                        }
                    }
                }) { Text(if (downloadingUpdate) "Downloading..." else "Update now") }
            },
            dismissButton = {
                if (!downloadingUpdate) TextButton(onClick = { showUpdateDialog = false }) { Text("Later") }
            }
        )
    }

    var showInstructions by remember { mutableStateOf(false) }
    var showClearReportConfirm by remember { mutableStateOf(false) }
    val downloadTemplateLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    context.assets.open("DueReminders_Excel_Template.xlsx").use { input -> input.copyTo(out) }
                } ?: error("Could not open output")
            }.onSuccess {
                Toast.makeText(context, "Template downloaded.", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "Template download failed.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importUri = pendingImportUri
    if (importUri != null) {
        AlertDialog(
            onDismissRequest = { pendingImportUri = null; pendingImportCount = null },
            icon = { Icon(Icons.Default.Restore, contentDescription = null) },
            title = { Text("Import backup?", fontWeight = FontWeight.Bold) },
            text = {
                val c = pendingImportCount
                Text(if (c != null) "Import $c numbers? This will merge/update existing saved numbers." else "Import this backup? This will merge/update existing saved numbers.")
            },
            confirmButton = {
                Button(onClick = {
                    val uri = importUri
                    pendingImportUri = null; pendingImportCount = null
                    vm.importBackup(uri) { _ -> appPrefs.numbersSavedSinceBackup = 0 }
                }) { Text("Import") }
            },
            dismissButton = { TextButton(onClick = { pendingImportUri = null; pendingImportCount = null }) { Text("Cancel") } }
        )
    }

    if (showBackupReminder) {
        AlertDialog(
            onDismissRequest = { showBackupReminder = false },
            icon = { Icon(Icons.Default.FileDownload, contentDescription = null) },
            title = { Text("Backup reminder") },
            text = { Text("You have saved new numbers. Backup your numbers so you don't lose them.") },
            confirmButton = { Button(onClick = {
                showBackupReminder = false
                appPrefs.backupReminderSnoozedUntil = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
                exportBackupNow("due_whatsapp_backup_${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}.json")
            }) { Text("Backup now") } },
            dismissButton = { TextButton(onClick = { showBackupReminder = false }) { Text("Later") } }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            icon = { Icon(Icons.Default.Palette, contentDescription = null) },
            title = { Text("Choose theme", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeMode.entries.forEach { mode ->
                        val selected = mode == themeMode
                        Surface(
                            onClick = { onThemeChange(mode); showThemeDialog = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.45f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary.copy(alpha=0.4f) else MaterialTheme.colorScheme.outline.copy(alpha=0.2f))
                        ) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(mode.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(1f))
                                if (selected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showThemeDialog = false }) { Text("Close") } }
        )
    }

    if (showSavePresetDialog) {
        val tab = state.selectedTab
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            icon = { Icon(Icons.Default.BookmarkAdd, contentDescription = null) },
            title = { Text("Save current view") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (tab == 1) "Save current reminder filters as a quick view." else "Save current dashboard filters as a quick view.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = presetNameDraft, onValueChange = { presetNameDraft = it }, label = { Text("View name") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val name = presetNameDraft.trim().ifBlank { if (tab == 1) "My reminder view" else "My dashboard view" }
                    val preset = FilterPreset(
                        id = java.util.UUID.randomUUID().toString(),
                        name = name,
                        tab = if (tab == 1) 1 else 0,
                        dashboardScope = dashboardScope,
                        dashboardDue = dashboardDueFilter,
                        reminderPeriod = reminderFilter,
                        reminderSort = reminderSort,
                        reminderCooldownDays = reminderCooldownDays.toIntOrNull() ?: 0,
                        reminderHideCooldown = reminderHideCooldown,
                        city = state.cityFilter,
                        asm = state.asmFilter,
                        query = if (tab == 1) reminderSearch else state.searchQuery,
                    )
                    val next = (filterPresets.filterNot { it.name.equals(name, true) && it.tab == preset.tab } + preset).takeLast(12)
                    filterPresets = next
                    appPrefs.filterPresetsJson = encodePresets(next)
                    showSavePresetDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showSavePresetDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = { Text("About", fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Duesy v${BuildConfig.VERSION_NAME}")
                    Text("Package: ${context.packageName}", style = MaterialTheme.typography.bodySmall)
                    Text("Data stays on your device. No server upload.", style = MaterialTheme.typography.bodySmall)
                    val last = appPrefs.lastBackupAt
                    if (last > 0L) Text("Last backup: ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(last))}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { showAbout = false; checkUpdates(manual = true) }) { Text("Check Update") } },
            dismissButton = { TextButton(onClick = { showAbout = false }) { Text("Close") } }
        )
    }

    if (showClearReportConfirm) {
        AlertDialog(
            onDismissRequest = { showClearReportConfirm = false },
            icon = { Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Clear loaded report?") },
            text = { Text("This removes the currently loaded Excel report from app memory/cache. Saved customer numbers will NOT be removed.") },
            confirmButton = { Button(onClick = { showClearReportConfirm = false; vm.clearLoadedReport() }) { Text("Clear report") } },
            dismissButton = { TextButton(onClick = { showClearReportConfirm = false }) { Text("Cancel") } }
        )
    }


    if (showInstructions) {
        AlertDialog(
            onDismissRequest = { showInstructions = false },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = { Text("How to use", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Download the Excel template and fill customer dues (same column format).")
                    Text("2. Import the .xlsx report (Dashboard/Reminders). Review sheet mapping before import.")
                    Text("3. In Customers tab, save mobile numbers once (contact picker or manual).")
                    Text("4. In Reminders tab, filter/sort, set cooldown if needed, then send WhatsApp reminders.")
                    Text("5. Use Settings → Export full backup regularly. Restore backup supports full or numbers-only JSON.")
                    Text("Note: App opens WhatsApp with prefilled message; you press Send in WhatsApp.")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showInstructions = false
                    downloadTemplateLauncher.launch("DueReminders_Excel_Template.xlsx")
                }) { Text("Download Template") }
            },
            dismissButton = { TextButton(onClick = { showInstructions = false }) { Text("Close") } }
        )
    }

    Scaffold(
        topBar = {
            AnimatedVisibility(
                visible = navVisible,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                TopAppBar(
                    title = {
                        Column {
                            Text("Duesy", fontWeight = FontWeight.Bold)
                            Text(
                                "Last upload: ${Formatters.reportUploadedLabel(state.lastReportSavedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    modifier = Modifier.background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF065F46), Color(0xFF087F5B), Color(0xFF42D6A4))
                        )
                    )
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            AnimatedVisibility(
                visible = navVisible,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
            ) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    val items = listOf(
                        Triple(0, "Dashboard", Icons.Default.Dashboard),
                        Triple(1, "Reminders", Icons.Default.NotificationsActive),
                        Triple(2, "Customers", Icons.Default.People),
                        Triple(3, "History", Icons.Default.History),
                        Triple(4, "Settings", Icons.Default.Settings),
                    )
                    items.forEach { (idx, label, icon) ->
                        NavigationBarItem(
                            selected = state.selectedTab == idx,
                            onClick = { vm.onTabChange(idx); navVisible = true },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, maxLines = 1) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            var fabOpen by remember { mutableStateOf(false) }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AnimatedVisibility(visible = fabOpen, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallFabAction("Import Excel", Icons.Default.UploadFile) { fabOpen = false; excelPicker.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel", "*/*")) }
                        SmallFabAction("Add customer", Icons.Default.PersonAdd) { fabOpen = false; vm.onTabChange(2) }
                        SmallFabAction("Reminders", Icons.Default.NotificationsActive) { fabOpen = false; vm.onTabChange(1) }
                    }
                }
                androidx.compose.material3.FloatingActionButton(
                    onClick = { fabOpen = !fabOpen },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(if (fabOpen) Icons.Default.Close else Icons.Default.Add, contentDescription = if (fabOpen) "Close quick actions" else "Quick actions")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        ) {
        val activeReminderItems = reminderItems
        val cooldownDays = reminderCooldownDays.toIntOrNull()?.coerceIn(0, 365) ?: 0
        val cooldownMs = cooldownDays * 24L * 60L * 60L * 1000L
        val nowMs = System.currentTimeMillis()
        val inCooldown: (DueCustomer) -> Boolean = { item ->
            cooldownDays > 0 && item.saved?.lastSentTimestamp?.let { nowMs - it < cooldownMs } == true
        }
        val baseByPeriod = when (reminderFilter) {
            "above_90" -> activeReminderItems.filter { it.row.hasAbove90() }
            "not_due_0_30" -> activeReminderItems.filter { it.row.notDue0To30Paise > 0L && !it.row.hasOverdue() }
            "overdue_31_plus" -> activeReminderItems.filter { it.row.hasOverdue() }
            else -> activeReminderItems
        }
        val baseAfterCooldown = if (reminderHideCooldown) baseByPeriod.filterNot(inCooldown) else baseByPeriod
        val filteredReminders = baseAfterCooldown.filter { item ->
            matchesQuery(reminderSearch, item.row.customerName, item.row.customerNo)
        }.let { list ->
            when (reminderSort) {
                "amount" -> list.sortedWith(compareByDescending<DueCustomer> { it.row.totalOutstandingPaise }.thenBy { it.row.customerName.lowercase() })
                "overdue" -> list.sortedWith(compareByDescending<DueCustomer> { it.row.overdue31PlusPaise }.thenByDescending { it.row.dueAbove90Paise }.thenBy { it.row.customerName.lowercase() })
                "last_sent" -> list.sortedWith(compareBy<DueCustomer> { it.saved?.lastSentTimestamp ?: Long.MAX_VALUE }.thenByDescending { it.row.totalOutstandingPaise })
                else -> list.sortedWith(compareBy<DueCustomer> { it.row.customerName.trim().lowercase() }.thenBy { it.row.customerNo.lowercase() })
            }
        }
        val cooldownCount = baseByPeriod.count(inCooldown)
        val selectedTotalNotDue = filteredReminders.sumOf { it.row.notDue0To30Paise }
        val selectedTotalOverdue = filteredReminders.sumOf { it.row.overdue31PlusPaise }
        val selectedTotalOutstanding = filteredReminders.sumOf { it.row.totalOutstandingPaise }
        val selectedSentToday = filteredReminders.count { Formatters.isSentToday(it.saved?.lastSentTimestamp) }
        val countTotal = activeReminderItems.size
        val countOverdue = activeReminderItems.count { it.row.hasOverdue() }
        val countAbove90 = activeReminderItems.count { it.row.hasAbove90() }
        val countNotDue = activeReminderItems.count { it.row.notDue0To30Paise > 0L && !it.row.hasOverdue() }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)
        ) {
            item {
                if (state.isLoading) {
                    LinearLoadingBar()
                }
            }

            when (state.selectedTab) {
                0 -> { // Dashboard
                    item {
                        DashboardScreen(
                            state = state,
                            dashboardScope = dashboardScope,
                            selectedNos = dashboardSelected,
                            balanceFilter = dashboardDueFilter,
                            presets = filterPresets.filter { it.tab == 0 },
                            onScopeChange = { dashboardScope = it },
                            onBalanceFilterChange = { dashboardDueFilter = it },
                            onToggleSelected = { no ->
                                val next = dashboardSelected.toMutableList()
                                if (!next.remove(no)) next.add(no)
                                dashboardSelected = next
                            },
                            onSelectAll = { nos -> dashboardSelected = (dashboardSelected + nos).distinct() },
                            onClearSelected = { dashboardSelected = emptyList() },
                            onUpload = { excelPicker.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel", "*/*")) },
                            onOpenReminders = { vm.onTabChange(1) },
                            onOpenCustomers = { vm.onTabChange(2) },
                            onOpenHistory = { vm.onTabChange(3) },
                            onApplyPreset = { p ->
                                dashboardScope = p.dashboardScope
                                dashboardDueFilter = p.dashboardDue
                                vm.onSearchQueryChange(p.query)
                                vm.onCityFilterChange(p.city)
                                vm.onAsmFilterChange(p.asm)
                            },
                            onSavePreset = { presetNameDraft = ""; showSavePresetDialog = true; vm.onTabChange(0) },
                            onDeletePreset = { id -> filterPresets = filterPresets.filterNot { it.id == id }.also { appPrefs.filterPresetsJson = encodePresets(it) } }
                        )
                    }
                }
                1 -> { // Reminders
                    item {
                        SummaryTiles(selectedTotalNotDue, selectedTotalOverdue, selectedTotalOutstanding, selectedSentToday, filteredReminders.size)
                    }
                    if (state.reportRows.isEmpty()) {
                        item {
                            Column {
                                Button(
                                    onClick = { excelPicker.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel", "*/*")) },
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(52.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.UploadFile, contentDescription = "Import Excel"); Spacer(Modifier.width(8.dp))
                                    Text("Upload Excel")
                                }
                                Text("Use template format or a report with clear headers. You can map columns during import.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp))
                            }
                        }
                    }
                    item {
                        var expanded by remember { mutableStateOf(false) }
                        var sortExpanded by remember { mutableStateOf(false) }
                        var cooldownExpanded by remember { mutableStateOf(false) }
                        val options = listOf(
                            "total" to "Total Outstanding (All days) ($countTotal)",
                            "overdue_31_plus" to "Overdue (31+ days) ($countOverdue)",
                            "above_90" to "Above 90 days (Urgent) ($countAbove90)",
                            "not_due_0_30" to "0-30 days (Not due yet) ($countNotDue)"
                        )
                        val sortOptions = listOf("name" to "Name", "amount" to "Highest amount", "overdue" to "Most overdue", "last_sent" to "Oldest reminder first")
                        val selectedLabel = options.firstOrNull { it.first == reminderFilter }?.second ?: options.first().second
                        val sortLabel = sortOptions.firstOrNull { it.first == reminderSort }?.second ?: "Name"
                        val cooldownLabel = when (cooldownDays) { 0 -> "No cooldown"; 1 -> "1 day"; else -> "$cooldownDays days" }
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = Modifier.weight(1f)) {
                                    OutlinedTextField(value = selectedLabel, onValueChange = {}, readOnly = true, label = { Text("Due period") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
                                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                        options.forEach { (key, label) -> DropdownMenuItem(text = { Text(label) }, onClick = { reminderFilter = key; appPrefs.reminderFilter = key; expanded = false }) }
                                    }
                                }
                                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.tertiary, shadowElevation = 2.dp) {
                                    IconButton(onClick = { showSearchField = !showSearchField; if (!showSearchField) reminderSearch = "" }) { Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onTertiary) }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                ExposedDropdownMenuBox(expanded = sortExpanded, onExpandedChange = { sortExpanded = !sortExpanded }, modifier = Modifier.weight(1f)) {
                                    OutlinedTextField(value = sortLabel, onValueChange = {}, readOnly = true, label = { Text("Sort by") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sortExpanded) }, modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
                                    DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                                        sortOptions.forEach { (key, label) -> DropdownMenuItem(text = { Text(label) }, onClick = { reminderSort = key; appPrefs.reminderSort = key; sortExpanded = false }) }
                                    }
                                }
                                ExposedDropdownMenuBox(expanded = cooldownExpanded, onExpandedChange = { cooldownExpanded = !cooldownExpanded }, modifier = Modifier.weight(1f)) {
                                    OutlinedTextField(value = cooldownLabel, onValueChange = {}, readOnly = true, label = { Text("Reminder cooldown") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cooldownExpanded) }, modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
                                    DropdownMenu(expanded = cooldownExpanded, onDismissRequest = { cooldownExpanded = false }) {
                                        listOf(0, 1, 3, 7, 14).forEach { d ->
                                            val label = when (d) { 0 -> "No cooldown"; 1 -> "1 day"; else -> "$d days" }
                                            DropdownMenuItem(text = { Text(label) }, onClick = { reminderCooldownDays = d.toString(); appPrefs.reminderCooldownDays = d; cooldownExpanded = false })
                                        }
                                    }
                                }
                            }
                            if (cooldownDays > 0) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        if (reminderHideCooldown) "Hiding $cooldownCount recently messaged" else "$cooldownCount customers messaged in last $cooldownDays day(s)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { reminderHideCooldown = !reminderHideCooldown; appPrefs.reminderHideCooldown = reminderHideCooldown }) {
                                        Text(if (reminderHideCooldown) "Show them" else "Hide them")
                                    }
                                }
                            }
                            if (showSearchField) {
                                OutlinedTextField(value = reminderSearch, onValueChange = { reminderSearch = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp), placeholder = { Text("Search name / code") }, leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }, trailingIcon = { if (reminderSearch.isNotBlank()) IconButton(onClick = { reminderSearch = "" }) { Icon(Icons.Default.Clear, contentDescription = "Clear") } else IconButton(onClick = { showSearchField = false; reminderSearch = "" }) { Icon(Icons.Default.Close, contentDescription = "Close") } })
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Saved views", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                TextButton(onClick = { presetNameDraft = ""; showSavePresetDialog = true }) { Text("Save view") }
                            }
                            val reminderPresets = filterPresets.filter { it.tab == 1 }
                            if (reminderPresets.isEmpty()) {
                                Text("Save current reminder filters for quick access.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                                    reminderPresets.forEach { preset ->
                                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(preset.name, maxLines = 1, style = MaterialTheme.typography.labelMedium, modifier = Modifier.clickable {
                                                    reminderFilter = preset.reminderPeriod; appPrefs.reminderFilter = preset.reminderPeriod
                                                    reminderSort = preset.reminderSort; appPrefs.reminderSort = preset.reminderSort
                                                    reminderCooldownDays = preset.reminderCooldownDays.toString(); appPrefs.reminderCooldownDays = preset.reminderCooldownDays
                                                    reminderHideCooldown = preset.reminderHideCooldown; appPrefs.reminderHideCooldown = preset.reminderHideCooldown
                                                    vm.onSearchQueryChange(preset.query); reminderSearch = preset.query
                                                    vm.onCityFilterChange(preset.city); vm.onAsmFilterChange(preset.asm)
                                                }.padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp))
                                                IconButton(onClick = { filterPresets = filterPresets.filterNot { it.id == preset.id }.also { list -> appPrefs.filterPresetsJson = encodePresets(list) } }, modifier = Modifier.size(30.dp)) {
                                                    Icon(Icons.Default.Close, contentDescription = "Delete view", modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (!state.reportRows.isNotEmpty()) {
                        item { EmptyState("Upload today's Excel report first.\nThen add numbers in Customers tab."); Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.Center) { TextButton(onClick = { downloadTemplateLauncher.launch("DueReminders_Excel_Template.xlsx") }) { Text("Download Excel Template") } } }
                    } else if (reminderItems.isEmpty()) {
                        item { EmptyState("No saved mobile numbers found for this report.\nGo to Customers tab and add numbers.") }
                    } else if (filteredReminders.isEmpty()) {
                        item { EmptyState("No customers in this list."); if (reminderSearch.isNotBlank()) Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.Center) { TextButton(onClick = { reminderSearch = "" }) { Text("Clear search") } } }
                    } else {
                        items(filteredReminders, key = { "due_${reminderFilter}_${it.customerNo}" }) { item ->
                            DueCustomerCard(item = item, onSend = {
                                val phone = item.phoneNumber
                                if (phone.isNullOrBlank()) Toast.makeText(context, "Mobile number not saved. Add number in Customers tab.", Toast.LENGTH_SHORT).show() else pendingSend = item
                            }, onDetails = { selectedDetail = item })
                        }
                    }
                }
                2 -> { // Customers / Add Numbers
                    val savedCount = state.reportRows.count { !savedByNo[it.customerNo]?.phoneNumber.isNullOrBlank() }
                    val totalCount = state.reportRows.size
                    val missingCount = (totalCount - savedCount).coerceAtLeast(0)
                    item {
                        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha=0.20f))) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) { Text("Customers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("Saved $savedCount of $totalCount numbers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) { Text("${if (totalCount==0) 0 else (savedCount*100/totalCount)}%", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer) }
                                }
                                OutlinedTextField(value = state.searchQuery, onValueChange = vm::onSearchQueryChange, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), placeholder = { Text("Search name or code") }, leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }, trailingIcon = { if (state.searchQuery.isNotBlank()) IconButton(onClick = { vm.onSearchQueryChange("") }) { Icon(Icons.Default.Clear, contentDescription = "Clear") } })
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("missing" to "Missing ($missingCount)", "saved" to "Saved ($savedCount)", "all" to "All ($totalCount)").forEach { (key, label) ->
                                        val selected = addNumberFilter == key
                                        Surface(onClick = { addNumberFilter = key }, shape = RoundedCornerShape(10.dp), color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.45f), border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.secondary.copy(alpha=0.35f) else MaterialTheme.colorScheme.outline.copy(alpha=0.15f))) {
                                            Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    FilterDropdown("City", state.cityFilter, cities, vm::onCityFilterChange, Modifier.weight(1f))
                                    FilterDropdown("ASM", state.asmFilter, asms, vm::onAsmFilterChange, Modifier.weight(1f))
                                }
                                if (state.cityFilter != "All" || state.asmFilter != "All" || state.searchQuery.isNotBlank() || customerBalanceFilter != "all" || addNumberFilter != "all") {
                                    TextButton(onClick = { vm.onSearchQueryChange(""); vm.onCityFilterChange("All"); vm.onAsmFilterChange("All"); customerBalanceFilter = "all"; addNumberFilter = "all" }) { Text("Clear filters") }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                    listOf(
                                        "all" to "All balances",
                                        "outstanding" to "Outstanding",
                                        "overdue" to "Overdue",
                                        "cleared" to "Cleared"
                                    ).forEach { (key, label) ->
                                        val selected = customerBalanceFilter == key
                                        Surface(onClick = { customerBalanceFilter = key }, shape = RoundedCornerShape(10.dp), color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.45f), border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary.copy(alpha=0.35f) else MaterialTheme.colorScheme.outline.copy(alpha=0.15f))) {
                                            Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    val addList = filteredAll.filter { row ->
                        val has = !savedByNo[row.customerNo]?.phoneNumber.isNullOrBlank()
                        val numberOk = when (addNumberFilter) { "saved" -> has; "all" -> true; else -> !has }
                        val balanceOk = when (customerBalanceFilter) {
                            "outstanding" -> row.hasAnyOutstanding()
                            "overdue" -> row.hasOverdue()
                            "cleared" -> !row.hasAnyOutstanding()
                            else -> true
                        }
                        numberOk && balanceOk
                    }
                    if (!state.reportRows.isNotEmpty()) item { EmptyState("Upload Excel report first from Dashboard/Reminders.\nThen add customer mobile numbers here.") }
                    else if (addList.isEmpty()) item { EmptyState(if (addNumberFilter=="missing") "All customers in this view already have numbers." else "No customer found.") }
                    else items(addList, key = { "all_${it.customerNo}_${it.customerName}" }) { row ->
                        val saved = savedByNo[row.customerNo]
                        AllCustomerCard(row = row, saved = saved, onPickContact = { pendingPickRow = row; runCatching { contactPicker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)) }.onFailure { Toast.makeText(context, "Could not open contacts.", Toast.LENGTH_SHORT).show() } }, onManualPhone = { vm.openManualPhone(row) }, onRemove = { pendingDelete = row }, onCopyPhone = { saved?.phoneNumber?.let { clipboard.setText(AnnotatedString(Formatters.displayPhone(it))); Toast.makeText(context, "Number copied", Toast.LENGTH_SHORT).show() } }, onCall = { saved?.phoneNumber?.let { dialNumber(context, it) } })
                    }
                }
                3 -> { // History
                    item { HistoryScreen(state = state, onUpdatePromiseStatus = { id, status -> vm.updatePromiseStatus(id, status) }) }
                }
                4 -> { // Settings
                    item { SettingsScreen(state = state, onTheme = { showThemeDialog = true }, onExport = { exportBackupNow("duesy_backup_${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}.json") }, onExportFull = { exportFullBackupLauncher.launch("duesy_full_backup_${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}.json") }, onExportPaymentsCsv = { exportPaymentsCsvLauncher.launch("duesy_payments_${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}.csv") }, onExportOverdueCsv = { exportOverdueCsvLauncher.launch("duesy_overdue_${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}.csv") }, onImport = { importBackupLauncher.launch(arrayOf("application/json","text/*","*/*")) }, onTemplate = { downloadTemplateLauncher.launch("DueReminders_Excel_Template.xlsx") }, onCheckUpdate = { checkUpdates(manual = true) }, onAbout = { showAbout = true }, onInstructions = { showInstructions = true }, onClearReport = { showClearReportConfirm = true }) }
                }
            }
        }


        val canScroll by remember {
            derivedStateOf {
                val info = listState.layoutInfo
                val total = info.totalItemsCount
                val visible = info.visibleItemsInfo
                if (total <= 0 || visible.isEmpty()) false
                else !(visible.first().index == 0 && visible.first().offset >= info.viewportStartOffset &&
                    visible.last().index == total - 1 && (visible.last().offset + visible.last().size) <= info.viewportEndOffset)
            }
        }
        var showScrollbar by remember { mutableStateOf(false) }
        LaunchedEffect(listState.isScrollInProgress, canScroll) {
            if (listState.isScrollInProgress && canScroll) {
                showScrollbar = true
            } else {
                kotlinx.coroutines.delay(700)
                if (!listState.isScrollInProgress) showScrollbar = false
            }
        }
        AnimatedVisibility(
            visible = canScroll && showScrollbar,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            val density = LocalDensity.current
            var trackHeightPx by remember { mutableStateOf(1) }
            val thumbHeightPx = with(density) { 52.dp.toPx() }
            val maxThumbOffset = (trackHeightPx - thumbHeightPx).coerceAtLeast(1f)
            val layoutInfo = listState.layoutInfo
            val visible = layoutInfo.visibleItemsInfo
            val totalItems = layoutInfo.totalItemsCount.coerceAtLeast(1)
            val avgItemSize = if (visible.isNotEmpty()) visible.sumOf { it.size }.toFloat() / visible.size.toFloat() else 1f
            val totalContentPx = (avgItemSize * totalItems).coerceAtLeast(1f)
            val viewportPx = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).coerceAtLeast(1)
            val scrollableContentPx = (totalContentPx - viewportPx).coerceAtLeast(1f)
            val currentPx = (listState.firstVisibleItemIndex * avgItemSize) + listState.firstVisibleItemScrollOffset
            val progress = (currentPx / scrollableContentPx).coerceIn(0f, 1f)
            val shownOffset = (progress * maxThumbOffset).coerceIn(0f, maxThumbOffset)

            Box(
                modifier = Modifier
                    .padding(end = 3.dp, top = 10.dp, bottom = 10.dp)
                    .width(22.dp)
                    .fillMaxHeight()
                    .onSizeChanged { trackHeightPx = it.height.coerceAtLeast(1) }
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxHeight()
                        .width(6.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFD8EFE7).copy(alpha = 0.85f),
                                    Color(0xFFC9DDD6).copy(alpha = 0.85f)
                                )
                            ),
                            RoundedCornerShape(6.dp)
                        )
                )
                Box(
                    modifier = Modifier
                        .offset { IntOffset(0, shownOffset.roundToInt()) }
                        .align(Alignment.TopCenter)
                        .width(14.dp)
                        .height(52.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF38A98A).copy(alpha = 0.95f),
                                    Color(0xFF42D6A4).copy(alpha = 0.90f)
                                )
                            ),
                            RoundedCornerShape(8.dp)
                        )
                        .pointerInput(maxThumbOffset) {
                            detectVerticalDragGestures(
                                onDragStart = { showScrollbar = true },
                                onDragEnd = { },
                                onDragCancel = { },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    showScrollbar = true
                                    if (maxThumbOffset <= 1f) return@detectVerticalDragGestures
                                    val ratio = scrollableContentPx / maxThumbOffset
                                    listState.dispatchRawDelta(dragAmount * ratio)
                                }
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 2.dp)
                                    .width(8.dp)
                                    .height(1.dp)
                                    .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(1.dp))
                            )
                        }
                    }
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
private fun AgingRow(label: String, amountPaise: Long, color: Color, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable { onClick() } else Modifier).padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = if (onClick != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
        }
        Text(Formatters.inrPaise(amountPaise), fontWeight = FontWeight.SemiBold, color = if (amountPaise > 0) color else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SmallFabAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp, shadowElevation = 2.dp) {
            Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
        androidx.compose.material3.SmallFloatingActionButton(onClick = onClick, containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer) {
            Icon(icon, contentDescription = label)
        }
    }
}

@Composable
private fun LinearLoadingBar() {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("Loading...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.fillMaxWidth(0.45f).height(14.dp).clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
                Box(Modifier.fillMaxWidth(0.75f).height(22.dp).clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.7f)))
            }
        }
    }
}

@Composable
private fun SummaryTiles(
    totalNotDue: Long,
    totalOverdue: Long,
    totalOutstanding: Long,
    sentToday: Int,
    totalCustomers: Int,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BigStatTile("0–30 Days\nNot due yet", Formatters.inrPaise(totalNotDue), Color(0xFF4CAF7A).copy(alpha=0.12f), Color(0xFF4CAF7A), Modifier.weight(1f))
            BigStatTile("31+ Days\nOverdue", Formatters.inrPaise(totalOverdue), Color(0xFFE35D5D).copy(alpha=0.10f), Color(0xFFE35D5D), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BigStatTile("Total\nOutstanding", Formatters.inrPaise(totalOutstanding), Color(0xFF4F8BFF).copy(alpha=0.10f), Color(0xFF4F8BFF), Modifier.weight(1f))
            BigStatTile("Sent Today", "$sentToday / $totalCustomers", MaterialTheme.colorScheme.tertiaryContainer.copy(alpha=0.45f), Color(0xFFE0A04A), Modifier.weight(1f))
        }
    }
}

@Composable
private fun BigStatTile(title: String, value: String, bg: Color, fg: Color, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Card(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, fg.copy(alpha = 0.20f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = fg, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (onClick != null) {
                Spacer(Modifier.height(4.dp))
                Text("Tap to view", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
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
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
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

private fun sendWhatsApp(context: Context, phone91Digits: String, message: String): Boolean {
    val encoded = URLEncoder.encode(message, "UTF-8")
    val url = "https://wa.me/$phone91Digits?text=$encoded"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply { setPackage("com.whatsapp") }
    return try {
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            true
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open WhatsApp: ${e.message}", Toast.LENGTH_LONG).show()
            false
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
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = "Code: $code",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SmallPill(text: String, bg: Color, fg: Color, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(text, style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DueCustomerCard(item: DueCustomer, onSend: () -> Unit, onDetails: () -> Unit = {}) {
    val row = item.row
    val saved = item.saved
    val hasPhone = !saved?.phoneNumber.isNullOrBlank()
    val sentToday = Formatters.isSentToday(saved?.lastSentTimestamp)
    val urgent = row.hasAbove90()
    val primaryLabel = when {
        row.hasAbove90() -> "Above 90 Due"
        row.hasOverdue() -> "Overdue 31+ Due"
        row.notDue0To30Paise > 0L -> "0–30 Due"
        else -> "Total Outstanding"
    }
    val primaryAmount = when {
        row.hasAbove90() -> row.dueAbove90Paise
        row.hasOverdue() -> row.overdue31PlusPaise
        row.notDue0To30Paise > 0L -> row.notDue0To30Paise
        else -> row.totalOutstandingPaise
    }
    val primaryColor = when {
        row.hasAbove90() || row.hasOverdue() -> Color(0xFFD94848)
        row.notDue0To30Paise > 0L -> Color(0xFF16865D)
        else -> Color(0xFF087F5B)
    }
    val cardTint = when {
        urgent -> Color(0xFFD94848)
        sentToday -> Color(0xFF16865D)
        row.hasOverdue() -> Color(0xFFE59A32)
        row.notDue0To30Paise > 0L -> Color(0xFF087F5B)
        else -> Color(0xFF087F5B)
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp).animateContentSize(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, cardTint.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(row.customerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        CodeBadge(row.customerNo)
                        if (urgent) SmallPill("URGENT 90+", Color(0xFFD94848).copy(alpha=0.10f), Color(0xFFD94848))
                        if (sentToday) SmallPill("SENT", Color(0xFF16865D).copy(alpha=0.12f), Color(0xFF16865D), Icons.Default.CheckCircle)
                        if (!row.hasOverdue() && row.notDue0To30Paise > 0L) SmallPill("0-30 DUE", Color(0xFF087F5B).copy(alpha=0.10f), Color(0xFF087F5B))
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("${row.city.ifBlank { "-" }} • ${row.asmName.ifBlank { "-" }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val sentAt = saved?.lastSentTimestamp
                    if (sentAt != null && sentAt > 0L) {
                        Text(
                            if (sentToday) "Last sent: ${Formatters.timeAgo(sentAt)}" else "Last sent: ${SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(sentAt))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sentToday) Color(0xFF16865D) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), shape = RoundedCornerShape(8.dp), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha=0.25f))) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
                    Text(primaryLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Text(Formatters.inrPaise(primaryAmount), style = MaterialTheme.typography.titleSmall, color = primaryColor, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AmountMini("0–30", row.notDue0To30Paise, Modifier.weight(1f), Color(0xFF16865D))
                        AmountMini("31–90+", row.overdue31PlusPaise, Modifier.weight(1f), Color(0xFFD94848))
                        AmountMini("Total", row.totalOutstandingPaise, Modifier.weight(1f), MaterialTheme.colorScheme.secondary)
                    }
                    if (row.dueAbove90Paise > 0L) {
                        Text("Above 90: ${Formatters.inrPaise(row.dueAbove90Paise)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD94848), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            if (hasPhone) {
                Text("Mobile: ${Formatters.displayPhone(saved!!.phoneNumber)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onSend,
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F8F4E), contentColor = Color.White)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Send WhatsApp Message", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDetails, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp), modifier = Modifier.height(32.dp)) { Text("Details", style = MaterialTheme.typography.labelMedium) }
                }
            } else {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha=0.35f), shape = RoundedCornerShape(8.dp)) {
                    Text("No mobile number saved. Add in Add Numbers tab.", modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun AmountMini(label: String, value: Long, modifier: Modifier = Modifier, color: Color) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        Text(Formatters.inrPaise(value), style = MaterialTheme.typography.titleSmall, color = if (value > 0L) color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.8f), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AllCustomerCard(
    row: CustomerRow,
    saved: SavedCustomer?,
    onPickContact: () -> Unit,
    onManualPhone: () -> Unit,
    onRemove: () -> Unit,
    onCopyPhone: () -> Unit,
    onCall: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val hasPhone = !saved?.phoneNumber.isNullOrBlank()
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(row.customerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(row.customerNo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (hasPhone) {
                        Text("•", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.displayPhone(saved!!.phoneNumber), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    } else {
                        Text("•", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("No number", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (hasPhone) {
                OutlinedButton(
                    onClick = onPickContact,
                    modifier = Modifier.height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                ) { Text("Change", style = MaterialTheme.typography.labelMedium) }
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Menu, contentDescription = "More")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Edit number") }, onClick = { menuOpen = false; onManualPhone() })
                        DropdownMenuItem(text = { Text("Copy number") }, onClick = { menuOpen = false; onCopyPhone() })
                        DropdownMenuItem(text = { Text("Call") }, onClick = { menuOpen = false; onCall() })
                        DropdownMenuItem(text = { Text("Remove", color = MaterialTheme.colorScheme.error) }, onClick = { menuOpen = false; onRemove() })
                    }
                }
            } else {
                Button(
                    onClick = onPickContact,
                    modifier = Modifier.height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) { Text("Add", style = MaterialTheme.typography.labelMedium) }
                IconButton(onClick = onManualPhone, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Type number", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    state: UiState,
    dashboardScope: String,
    selectedNos: List<String>,
    balanceFilter: String,
    presets: List<FilterPreset>,
    onScopeChange: (String) -> Unit,
    onBalanceFilterChange: (String) -> Unit,
    onToggleSelected: (String) -> Unit,
    onSelectAll: (List<String>) -> Unit,
    onClearSelected: () -> Unit,
    onUpload: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenHistory: () -> Unit,
    onApplyPreset: (FilterPreset) -> Unit,
    onSavePreset: () -> Unit,
    onDeletePreset: (String) -> Unit,
) {
    var showPicker by remember { mutableStateOf(false) }
    var pickerSearch by remember { mutableStateOf("") }
    val savedNos = remember(state.savedCustomers) {
        state.savedCustomers.filter { it.phoneNumber.isNotBlank() }.map { it.customerNo }.toSet()
    }
    val selectedSet = selectedNos.toSet()
    val scopedRows = remember(state.reportRows, dashboardScope, selectedNos, savedNos) {
        when (dashboardScope) {
            "saved" -> state.reportRows.filter { it.customerNo in savedNos }
            "selected" -> state.reportRows.filter { it.customerNo in selectedSet }
            else -> state.reportRows
        }
    }
    val rows = remember(scopedRows, balanceFilter) {
        when (balanceFilter) {
            "outstanding" -> scopedRows.filter { it.hasAnyOutstanding() }
            "overdue" -> scopedRows.filter { it.hasOverdue() }
            "above90" -> scopedRows.filter { it.hasAbove90() }
            else -> scopedRows
        }
    }
    val scopedCustomerNos = remember(rows) { rows.map { it.customerNo }.toSet() }
    val onlyMine = dashboardScope != "all"
    val totalOutstanding = rows.sumOf { it.totalOutstandingPaise }
    val totalOverdue = rows.sumOf { it.overdue31PlusPaise }
    val overdueCustomers = rows.count { it.hasOverdue() }
    val above90Customers = rows.count { it.hasAbove90() }
    val savedCount = savedNos.size
    val paymentsTotal = state.payments
        .filter { it.reversedAt == null && (!onlyMine || it.customerNo in scopedCustomerNos) }
        .sumOf { it.amountPaise }
    val today = java.util.Calendar.getInstance().apply { set(java.util.Calendar.HOUR_OF_DAY,0); set(java.util.Calendar.MINUTE,0); set(java.util.Calendar.SECOND,0); set(java.util.Calendar.MILLISECOND,0)}.timeInMillis
    val remindersToday = state.reminderEvents.count {
        it.createdAt >= today &&
            (it.status == "WHATSAPP_LAUNCHED" || it.status == "USER_CONFIRMED_SENT") &&
            (!onlyMine || it.customerNo in scopedCustomerNos)
    }
    val latest = state.snapshots.firstOrNull()
    val scopeLabel = when (dashboardScope) {
        "saved" -> "My contacts"
        "selected" -> "${selectedNos.size} selected"
        else -> "All customers"
    }
    val todayStart = java.util.Calendar.getInstance().apply { set(java.util.Calendar.HOUR_OF_DAY,0); set(java.util.Calendar.MINUTE,0); set(java.util.Calendar.SECOND,0); set(java.util.Calendar.MILLISECOND,0)}.timeInMillis
    val tomorrowStart = todayStart + 24L * 60L * 60L * 1000L
    val scopedPromises = state.promises.filter { !onlyMine || it.customerNo in scopedCustomerNos }
    val promisesDueToday = scopedPromises.filter { it.status == "OPEN" && it.dueDate in todayStart until tomorrowStart }
    val promisesOverdue = scopedPromises.filter { it.status == "OPEN" && it.dueDate < todayStart }

    if (showPicker) {
        val matching = state.reportRows
            .filter { row -> matchesQuery(pickerSearch, row.customerName, row.customerNo, row.city, row.asmName) }
            .sortedWith(compareBy<CustomerRow> { it.customerName.trim().lowercase() }.thenBy { it.customerNo.lowercase() })
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Select contacts") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pickerSearch,
                        onValueChange = { pickerSearch = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Search name or code") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onSelectAll(matching.map { it.customerNo }) }) { Text("Select all shown") }
                        TextButton(onClick = onClearSelected) { Text("Clear all") }
                    }
                    HorizontalDivider()
                    Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                        if (matching.isEmpty()) {
                            Text("No matching contacts.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        matching.forEach { row ->
                            val checked = row.customerNo in selectedSet
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onToggleSelected(row.customerNo) }.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = { onToggleSelected(row.customerNo) })
                                Column(Modifier.weight(1f)) {
                                    Text(row.customerName, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        listOf(row.customerNo, row.city, row.asmName).filter { it.isNotBlank() }.joinToString(" • "),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(Formatters.inrPaise(row.totalOutstandingPaise), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { showPicker = false }) { Text("Done") } },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Close") } }
        )
    }

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dashboard view", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf(
                        "all" to "All customers",
                        "saved" to "My contacts ($savedCount)",
                        "selected" to "Selected (${selectedNos.size})"
                    ).forEach { (key, label) ->
                        val selected = dashboardScope == key
                        Surface(
                            onClick = { onScopeChange(key) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        ) {
                            Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (dashboardScope == "selected") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showPicker = true }) { Text("Choose contacts") }
                        if (selectedNos.isNotEmpty()) TextButton(onClick = onClearSelected) { Text("Clear") }
                    }
                    if (selectedNos.isEmpty()) {
                        Text("No contacts selected yet. Tap Choose contacts, or use My contacts to see only saved numbers.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("all" to "All due", "outstanding" to "Outstanding", "overdue" to "Overdue 31+", "above90" to "90+ urgent").forEach { (key, label) ->
                        val selected = balanceFilter == key
                        Surface(onClick = { onBalanceFilterChange(key) }, shape = RoundedCornerShape(10.dp), color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.45f), border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.secondary.copy(alpha=0.35f) else MaterialTheme.colorScheme.outline.copy(alpha=0.15f))) {
                            Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Saved views", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onSavePreset) { Text("Save view") }
                }
                if (presets.isEmpty()) {
                    Text("Save current filters for quick access.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                        presets.forEach { preset ->
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(preset.name, maxLines = 1, style = MaterialTheme.typography.labelMedium, modifier = Modifier.clickable { onApplyPreset(preset) }.padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp))
                                    IconButton(onClick = { onDeletePreset(preset.id) }, modifier = Modifier.size(30.dp)) {
                                        Icon(Icons.Default.Close, contentDescription = "Delete view", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                Text("Showing $scopeLabel • ${rows.size} of ${state.reportRows.size} customers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF087F5B), Color(0xFF42D6A4))),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                            Text("D", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Duesy Smart Collections", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("The Intelligent Ledger", style = MaterialTheme.typography.labelMedium, color = Color(0xFFD1FAE5))
                        }
                    }
                    Text(if (latest != null) "Latest report: ${latest.fileName ?: "Report"} • ${Formatters.dateTime(latest.importedAt)}" else "No report imported yet", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
                    Spacer(Modifier.height(4.dp))
                    Text("Current outstanding ($scopeLabel)", style = MaterialTheme.typography.labelMedium, color = Color(0xFFD1FAE5))
                    Text(Formatters.inrPaise(totalOutstanding), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    val collected = Formatters.inrPaise(paymentsTotal)
                    Text("Collected recorded: $collected", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BigStatTile("Total\nCustomers", rows.size.toString(), MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary, Modifier.weight(1f), onClick = onOpenCustomers)
            BigStatTile("Overdue\nCustomers", overdueCustomers.toString(), Color(0xFFE35D5D).copy(alpha=0.10f), Color(0xFFE35D5D), Modifier.weight(1f), onClick = { onBalanceFilterChange("overdue"); onOpenReminders() })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BigStatTile("Overdue\n31+ Amount", Formatters.inrPaise(totalOverdue), Color(0xFFE59A32).copy(alpha=0.10f), Color(0xFFD94848), Modifier.weight(1f), onClick = { onBalanceFilterChange("overdue"); onOpenReminders() })
            BigStatTile("Recorded\nPayments", Formatters.inrPaise(paymentsTotal), Color(0xFF4CAF7A).copy(alpha=0.12f), Color(0xFF16865D), Modifier.weight(1f), onClick = onOpenHistory)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BigStatTile("90+ Urgent\nCustomers", above90Customers.toString(), Color(0xFFD94848).copy(alpha=0.10f), Color(0xFFD94848), Modifier.weight(1f), onClick = { onBalanceFilterChange("above90"); onOpenReminders() })
            BigStatTile("Reminders\nToday", remindersToday.toString(), MaterialTheme.colorScheme.tertiaryContainer.copy(alpha=0.45f), Color(0xFFE59A32), Modifier.weight(1f), onClick = onOpenReminders)
        }
        if (promisesDueToday.isNotEmpty() || promisesOverdue.isNotEmpty()) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Promises due", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("${promisesOverdue.size} overdue • ${promisesDueToday.size} today", style = MaterialTheme.typography.labelSmall, color = if (promisesOverdue.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    (promisesOverdue + promisesDueToday).distinctBy { it.id }.take(5).forEach { p ->
                        val overdue = p.dueDate < todayStart
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(p.customerName, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                                Text(if (overdue) "Overdue • ${Formatters.dateOnly(p.dueDate)}" else "Due today • ${Formatters.dateOnly(p.dueDate)}", style = MaterialTheme.typography.bodySmall, color = if (overdue) MaterialTheme.colorScheme.error else Color(0xFFE59A32))
                            }
                            Text(Formatters.inrPaise(p.promisedAmountPaise), fontWeight = FontWeight.Bold)
                        }
                    }
                    TextButton(onClick = onOpenHistory) { Text("Open follow-ups") }
                }
            }
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Quick actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onUpload, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Icon(Icons.Default.UploadFile,null); Spacer(Modifier.width(6.dp)); Text("Import") }
                    OutlinedButton(onClick = onOpenCustomers, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Icon(Icons.Default.PersonAdd,null); Spacer(Modifier.width(6.dp)); Text("Add number") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onOpenReminders, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Icon(Icons.Default.NotificationsActive,null); Spacer(Modifier.width(6.dp)); Text("Reminders") }
                    OutlinedButton(onClick = onOpenHistory, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Icon(Icons.Default.History,null); Spacer(Modifier.width(6.dp)); Text("History") }
                }
                Text("Saved numbers: $savedCount • Snapshots: ${state.snapshots.size} • Payments: ${state.payments.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Aging snapshot ($scopeLabel)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val notDue = rows.sumOf { it.notDue0To30Paise }
                val d31_60 = rows.sumOf { it.due31To45Paise + it.due46To60Paise }
                val d61_90 = rows.sumOf { it.due61To90Paise }
                val d90 = rows.sumOf { it.dueAbove90Paise }
                AgingRow("0-30 (not due)", notDue, Color(0xFF16865D), onClick = { onBalanceFilterChange("outstanding"); onOpenReminders() })
                AgingRow("31-60 days", d31_60, Color(0xFFE59A32), onClick = { onBalanceFilterChange("overdue"); onOpenReminders() })
                AgingRow("61-90 days", d61_90, Color(0xFFB86A00), onClick = { onBalanceFilterChange("overdue"); onOpenReminders() })
                AgingRow("90+ days", d90, Color(0xFFD94848), onClick = { onBalanceFilterChange("above90"); onOpenReminders() })
                Text("Tip: tap summary cards above to open filtered lists.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (rows.isNotEmpty()) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Top overdue customers ($scopeLabel)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    val top = rows.filter { it.overdue31PlusPaise > 0 }.sortedByDescending { it.overdue31PlusPaise }.take(5)
                    if (top.isEmpty()) {
                        Text("No overdue customers in this view.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else top.forEach { r ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) { Text(r.customerName, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium); Text(r.customerNo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            Text(Formatters.inrPaise(r.overdue31PlusPaise), color = Color(0xFFD94848), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryScreen(state: UiState, onUpdatePromiseStatus: (Long, String) -> Unit) {
    var promiseFilter by rememberSaveable { mutableStateOf("open") } // open|overdue|all
    val now = System.currentTimeMillis()
    val todayStart = java.util.Calendar.getInstance().apply { set(java.util.Calendar.HOUR_OF_DAY,0); set(java.util.Calendar.MINUTE,0); set(java.util.Calendar.SECOND,0); set(java.util.Calendar.MILLISECOND,0)}.timeInMillis
    val tomorrowStart = todayStart + 24L * 60L * 60L * 1000L
    val promises = when (promiseFilter) {
        "overdue" -> state.promises.filter { it.status == "OPEN" && it.dueDate < now }
        "all" -> state.promises
        else -> state.promises.filter { it.status == "OPEN" }
    }
    val dueTodayCount = state.promises.count { it.status == "OPEN" && it.dueDate in todayStart until tomorrowStart }
    val overdueCount = state.promises.count { it.status == "OPEN" && it.dueDate < now }

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (state.snapshots.size >= 2) {
            val latest = state.snapshots[0]
            val prev = state.snapshots[1]
            val delta = latest.totalOutstandingPaise - prev.totalOutstandingPaise
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Latest report comparison", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Compared: ${prev.fileName ?: "Previous"} → ${latest.fileName ?: "Latest"}", style = MaterialTheme.typography.bodySmall)
                    Text("Previous: ${Formatters.inrPaise(prev.totalOutstandingPaise)}", style = MaterialTheme.typography.bodySmall)
                    Text("Current: ${Formatters.inrPaise(latest.totalOutstandingPaise)}", style = MaterialTheme.typography.bodySmall)
                    Text("Change: ${if (delta >= 0) "+" else "-"}${Formatters.inrPaise(kotlin.math.abs(delta))}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = if (delta > 0) Color(0xFFD94848) else Color(0xFF16865D))
                    Text("This compares imported report totals (not a payment record).", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Promise to pay / follow-ups", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("$overdueCount overdue • $dueTodayCount today", style = MaterialTheme.typography.labelSmall, color = if (overdueCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("open" to "Open", "overdue" to "Overdue", "all" to "All").forEach { (key, label) ->
                        val selected = promiseFilter == key
                        Surface(onClick = { promiseFilter = key }, shape = RoundedCornerShape(10.dp), color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.45f), border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary.copy(alpha=0.35f) else MaterialTheme.colorScheme.outline.copy(alpha=0.15f))) {
                            Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
                if (promises.isEmpty()) Text("No promises in this view.", style = MaterialTheme.typography.bodySmall)
                promises.take(15).forEach { p ->
                    val overdue = p.status == "OPEN" && p.dueDate < now
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.customerName, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                            Text("${Formatters.dateOnly(p.dueDate)} • ${p.status}${if (overdue) " • OVERDUE" else ""}", style = MaterialTheme.typography.bodySmall, color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Formatters.inrPaise(p.promisedAmountPaise), fontWeight = FontWeight.Bold)
                            if (p.status == "OPEN") {
                                Row {
                                    TextButton(onClick = { onUpdatePromiseStatus(p.id, "KEPT") }) { Text("Kept", style = MaterialTheme.typography.labelSmall) }
                                    TextButton(onClick = { onUpdatePromiseStatus(p.id, "BROKEN") }) { Text("Broken", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error) }
                                }
                            }
                        }
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Report snapshots", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (state.snapshots.isEmpty()) Text("No snapshots yet. Import an Excel report.", style = MaterialTheme.typography.bodySmall)
                state.snapshots.take(10).forEach { s ->
                    Column {
                        Text(s.fileName ?: "Report", fontWeight = FontWeight.Medium)
                        Text("${Formatters.dateTime(s.importedAt)} • ${s.rowCount} rows • ${Formatters.inrPaise(s.totalOutstandingPaise)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Recent payments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (state.payments.isEmpty()) Text("No payments recorded yet.", style = MaterialTheme.typography.bodySmall)
                state.payments.take(10).forEach { p ->
                    val reversed = p.reversedAt != null
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(p.customerName, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                            Text("${Formatters.dateTime(p.paidAt)} • ${p.method}${if (reversed) " • REVERSED" else ""}", style = MaterialTheme.typography.bodySmall, color = if (reversed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(Formatters.inrPaise(p.amountPaise), fontWeight = FontWeight.Bold, color = if (reversed) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF16865D))
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reminder activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (state.reminderEvents.isEmpty()) Text("No reminder activity yet.", style = MaterialTheme.typography.bodySmall)
                state.reminderEvents.take(10).forEach { e ->
                    Column {
                        Text("${e.customerName} • ${e.status}", fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${Formatters.dateTime(e.updatedAt)} • ${Formatters.inrPaise(e.amountPaise)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(state: UiState, onTheme: () -> Unit, onExport: () -> Unit, onExportFull: () -> Unit, onExportPaymentsCsv: () -> Unit, onExportOverdueCsv: () -> Unit, onImport: () -> Unit, onTemplate: () -> Unit, onCheckUpdate: () -> Unit, onAbout: () -> Unit, onInstructions: () -> Unit, onClearReport: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Duesy workspace", fontWeight = FontWeight.SemiBold)
                Text("Local-only data • v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Last report: ${Formatters.reportUploadedLabel(state.lastReportSavedAt)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        SettingsSection("Appearance")
        SettingsAction("Theme", "System default, Green, Blue, Dark, or High contrast", onTheme)
        SettingsSection("Backup & data")
        SettingsAction("Export full backup (recommended)", "Numbers, report snapshots, payments, reminders, promises, import history", onExportFull)
        SettingsAction("Restore backup", "Import a full backup or numbers-only JSON backup", onImport)
        SettingsAction("Export payments CSV", "Payment history export for records/accounting", onExportPaymentsCsv)
        SettingsAction("Export overdue report CSV", "Outstanding/overdue customers from latest report", onExportOverdueCsv)
        SettingsAction("Export numbers only", "Legacy JSON with saved customer numbers only", onExport)
        SettingsAction("Download Excel template", "Correct .xlsx format for import", onTemplate)
        SettingsAction("Clear loaded report", "Remove current report view. Saved numbers and history stay safe.", onClearReport)
        SettingsSection("App")
        SettingsAction("Check for update", "Current v${BuildConfig.VERSION_NAME}", onCheckUpdate)
        SettingsAction("Instructions", "How to import, save numbers, send reminders, record payments", onInstructions)
        SettingsAction("About / version", "Duesy info and privacy", onAbout)
        Text("Privacy: data stays on device. No server upload. WhatsApp opens only when you tap Send.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun SettingsSection(title: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun SettingsAction(title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentSheet(row: CustomerRow, onDismiss: () -> Unit, onSave: (Long, String, String?, String?, Long) -> Unit) {
    var amount by rememberSaveable { mutableStateOf("") }
    var method by rememberSaveable { mutableStateOf("Cash") }
    var reference by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    val methods = listOf("Cash", "UPI", "Bank transfer", "Cheque", "Card", "Other")
    val parsed = runCatching { if (amount.isBlank()) null else com.example.duewhatsapp.data.money.Paise.fromRupeesString(amount) }.getOrNull()
    val remaining = ((row.totalOutstandingPaise - (parsed?.value ?: 0L)).coerceAtLeast(0L))
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Record payment", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(row.customerName, fontWeight = FontWeight.SemiBold)
        Text("Outstanding: ${Formatters.inrPaise(row.totalOutstandingPaise)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        Text("Payment method", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            methods.forEach { option ->
                FilterChip(selected = method == option, onClick = { method = option }, label = { Text(option) })
            }
        }
        OutlinedTextField(value = reference, onValueChange = { reference = it }, label = { Text("Reference / UTR (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note (optional)") }, modifier = Modifier.fillMaxWidth())
        if (amount.isNotBlank() && parsed == null) Text("Enter a valid amount.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        if ((parsed?.value ?: 0L) > 0L) Text("Remaining after this payment: ${Formatters.inrPaise(remaining)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
            Button(onClick = { val p = parsed ?: return@Button; onSave(p.value, method.ifBlank { "Cash" }, reference.ifBlank { null }, note.ifBlank { null }, System.currentTimeMillis()) }, enabled = parsed != null && parsed.value > 0, modifier = Modifier.weight(1f)) { Text("Save payment") }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PromiseSheet(row: CustomerRow, onDismiss: () -> Unit, onSave: (Long, Long, String?) -> Unit) {
    var amount by rememberSaveable { mutableStateOf("") }
    var days by rememberSaveable { mutableStateOf("3") }
    var remark by rememberSaveable { mutableStateOf("") }
    val parsed = runCatching { if (amount.isBlank()) null else com.example.duewhatsapp.data.money.Paise.fromRupeesString(amount) }.getOrNull()
    val daysInt = days.toIntOrNull()
    val due = System.currentTimeMillis() + (daysInt ?: 0).coerceAtLeast(0) * 86_400_000L
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Promise / follow-up", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(row.customerName, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Promised amount (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = days, onValueChange = { days = it.filter { c -> c.isDigit() }.take(3) }, label = { Text("Due in days") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = remark, onValueChange = { remark = it }, label = { Text("Remark (optional)") }, modifier = Modifier.fillMaxWidth())
        if (amount.isNotBlank() && parsed == null) Text("Enter a valid amount.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        if (daysInt != null) Text("Due date: ${Formatters.dateOnly(due)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
            Button(onClick = { val p = parsed ?: return@Button; val d = daysInt ?: 0; onSave(p.value, System.currentTimeMillis() + d.coerceAtLeast(0) * 86_400_000L, remark.ifBlank { null }) }, enabled = parsed != null && parsed.value > 0 && daysInt != null, modifier = Modifier.weight(1f)) { Text("Save") }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun HeaderDropdown(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    includeNotMapped: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(
                selected.ifBlank { "Select" },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (includeNotMapped) {
                DropdownMenuItem(text = { Text("Not mapped") }, onClick = { expanded = false; onSelected("Not mapped") })
            }
            options.distinct().forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt.ifBlank { "(blank)" }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    onClick = { expanded = false; onSelected(opt) }
                )
            }
        }
    }
}

@Composable
private fun MappingRow(
    label: String,
    headers: List<String>,
    selectedIndex: Int?,
    onSelect: (Int?) -> Unit,
) {
    val selectedName = selectedIndex?.let { headers.getOrNull(it) } ?: "Not mapped"
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        HeaderDropdown(
            options = headers,
            selected = selectedName,
            includeNotMapped = true,
            onSelected = { name ->
                onSelect(if (name == "Not mapped") null else headers.indexOfFirst { it == name }.takeIf { it >= 0 })
            },
            modifier = Modifier.weight(1.4f)
        )
    }
}

@Composable
private fun MappingEditor(
    mapping: ExcelColumnMapping,
    headers: List<String>,
    onMappingChange: (ExcelColumnMapping) -> Unit,
    onRedetect: () -> Unit,
) {
    MappingRow("Customer no", headers, mapping.customerNo) { onMappingChange(mapping.copy(customerNo = it)) }
    MappingRow("Customer name", headers, mapping.customerName) { onMappingChange(mapping.copy(customerName = it)) }
    MappingRow("ASM", headers, mapping.asm) { onMappingChange(mapping.copy(asm = it)) }
    MappingRow("City", headers, mapping.city) { onMappingChange(mapping.copy(city = it)) }
    MappingRow("Due 0-15", headers, mapping.due0To15) { onMappingChange(mapping.copy(due0To15 = it)) }
    MappingRow("Due 16-30", headers, mapping.due16To30) { onMappingChange(mapping.copy(due16To30 = it)) }
    MappingRow("Due 31-45", headers, mapping.due31To45) { onMappingChange(mapping.copy(due31To45 = it)) }
    MappingRow("Due 46-60", headers, mapping.due46To60) { onMappingChange(mapping.copy(due46To60 = it)) }
    MappingRow("Due 61-90", headers, mapping.due61To90) { onMappingChange(mapping.copy(due61To90 = it)) }
    MappingRow("Due 90+", headers, mapping.dueAbove90) { onMappingChange(mapping.copy(dueAbove90 = it)) }
    MappingRow("Total outstanding", headers, mapping.totalOutstanding) { onMappingChange(mapping.copy(totalOutstanding = it)) }
    TextButton(onClick = onRedetect) { Text("Re-detect columns automatically") }
}
