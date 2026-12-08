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
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import com.example.duewhatsapp.data.db.SavedCustomer
import com.example.duewhatsapp.data.model.CustomerRow
import com.example.duewhatsapp.ui.theme.DueWhatsAppTheme
import com.example.duewhatsapp.ui.theme.AppThemeMode
import com.example.duewhatsapp.util.AppPrefs
import com.example.duewhatsapp.util.Formatters
import com.example.duewhatsapp.util.MessageBuilder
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
    var reminderFilter by rememberSaveable { mutableStateOf(appPrefs.reminderFilter) }
    var sentFilter by rememberSaveable { mutableStateOf(appPrefs.sentFilter) } // all|sent|not_sent
    var reminderSearch by rememberSaveable { mutableStateOf("") }
    var showAbout by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var pendingImportCount by remember { mutableStateOf<Int?>(null) }
    var showSendLog by remember { mutableStateOf(false) }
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
    val reportKey = remember(state.lastReportName, state.lastReportSavedAt, state.reportRows.size) {
        "${state.lastReportName ?: "no"}_${state.lastReportSavedAt ?: 0}_${state.reportRows.size}"
    }
    var hiddenNos by remember(reportKey) { mutableStateOf(appPrefs.getHiddenForReport(reportKey)) }
    fun setHidden(updated: Set<String>) { hiddenNos = updated; appPrefs.setHiddenForReport(reportKey, updated) }



    val cities = remember(state.reportRows) { listOf("All Cities") + state.reportRows.map { it.city.trim() }.filter { it.isNotBlank() }.distinct().sorted() }
    val asms = remember(state.reportRows) { listOf("All ASMs") + state.reportRows.map { it.asmName.trim() }.filter { it.isNotBlank() }.distinct().sorted() }

    fun matchesFilters(row: CustomerRow): Boolean {
        val q = state.searchQuery.trim().lowercase()
        val qOk = q.isBlank() || row.customerNo.lowercase().contains(q) || row.customerName.lowercase().contains(q)
        val cityOk = state.cityFilter == "All Cities" || row.city == state.cityFilter
        val asmOk = state.asmFilter == "All ASMs" || row.asmName == state.asmFilter
        return qOk && cityOk && asmOk
    }

    val filteredAll = remember(state.reportRows, state.searchQuery, state.cityFilter, state.asmFilter, state.savedCustomers) {
        val allowed = setOf("99230090", "99330011")
        state.reportRows
            .filter { it.customerNo.trim() in allowed }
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
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    if (appPrefs.numbersSavedSinceBackup >= 5 && (System.currentTimeMillis() - appPrefs.lastBackupAt) > 3L * 24 * 60 * 60 * 1000) showBackupReminder = true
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
                if (appPrefs.numbersSavedSinceBackup >= 5 && (System.currentTimeMillis() - appPrefs.lastBackupAt) > 3L * 24 * 60 * 60 * 1000) showBackupReminder = true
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
    val pendingSendItem = pendingSend
    val detailItem = selectedDetail
    if (detailItem != null) {
        val r = detailItem.row
        AlertDialog(
            onDismissRequest = { selectedDetail = null },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = { Text(r.customerName, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Code: ${r.customerNo}", style = MaterialTheme.typography.bodySmall)
                    Text("City: ${r.city.ifBlank { "-" }}  •  ASM: ${r.asmName.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    InfoLine("0-15", Formatters.inr(r.due0To15))
                    InfoLine("16-30", Formatters.inr(r.due16To30))
                    InfoLine("31-45", Formatters.inr(r.due31To45))
                    InfoLine("46-60", Formatters.inr(r.due46To60))
                    InfoLine("61-90", Formatters.inr(r.due61To90))
                    InfoLine("Above 90", Formatters.inr(r.dueAbove90), valueColor = if (r.dueAbove90>0) Color(0xFFC93D39) else MaterialTheme.colorScheme.onSurface)
                    HorizontalDivider()
                    InfoLine("0-30 (Not due)", Formatters.inr(r.notDue0To30), valueColor = Color(0xFF1F8F5F))
                    InfoLine("Overdue 31+", Formatters.inr(r.overdue31Plus), valueColor = Color(0xFFD9534F))
                    InfoLine("Total Outstanding", Formatters.inr(r.totalOutstanding), valueColor = Color(0xFF2F6FDB))
                    HorizontalDivider()
                    Text("Payment details", fontWeight = FontWeight.SemiBold)
                    Text("A/C: ${r.virtualAccountNo.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    Text("IFSC: ${r.bankIfsc.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Beneficiary: ${r.beneficiaryName.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Bank: ${r.bankName.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    val p = detailItem.phoneNumber
                    if (!p.isNullOrBlank()) Text("Mobile: ${Formatters.displayPhone(p)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                val p = detailItem.phoneNumber
                if (!p.isNullOrBlank()) TextButton(onClick = { selectedDetail = null; pendingSend = detailItem }) { Text("Send WhatsApp") } else TextButton(onClick = { selectedDetail = null }) { Text("Close") }
            },
            dismissButton = {
                val p = detailItem.phoneNumber
                if (!p.isNullOrBlank()) TextButton(onClick = { dialNumber(context, p) }) { Text("Call") } else {}
            }
        )
    }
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
                        val opened = sendWhatsApp(context, phone, msg)
                        if (opened) {
                            vm.markSent(pendingSendItem.customerNo)
                            appPrefs.numbersSavedSinceBackup = appPrefs.numbersSavedSinceBackup // no-op
                            Toast.makeText(context, "WhatsApp opened. Marked as sent (24h).", Toast.LENGTH_SHORT).show()
                        }
                    }
                    pendingSend = null
                }) { Text("Open WhatsApp") }
            },
            dismissButton = { TextButton(onClick = { pendingSend = null }) { Text("Cancel") } }
        )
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
                        Toast.makeText(context, "Allow app installs for Due Reminders, then try again.", Toast.LENGTH_LONG).show()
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

    var menuExpanded by remember { mutableStateOf(false) }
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
            confirmButton = { Button(onClick = { showBackupReminder = false; exportBackupNow("due_whatsapp_backup_${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}.json") }) { Text("Backup now") } },
            dismissButton = { TextButton(onClick = { showBackupReminder = false }) { Text("Later") } }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            icon = { Icon(Icons.Default.Palette, contentDescription = null) },
            title = { Text("Theme", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppThemeMode.entries.forEach { mode ->
                        val selected = mode == themeMode
                        TextButton(onClick = { onThemeChange(mode); showThemeDialog = false }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (selected) "✓ ${mode.label}" else mode.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showThemeDialog = false }) { Text("Close") } }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = { Text("About", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Due Reminders v${BuildConfig.VERSION_NAME}")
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

    if (showSendLog) {
        val sent = state.savedCustomers.filter { (it.lastSentTimestamp ?: 0L) > 0L }.sortedByDescending { it.lastSentTimestamp }
        AlertDialog(
            onDismissRequest = { showSendLog = false },
            icon = { Icon(Icons.Default.History, contentDescription = null) },
            title = { Text("Send log (local)", fontWeight = FontWeight.Bold) },
            text = {
                if (sent.isEmpty()) Text("No WhatsApp open/send actions recorded yet.")
                else LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sent, key = { "log_${it.customerNo}" }) { c ->
                        Column {
                            Text(c.customerName, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${c.customerNo} • ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(c.lastSentTimestamp ?: 0L))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSendLog = false }) { Text("Close") } },
            dismissButton = {}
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
                    Text("2. Upload the .xlsx file in Reminders tab (or Share/Open Excel to this app).")
                    Text("3. Go to Add Numbers tab and save mobile numbers once.")
                    Text("4. In Reminders tab, pick list (Total/Overdue/90+/0-30), then send WhatsApp reminder.")
                    Text("5. Use Backup Numbers / Import Backup from menu. Use Clear Report if you loaded wrong file.")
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
            TopAppBar(
                title = {
                    Column {
                        Text("Payment Reminder", fontWeight = FontWeight.Bold)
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
                        listOf(Color(0xFF169B76), Color(0xFF2F7FD8))
                    )
                ),
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(text = { Text("Auto Update") }, leadingIcon = { Icon(Icons.Default.SystemUpdate, null) }, onClick = { menuExpanded = false; checkUpdates(manual = true) })
                            DropdownMenuItem(text = { Text("Backup Numbers") }, leadingIcon = { Icon(Icons.Default.FileDownload, null) }, onClick = { menuExpanded = false; exportBackupNow("due_whatsapp_backup_${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}.json") })
                            DropdownMenuItem(text = { Text("Import Backup") }, leadingIcon = { Icon(Icons.Default.Restore, null) }, onClick = { menuExpanded = false; importBackupLauncher.launch(arrayOf("application/json", "text/*", "*/*")) })
                            DropdownMenuItem(text = { Text("Download Excel Template") }, leadingIcon = { Icon(Icons.Default.Description, null) }, onClick = { menuExpanded = false; downloadTemplateLauncher.launch("DueReminders_Excel_Template.xlsx") })
                            DropdownMenuItem(text = { Text("Clear Loaded Report") }, leadingIcon = { Icon(Icons.Default.DeleteSweep, null) }, onClick = { menuExpanded = false; showClearReportConfirm = true })
                            DropdownMenuItem(text = { Text("Send Log") }, leadingIcon = { Icon(Icons.Default.History, null) }, onClick = { menuExpanded = false; showSendLog = true })
                            DropdownMenuItem(text = { Text("Theme") }, leadingIcon = { Icon(Icons.Default.Palette, null) }, onClick = { menuExpanded = false; showThemeDialog = true })
                            DropdownMenuItem(text = { Text("Instructions") }, leadingIcon = { Icon(Icons.Default.Info, null) }, onClick = { menuExpanded = false; showInstructions = true })
                            DropdownMenuItem(text = { Text("About / Version") }, leadingIcon = { Icon(Icons.Default.Info, null) }, onClick = { menuExpanded = false; showAbout = true })
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            Surface(color = Color.White.copy(alpha = 0.96f), shadowElevation = 10.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { vm.onTabChange(0) },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.selectedTab == 0) Color(0xFF1E8E72) else Color(0xFFEAF2EF),
                            contentColor = if (state.selectedTab == 0) Color.White else Color(0xFF20312C)
                        )
                    ) { Text("Reminders", fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = { vm.onTabChange(1) },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.selectedTab == 1) Color(0xFF2F7FD8) else Color(0xFFEAF2EF),
                            contentColor = if (state.selectedTab == 1) Color.White else Color(0xFF20312C)
                        )
                    ) { Text("Add Numbers", fontWeight = FontWeight.Bold) }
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
                            Color(0xFFEAF8F2),
                            Color(0xFFF6FAFF),
                            Color(0xFFF8FAF9)
                        )
                    )
                )
        ) {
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

            if (state.selectedTab == 0) {
                val activeReminderItems = reminderItems.filter { !hiddenNos.contains(it.customerNo) }
                val baseByPeriod = when (reminderFilter) {
                    "above_90" -> activeReminderItems.filter { it.row.hasAbove90() }
                    "not_due_0_30" -> activeReminderItems.filter { it.row.notDue0To30 > 0.0 && !it.row.hasOverdue() }
                    "overdue_31_plus" -> activeReminderItems.filter { it.row.hasOverdue() }
                    else -> activeReminderItems
                }
                val filteredReminders = baseByPeriod.filter { item ->
                    val q = reminderSearch.trim().lowercase()
                    val qOk = q.isBlank() || item.row.customerName.lowercase().contains(q) || item.row.customerNo.lowercase().contains(q)
                    val sent = Formatters.isSentToday(item.saved?.lastSentTimestamp)
                    val sentOk = when (sentFilter) {
                        "sent" -> sent
                        "not_sent" -> !sent
                        else -> true
                    }
                    qOk && sentOk
                }
                val selectedTotalNotDue = filteredReminders.sumOf { it.row.notDue0To30 }
                val selectedTotalOverdue = filteredReminders.sumOf { it.row.overdue31Plus }
                val selectedTotalOutstanding = filteredReminders.sumOf { it.row.totalOutstanding }
                val selectedSentToday = filteredReminders.count { Formatters.isSentToday(it.saved?.lastSentTimestamp) }
                val countTotal = activeReminderItems.size
                val countOverdue = activeReminderItems.count { it.row.hasOverdue() }
                val countAbove90 = activeReminderItems.count { it.row.hasAbove90() }
                val countNotDue = activeReminderItems.count { it.row.notDue0To30 > 0.0 && !it.row.hasOverdue() }

                item {
                    SummaryTiles(
                        totalNotDue = selectedTotalNotDue,
                        totalOverdue = selectedTotalOverdue,
                        totalOutstanding = selectedTotalOutstanding,
                        sentToday = selectedSentToday,
                        totalCustomers = filteredReminders.size
                    )
                }
                item {
                    Column {
                        Button(
                            onClick = { excelPicker.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel", "*/*")) },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (state.reportRows.isEmpty()) "Upload Excel" else "Upload New Excel")
                        }
                        if (state.reportRows.isEmpty()) {
                            Text(
                                "Use the same format as template. Wrong format? Download template from menu.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }
                }
                item {
                    var expanded by remember { mutableStateOf(false) }
                    var sentExpanded by remember { mutableStateOf(false) }
                    val options = listOf(
                        "total" to "Total Outstanding (All days) ($countTotal)",
                        "overdue_31_plus" to "Overdue (31+ days) ($countOverdue)",
                        "above_90" to "Above 90 days (Urgent) ($countAbove90)",
                        "not_due_0_30" to "0-30 days (Not due yet) ($countNotDue)"
                    )
                    val selectedLabel = options.firstOrNull { it.first == reminderFilter }?.second ?: options.first().second
                    val sentOptions = listOf("all" to "All", "not_sent" to "Not sent (24h)", "sent" to "Sent (24h)")
                    val sentLabel = sentOptions.firstOrNull { it.first == sentFilter }?.second ?: "All"
                    Column {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Select reminder list", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                OutlinedTextField(
                                    value = reminderSearch,
                                    onValueChange = { reminderSearch = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    label = { Text("Search customer name / code") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (reminderSearch.isNotBlank()) {
                                            IconButton(onClick = { reminderSearch = "" }) { Icon(Icons.Default.Clear, contentDescription = "Clear") }
                                        }
                                    }
                                )
                                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                                    OutlinedTextField(
                                        value = selectedLabel,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Due period") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                        options.forEach { (key, label) ->
                                            DropdownMenuItem(text = { Text(label) }, onClick = { reminderFilter = key; appPrefs.reminderFilter = key; expanded = false })
                                        }
                                    }
                                }
                                ExposedDropdownMenuBox(expanded = sentExpanded, onExpandedChange = { sentExpanded = !sentExpanded }) {
                                    OutlinedTextField(
                                        value = sentLabel,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Sent status") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sentExpanded) },
                                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    DropdownMenu(expanded = sentExpanded, onDismissRequest = { sentExpanded = false }) {
                                        sentOptions.forEach { (key, label) ->
                                            DropdownMenuItem(text = { Text(label) }, onClick = { sentFilter = key; appPrefs.sentFilter = key; sentExpanded = false })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!state.reportRows.isNotEmpty()) {
                    item { 
                        EmptyState("Upload today's Excel report first.\nThen add numbers in Add Numbers page.")
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.Center) {
                            TextButton(onClick = { downloadTemplateLauncher.launch("DueReminders_Excel_Template.xlsx") }) { Text("Download Excel Template") }
                        }
                    }
                } else if (reminderItems.isEmpty()) {
                    item { EmptyState("No saved mobile numbers found for this report.\nGo to Add Numbers page and add numbers.") }
                } else if (filteredReminders.isEmpty()) {
                    item {
                        EmptyState("No customers in this list.")
                        if (reminderSearch.isNotBlank()) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.Center) {
                                TextButton(onClick = { reminderSearch = "" }) { Text("Clear search") }
                            }
                        }
                    }
                } else {
                    items(filteredReminders, key = { "due_${reminderFilter}_${sentFilter}_${it.customerNo}" }) { item ->
                        DueCustomerCard(
                            item = item,
                            onSend = {
                                val phone = item.phoneNumber
                                if (phone.isNullOrBlank()) Toast.makeText(context, "Mobile number not saved. Add number in Add Numbers page.", Toast.LENGTH_SHORT).show()
                                else pendingSend = item
                            },
                            onHide = { setHidden(hiddenNos + item.customerNo); Toast.makeText(context, "Hidden for this report", Toast.LENGTH_SHORT).show() },
                            onDetails = { selectedDetail = item }
                        )
                    }
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Saved numbers (quick access)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Only selected customers are shown here for quick number add/edit.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (!state.reportRows.isNotEmpty()) {
                    item { EmptyState("Upload Excel report first from Reminders tab.\nThen add customer mobile numbers here.") }
                } else if (filteredAll.isEmpty()) {
                    item { EmptyState("Selected customers not found in this report.") }
                } else {
                    items(filteredAll, key = { "all_${it.customerNo}_${it.customerName}" }) { row ->
                        val saved = savedByNo[row.customerNo]
                        AllCustomerCard(
                            row = row,
                            saved = saved,
                            onPickContact = {
                        pendingPickRow = row
                        runCatching { contactPicker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)) }
                            .onFailure { Toast.makeText(context, "Could not open contacts.", Toast.LENGTH_SHORT).show() }
                    },
                            onManualPhone = { vm.openManualPhone(row) },
                            onRemove = { pendingDelete = row },
                            onCall = { saved?.phoneNumber?.let { dialNumber(context, it) } },
                            onSend = {
                                val phone = saved?.phoneNumber
                                if (phone.isNullOrBlank()) Toast.makeText(context, "Add mobile number first.", Toast.LENGTH_SHORT).show()
                                else pendingSend = DueCustomer(row = row, saved = saved)
                            },
                            onCopyPhone = { saved?.phoneNumber?.let { clipboard.setText(AnnotatedString(Formatters.displayPhone(it))); Toast.makeText(context, "Number copied", Toast.LENGTH_SHORT).show() } }
                        )
                    }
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
        if (canScroll) {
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
                    .align(Alignment.CenterEnd)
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
                                    Color(0xFFD7E8E2).copy(alpha = 0.85f),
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
                                    Color(0xFF2F7FD8).copy(alpha = 0.90f)
                                )
                            ),
                            RoundedCornerShape(8.dp)
                        )
                        .pointerInput(maxThumbOffset) {
                            detectVerticalDragGestures { change, dragAmount ->
                                change.consume()
                                if (maxThumbOffset <= 1f) return@detectVerticalDragGestures
                                val ratio = scrollableContentPx / maxThumbOffset
                                listState.dispatchRawDelta(dragAmount * ratio)
                            }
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
private fun SummaryTiles(
    totalNotDue: Double,
    totalOverdue: Double,
    totalOutstanding: Double,
    sentToday: Int,
    totalCustomers: Int,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BigStatTile("0–30 Days\nNot due yet", Formatters.inr(totalNotDue), Color(0xFF4CAF7A).copy(alpha=0.12f), Color(0xFF4CAF7A), Modifier.weight(1f))
            BigStatTile("31+ Days\nOverdue", Formatters.inr(totalOverdue), Color(0xFFE35D5D).copy(alpha=0.10f), Color(0xFFE35D5D), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            BigStatTile("Total\nOutstanding", Formatters.inr(totalOutstanding), Color(0xFF4F8BFF).copy(alpha=0.10f), Color(0xFF4F8BFF), Modifier.weight(1f))
            BigStatTile("Sent Today", "$sentToday / $totalCustomers", MaterialTheme.colorScheme.tertiaryContainer.copy(alpha=0.45f), Color(0xFFE0A04A), Modifier.weight(1f))
        }
    }
}

@Composable
private fun BigStatTile(title: String, value: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, fg.copy(alpha = 0.18f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = fg, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
private fun DueCustomerCard(item: DueCustomer, onSend: () -> Unit, onHide: () -> Unit = {}, onDetails: () -> Unit = {}) {
    val row = item.row
    val saved = item.saved
    val hasPhone = !saved?.phoneNumber.isNullOrBlank()
    val sentToday = Formatters.isSentToday(saved?.lastSentTimestamp)
    val urgent = row.hasAbove90()
    val primaryLabel = when {
        row.hasAbove90() -> "Above 90 Due"
        row.hasOverdue() -> "Overdue 31+ Due"
        row.notDue0To30 > 0.0 -> "0–30 Due"
        else -> "Total Outstanding"
    }
    val primaryAmount = when {
        row.hasAbove90() -> row.dueAbove90
        row.hasOverdue() -> row.overdue31Plus
        row.notDue0To30 > 0.0 -> row.notDue0To30
        else -> row.totalOutstanding
    }
    val primaryColor = when {
        row.hasAbove90() || row.hasOverdue() -> Color(0xFFC93D39)
        row.notDue0To30 > 0.0 -> Color(0xFF1F8F5F)
        else -> Color(0xFF2F6FDB)
    }
    val cardTint = when {
        urgent -> Color(0xFFE45A5A)
        sentToday -> Color(0xFF43B97A)
        row.hasOverdue() -> Color(0xFFE07A3A)
        row.notDue0To30 > 0.0 -> Color(0xFF2E8BCF)
        else -> Color(0xFF2F6FDB)
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp).animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardTint.copy(alpha = 0.07f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, cardTint.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(row.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        CodeBadge(row.customerNo)
                        if (urgent) SmallPill("URGENT 90+", Color(0xFFD9534F).copy(alpha=0.12f), Color(0xFFC93D39))
                        if (sentToday) SmallPill("SENT", Color(0xFF2E8B57).copy(alpha=0.14f), Color(0xFF1F7A4A), Icons.Default.CheckCircle)
                        if (!row.hasOverdue() && row.notDue0To30 > 0.0) SmallPill("0-30 DUE", Color(0xFF2E8BCF).copy(alpha=0.10f), Color(0xFF246FA6))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("${row.city.ifBlank { "-" }} • ${row.asmName.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val sentAt = saved?.lastSentTimestamp
                    if (sentAt != null && sentAt > 0L) {
                        val ago = Formatters.timeAgo(sentAt)
                        Text(if (sentToday) "Last sent: $ago" else "Last sent: ${SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(sentAt))}", style = MaterialTheme.typography.labelSmall, color = if (sentToday) Color(0xFF1F7A4A) else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Surface(color = Color.White.copy(alpha = 0.72f), shape = RoundedCornerShape(10.dp), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha=0.35f))) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(primaryLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Text(Formatters.inr(primaryAmount), style = MaterialTheme.typography.titleMedium, color = primaryColor, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AmountMini("0–30", row.notDue0To30, Modifier.weight(1f), Color(0xFF1F8F5F))
                        AmountMini("31–90+", row.overdue31Plus, Modifier.weight(1f), Color(0xFFD9534F))
                        AmountMini("Total", row.totalOutstanding, Modifier.weight(1f), Color(0xFF2F6FDB))
                    }
                    if (row.dueAbove90 > 0) {
                        Spacer(Modifier.height(2.dp))
                        Text("Above 90: ${Formatters.inr(row.dueAbove90)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFC93D39), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            if (hasPhone) {
                Text("Mobile: ${Formatters.displayPhone(saved!!.phoneNumber)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onSend,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F8F4E), contentColor = Color.White)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send WhatsApp Message", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onDetails, modifier = Modifier.weight(1f)) { Text("Details") }
                    TextButton(onClick = onHide, modifier = Modifier.weight(1f)) { Icon(Icons.Default.VisibilityOff, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Hide/Paid") }
                }
            } else {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha=0.45f), shape = RoundedCornerShape(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("No mobile number saved. Add number in Add Numbers page.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun AmountMini(label: String, value: Double, modifier: Modifier = Modifier, color: Color) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        Text(Formatters.inr(value), style = MaterialTheme.typography.titleSmall, color = if (value > 0) color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.8f), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp).animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha=0.25f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(row.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        CodeBadge(row.customerNo)
                        if (saved != null) SmallPill("SAVED", Color(0xFF4CAF7A).copy(alpha=0.12f), Color(0xFF2E8B57), Icons.Default.CheckCircle)
                    }
                }
            }

            if (saved?.phoneNumber != null) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.35f), shape = RoundedCornerShape(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(Formatters.displayPhone(saved.phoneNumber), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        IconButton(onClick = onCopyPhone, modifier = Modifier.size(34.dp)) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp)) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onCall, modifier = Modifier.weight(1f).height(40.dp), shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Call") }
                    OutlinedButton(onClick = onPickContact, modifier = Modifier.weight(1f).height(40.dp), shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Change Contact") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onManualPhone, modifier = Modifier.weight(1f).height(40.dp), shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Edit Number") }
                    TextButton(onClick = onRemove, modifier = Modifier.weight(1f).height(40.dp)) { Text("Remove", color = MaterialTheme.colorScheme.error) }
                }
            } else {
                Button(onClick = onPickContact, modifier = Modifier.fillMaxWidth().height(44.dp), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add Number (Pick Contact)")
                }
                OutlinedButton(onClick = onManualPhone, modifier = Modifier.fillMaxWidth().height(42.dp), shape = RoundedCornerShape(12.dp)) {
                    Text("Type Number Manually")
                }
            }
        }
    }
}
