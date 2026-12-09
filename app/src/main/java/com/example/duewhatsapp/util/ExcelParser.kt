package com.example.duewhatsapp.util

import android.content.Context
import android.net.Uri
import com.example.duewhatsapp.data.model.CustomerRow
import com.example.duewhatsapp.data.money.Paise
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.File
import java.io.FileOutputStream
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

data class ExcelImportIssue(val rowNumber: Int, val message: String, val blocking: Boolean = false)

/**
 * Column indices (0-based) that map report columns to app fields.
 * Null means "not present / not mapped".
 */
data class ExcelColumnMapping(
    val asm: Int? = null,
    val customerNo: Int? = null,
    val customerName: Int? = null,
    val city: Int? = null,
    val due0To15: Int? = null,
    val due16To30: Int? = null,
    val due31To45: Int? = null,
    val due46To60: Int? = null,
    val due61To90: Int? = null,
    val dueAbove90: Int? = null,
    val totalOutstanding: Int? = null,
    val virtualAccountNo: Int? = null,
    val bankIfsc: Int? = null,
    val beneficiaryName: Int? = null,
    val bankName: Int? = null,
) {
    fun hasIdentity(): Boolean = customerNo != null && customerName != null
    fun hasAgingBuckets(): Boolean =
        due0To15 != null || due16To30 != null || due31To45 != null ||
            due46To60 != null || due61To90 != null || dueAbove90 != null

    /** Human-readable summary for the import dialog. */
    fun summary(headers: List<String>): String {
        fun name(idx: Int?): String = idx?.let { headers.getOrNull(it) }?.takeIf { it.isNotBlank() } ?: "—"
        return buildString {
            appendLine("Customer no: ${name(customerNo)}")
            appendLine("Customer name: ${name(customerName)}")
            appendLine("ASM: ${name(asm)}    City: ${name(city)}")
            appendLine("0-15: ${name(due0To15)}    16-30: ${name(due16To30)}")
            appendLine("31-45: ${name(due31To45)}   46-60: ${name(due46To60)}")
            appendLine("61-90: ${name(due61To90)}   90+: ${name(dueAbove90)}")
            append("Total: ${name(totalOutstanding)}")
        }
    }
}

data class ExcelSheetInfo(
    val index: Int,
    val name: String,
    val headerRowIndex: Int,
    val headers: List<String>,
    val dataRowCount: Int,
    val detectedMapping: ExcelColumnMapping,
)

data class ExcelWorkbookInfo(
    val fileName: String?,
    val sheets: List<ExcelSheetInfo>,
)

data class ExcelImportPreview(
    val fileName: String?,
    val sheetName: String,
    val sheetIndex: Int = 0,
    val headerRowIndex: Int = 0,
    val headers: List<String> = emptyList(),
    val mapping: ExcelColumnMapping = ExcelColumnMapping(),
    val sheets: List<ExcelSheetInfo> = emptyList(),
    val rows: List<CustomerRow>,
    val issues: List<ExcelImportIssue>,
    val totalRowsRead: Int,
    val duplicateCustomerNos: Int,
)

object ExcelParser {
    private const val HEADER_SCAN_LIMIT = 30

    /** Legacy fixed-position template: header on row 0, data from row 1. */
    private val LEGACY_MAPPING = ExcelColumnMapping(
        asm = 1,
        customerNo = 2,
        customerName = 3,
        city = 4,
        due0To15 = 5,
        due16To30 = 6,
        due31To45 = 7,
        due46To60 = 8,
        due61To90 = 9,
        dueAbove90 = 10,
        virtualAccountNo = 17,
        bankIfsc = 18,
        beneficiaryName = 19,
        bankName = 20,
    )

    fun parseFromUri(context: Context, uri: Uri): List<CustomerRow> = parsePreviewFromUri(context, uri).rows

    /** Inspect workbook sheets/mappings without parsing every data row. */
    fun inspectFromUri(context: Context, uri: Uri, fallbackName: String?): ExcelWorkbookInfo {
        val tempFile = copyToTemp(context, uri)
        return try {
            val formatter = DataFormatter()
            tempFile.inputStream().use { input ->
                WorkbookFactory.create(input).use { workbook ->
                    val sheets = (0 until workbook.numberOfSheets).map { idx ->
                        val sheet = workbook.getSheetAt(idx)
                        val header = detectHeader(sheet, formatter)
                        val headerRow = header?.first ?: 0
                        val headers = header?.second ?: legacyHeaders()
                        val mapping = if (header != null) autoMap(headers) else LEGACY_MAPPING
                        val dataRows = (sheet.lastRowNum - headerRow).coerceAtLeast(0)
                        ExcelSheetInfo(
                            index = idx,
                            name = sheet.sheetName ?: "Sheet ${idx + 1}",
                            headerRowIndex = headerRow,
                            headers = headers,
                            dataRowCount = dataRows,
                            detectedMapping = mapping,
                        )
                    }
                    ExcelWorkbookInfo(fileName = fallbackName, sheets = sheets)
                }
            }
        } finally {
            runCatching { if (tempFile.exists()) tempFile.delete() }
            cleanupOldTempFiles(context)
        }
    }

    /**
     * Parse a sheet to a preview. When [mapping] is null the parser auto-detects
     * the header row and column mapping. When provided (user manual mapping), it is
     * used as-is with [headerRowIndex].
     */
    fun parsePreviewFromUri(
        context: Context,
        uri: Uri,
        sheetIndex: Int = 0,
        mapping: ExcelColumnMapping? = null,
        headerRowIndex: Int = 0,
        fallbackName: String? = null,
        workbookInfo: ExcelWorkbookInfo? = null,
    ): ExcelImportPreview {
        val tempFile = copyToTemp(context, uri)
        return try {
            parseFile(tempFile, fallbackName ?: uri.lastPathSegment, sheetIndex, mapping, headerRowIndex, workbookInfo)
        } finally {
            runCatching { if (tempFile.exists()) tempFile.delete() }
            cleanupOldTempFiles(context)
        }
    }

    private fun copyToTemp(context: Context, uri: Uri): File {
        cleanupOldTempFiles(context)
        val tempFile = File(context.cacheDir, "report_import_${System.currentTimeMillis()}.xlsx")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { out -> input.copyTo(out) }
        } ?: error("Unable to open the selected file.")
        return tempFile
    }

    fun cleanupOldTempFiles(context: Context) {
        context.cacheDir.listFiles()?.forEach { f ->
            if (f.isFile && f.name.startsWith("report_import_") && f.name.endsWith(".xlsx")) {
                runCatching { f.delete() }
            }
        }
    }

    private fun parseFile(
        file: File,
        fallbackName: String?,
        requestedSheetIndex: Int,
        providedMapping: ExcelColumnMapping?,
        providedHeaderRow: Int,
        workbookInfo: ExcelWorkbookInfo?,
    ): ExcelImportPreview {
        val formatter = DataFormatter()
        file.inputStream().use { input ->
            WorkbookFactory.create(input).use { workbook ->
                if (workbook.numberOfSheets == 0) error("Workbook has no sheets.")
                val sheetIndex = requestedSheetIndex.coerceIn(0, workbook.numberOfSheets - 1)
                val sheet = workbook.getSheetAt(sheetIndex)

                val detected = detectHeader(sheet, formatter)
                val autoHeaderRow = detected?.first
                val headers = when {
                    providedMapping != null && workbookInfo != null ->
                        workbookInfo.sheets.getOrNull(sheetIndex)?.headers ?: detected?.second ?: legacyHeaders()
                    detected != null -> detected.second
                    else -> legacyHeaders()
                }
                val headerRow = when {
                    providedMapping != null -> providedHeaderRow
                    detected != null -> autoHeaderRow ?: 0
                    else -> 0
                }
                val mapping = providedMapping ?: if (detected != null) autoMap(headers) else LEGACY_MAPPING
                val dataStart = headerRow + 1

                val result = mutableListOf<CustomerRow>()
                val issues = mutableListOf<ExcelImportIssue>()
                val lastRow = sheet.lastRowNum
                var readRows = 0

                if (mapping.customerNo == null) {
                    issues += ExcelImportIssue(
                        0,
                        "Could not detect the Customer Number column. Use manual mapping.",
                        blocking = true,
                    )
                }
                if (!mapping.hasAgingBuckets()) {
                    if (mapping.totalOutstanding != null) {
                        issues += ExcelImportIssue(
                            0,
                            "No aging columns detected; total outstanding will be recorded under 90+ days.",
                        )
                    } else {
                        issues += ExcelImportIssue(
                            0,
                            "Could not detect any outstanding/aging amount columns. Use manual mapping.",
                            blocking = true,
                        )
                    }
                }

                for (i in dataStart..lastRow) {
                    val row = sheet.getRow(i) ?: continue
                    val nameRaw = mappedString(row, mapping.customerName, formatter)
                    val customerNo = Formatters.normalizeCustomerNo(mappedString(row, mapping.customerNo, formatter))
                    val name = nameRaw.trim()
                    if (name.isBlank() && customerNo.isBlank()) continue
                    if (name.equals("total", ignoreCase = true) || name.equals("grand total", ignoreCase = true)) continue
                    readRows++
                    if (customerNo.isBlank()) {
                        issues += ExcelImportIssue(i + 1, "Missing customer number for '$name'")
                        continue
                    }
                    val displayName = name.ifBlank { customerNo }
                    try {
                        val buckets = readBuckets(row, mapping, formatter)
                        var dueAbove = buckets.above90
                        if (!mapping.hasAgingBuckets()) {
                            dueAbove = mappedMoney(row, mapping.totalOutstanding, formatter).value
                        }
                        val rowObj = CustomerRow(
                            asmName = mappedString(row, mapping.asm, formatter).trim(),
                            customerNo = customerNo,
                            customerName = displayName,
                            city = mappedString(row, mapping.city, formatter).trim(),
                            due0To15Paise = buckets.d0,
                            due16To30Paise = buckets.d16,
                            due31To45Paise = buckets.d31,
                            due46To60Paise = buckets.d46,
                            due61To90Paise = buckets.d61,
                            dueAbove90Paise = dueAbove,
                            virtualAccountNo = mappedString(row, mapping.virtualAccountNo, formatter).trim(),
                            bankIfsc = mappedString(row, mapping.bankIfsc, formatter).trim(),
                            beneficiaryName = mappedString(row, mapping.beneficiaryName, formatter).trim(),
                            bankName = mappedString(row, mapping.bankName, formatter).trim(),
                        )
                        if (rowObj.totalOutstandingPaise <= 0L) continue
                        result.add(rowObj)
                    } catch (e: Exception) {
                        issues += ExcelImportIssue(i + 1, "Invalid amount for '$displayName': ${e.message}")
                    }
                }

                val grouped = result.groupBy { it.customerNo }
                val dupCount = grouped.values.count { it.size > 1 }
                if (dupCount > 0) {
                    issues += ExcelImportIssue(0, "$dupCount duplicate customer code(s) merged by summing amounts.")
                }
                val merged = grouped.map { (_, rows) ->
                    if (rows.size == 1) rows.first() else rows.reduce { a, b ->
                        a.copy(
                            due0To15Paise = Paise(a.due0To15Paise).plus(Paise(b.due0To15Paise)).value,
                            due16To30Paise = Paise(a.due16To30Paise).plus(Paise(b.due16To30Paise)).value,
                            due31To45Paise = Paise(a.due31To45Paise).plus(Paise(b.due31To45Paise)).value,
                            due46To60Paise = Paise(a.due46To60Paise).plus(Paise(b.due46To60Paise)).value,
                            due61To90Paise = Paise(a.due61To90Paise).plus(Paise(b.due61To90Paise)).value,
                            dueAbove90Paise = Paise(a.dueAbove90Paise).plus(Paise(b.dueAbove90Paise)).value,
                            customerName = a.customerName.ifBlank { b.customerName },
                            city = a.city.ifBlank { b.city },
                            asmName = a.asmName.ifBlank { b.asmName },
                            virtualAccountNo = a.virtualAccountNo.ifBlank { b.virtualAccountNo },
                            bankIfsc = a.bankIfsc.ifBlank { b.bankIfsc },
                            beneficiaryName = a.beneficiaryName.ifBlank { b.beneficiaryName },
                            bankName = a.bankName.ifBlank { b.bankName },
                        )
                    }
                }.sortedWith(compareBy({ it.customerName.lowercase() }, { it.customerNo }))

                val sheetName = deepSheetName(workbookInfo, sheetIndex, sheet)
                return ExcelImportPreview(
                    fileName = fallbackName,
                    sheetName = sheetName,
                    sheetIndex = sheetIndex,
                    headerRowIndex = headerRow,
                    headers = headers,
                    mapping = mapping,
                    sheets = workbookInfo?.sheets ?: emptyList(),
                    rows = merged,
                    issues = issues,
                    totalRowsRead = readRows,
                    duplicateCustomerNos = dupCount,
                )
            }
        }
    }

    private fun deepSheetName(workbookInfo: ExcelWorkbookInfo?, idx: Int, sheet: Sheet): String {
        return workbookInfo?.sheets?.getOrNull(idx)?.name ?: sheet.sheetName ?: "Sheet ${idx + 1}"
    }

    private data class Buckets(val d0: Long, val d16: Long, val d31: Long, val d46: Long, val d61: Long, val above90: Long)

    private fun readBuckets(row: Row, mapping: ExcelColumnMapping, formatter: DataFormatter): Buckets = Buckets(
        d0 = mappedMoney(row, mapping.due0To15, formatter).value,
        d16 = mappedMoney(row, mapping.due16To30, formatter).value,
        d31 = mappedMoney(row, mapping.due31To45, formatter).value,
        d46 = mappedMoney(row, mapping.due46To60, formatter).value,
        d61 = mappedMoney(row, mapping.due61To90, formatter).value,
        above90 = mappedMoney(row, mapping.dueAbove90, formatter).value,
    )

    private fun mappedString(row: Row, index: Int?, formatter: DataFormatter): String {
        if (index == null) return ""
        return cellString(row.getCell(index), formatter)
    }

    private fun mappedMoney(row: Row, index: Int?, formatter: DataFormatter): Paise {
        if (index == null) return Paise.ZERO
        return cellMoney(row.getCell(index), formatter)
    }

    // ---- Header detection & mapping (pure, unit-testable) ----

    fun detectHeaderRow(rows: List<List<String>>): Int {
        var best = -1
        var bestScore = 0
        rows.take(HEADER_SCAN_LIMIT).forEachIndexed { idx, cells ->
            if (cells.count { it.isNotBlank() } < 2) return@forEachIndexed
            val m = autoMap(cells)
            var score = 0
            if (m.customerNo != null) score += 3
            if (m.customerName != null) score += 3
            if (m.due0To15 != null) score += 2
            if (m.due16To30 != null) score += 2
            if (m.due31To45 != null) score += 1
            if (m.due46To60 != null) score += 1
            if (m.due61To90 != null) score += 1
            if (m.dueAbove90 != null) score += 1
            if (m.totalOutstanding != null) score += 2
            if (score > bestScore) { bestScore = score; best = idx }
        }
        return if (bestScore >= 5) best else -1
    }

    fun autoMap(headers: List<String>): ExcelColumnMapping {
        val used = mutableSetOf<Int>()
        fun claim(predicate: (String) -> Boolean): Int? {
            for (i in headers.indices) {
                if (i in used) continue
                if (predicate(headers[i])) { used += i; return i }
            }
            return null
        }
        return ExcelColumnMapping(
            customerNo = claim { isCustomerNoHeader(it) },
            customerName = claim { isCustomerNameHeader(it) },
            asm = claim { isAsmHeader(it) },
            city = claim { isCityHeader(it) },
            due0To15 = claim { isRangeHeader(it, 0, 15) },
            due16To30 = claim { isRangeHeader(it, 16, 30) },
            due31To45 = claim { isRangeHeader(it, 31, 45) },
            due46To60 = claim { isRangeHeader(it, 46, 60) },
            due61To90 = claim { isRangeHeader(it, 61, 90) },
            dueAbove90 = claim { isAbove90Header(it) },
            totalOutstanding = claim { isTotalHeader(it) },
            virtualAccountNo = claim { isVirtualAccountHeader(it) },
            bankIfsc = claim { isIfscHeader(it) },
            beneficiaryName = claim { isBeneficiaryHeader(it) },
            bankName = claim { isBankNameHeader(it) },
        )
    }

    private fun norm(s: String): String = s.lowercase(Locale.ROOT).trim()
    private fun compact(s: String): String = norm(s).replace(Regex("[^a-z0-9]"), "")

    private fun isRangeHeader(header: String, from: Int, to: Int): Boolean {
        val c = compact(header)
        if (isAbove90Header(header)) return false
        return c.contains("$from$to") ||
            c.contains("${from}to$to") ||
            c.contains("$from-${to}") ||
            c.contains("$from$to days") ||
            c.contains("$from-$to")
    }

    private fun isAbove90Header(header: String): Boolean {
        val n = norm(header)
        val c = compact(header)
        return n.contains("90+") || n.contains(">90") || n.contains("> 90") ||
            c.contains("above90") || c.contains("over90") || c.contains("morethan90") ||
            c.contains("greaterthan90") || c.contains("90plus") || c.contains("90andabove")
    }

    private fun isTotalHeader(header: String): Boolean {
        val c = compact(header)
        if (isAnyRangeHeader(header)) return false
        if (c.contains("overdue")) return false
        return c.contains("totaloutstanding") || c.contains("outstanding") ||
            c.contains("totaldue") || c.contains("totalbalance") ||
            c == "total" || c.contains("balance")
    }

    private fun isAnyRangeHeader(header: String): Boolean {
        return isRangeHeader(header, 0, 15) || isRangeHeader(header, 16, 30) ||
            isRangeHeader(header, 31, 45) || isRangeHeader(header, 46, 60) ||
            isRangeHeader(header, 61, 90) || isAbove90Header(header)
    }

    private fun isCustomerNoHeader(header: String): Boolean {
        val c = compact(header)
        if (c.contains("virtual")) return false
        return c.contains("customerno") || c.contains("customercode") || c.contains("customerid") ||
            c.contains("customernumber") || c.contains("custno") || c.contains("custcode") ||
            c.contains("custnumber") || c.contains("partycode") || c.contains("partyno") ||
            c.contains("debtorcode") || c.contains("clientcode")
    }

    private fun isCustomerNameHeader(header: String): Boolean {
        val c = compact(header)
        if (c.contains("beneficiary") || c.contains("bank") || c.contains("asm") ||
            c.contains("sales") || c.contains("officer")) return false
        return c.contains("customername") || c.contains("custname") || c.contains("partyname") ||
            c.contains("debtorname") || c.contains("clientname") || c == "customer" || c == "name"
    }

    private fun isAsmHeader(header: String): Boolean {
        val c = compact(header)
        return c.contains("asm") || c.contains("salesofficer") || c.contains("salesexecutive") ||
            c.contains("relationshipmanager") || c == "rm" || c.contains("collectionsofficer") ||
            c.contains("officer") || c.contains("executive")
    }

    private fun isCityHeader(header: String): Boolean {
        val c = compact(header)
        return c.contains("city") || c.contains("location") || c.contains("town") || c == "place"
    }

    private fun isVirtualAccountHeader(header: String): Boolean {
        val c = compact(header)
        return c.contains("virtual") && (c.contains("account") || c.contains("acc"))
    }

    private fun isIfscHeader(header: String): Boolean = compact(header).contains("ifsc")

    private fun isBeneficiaryHeader(header: String): Boolean = compact(header).contains("beneficiary")

    private fun isBankNameHeader(header: String): Boolean {
        val c = compact(header)
        return c.contains("bank") && !c.contains("ifsc") && !c.contains("beneficiary")
    }

    private fun legacyHeaders(): List<String> = listOf(
        "S.No", "ASM", "Customer No", "Customer Name", "City",
        "0-15", "16-30", "31-45", "46-60", "61-90", "Above 90",
        "x1", "x2", "x3", "x4", "x5", "x6",
        "Virtual Account No", "IFSC", "Beneficiary", "Bank",
    )

    private fun detectHeader(sheet: Sheet, formatter: DataFormatter): Pair<Int, List<String>>? {
        val lastScan = minOf(sheet.lastRowNum, HEADER_SCAN_LIMIT - 1)
        val rows = (0..lastScan).map { r ->
            val row = sheet.getRow(r)
            if (row == null) emptyList() else (0 until row.lastCellNum.toInt().coerceAtLeast(0)).map { c ->
                cellString(row.getCell(c), formatter)
            }
        }
        val idx = detectHeaderRow(rows)
        if (idx < 0) return null
        val headers = rows[idx]
        return idx to headers
    }

    // ---- Cell readers ----

    private fun cellString(cell: Cell?, formatter: DataFormatter): String {
        if (cell == null) return ""
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue ?: ""
            CellType.NUMERIC -> formatter.formatCellValue(cell) ?: ""
            CellType.BOOLEAN -> cell.booleanCellValue.toString()
            CellType.FORMULA -> try {
                when (cell.cachedFormulaResultType) {
                    CellType.STRING -> cell.stringCellValue ?: ""
                    CellType.NUMERIC -> formatter.formatCellValue(cell) ?: ""
                    CellType.BOOLEAN -> cell.booleanCellValue.toString()
                    else -> formatter.formatCellValue(cell) ?: ""
                }
            } catch (_: Exception) { formatter.formatCellValue(cell) ?: "" }
            else -> formatter.formatCellValue(cell) ?: ""
        }
    }

    private fun cellMoney(cell: Cell?, formatter: DataFormatter): Paise {
        if (cell == null) return Paise.ZERO
        return when (cell.cellType) {
            CellType.NUMERIC -> paiseFromExcelDouble(cell.numericCellValue)
            CellType.FORMULA -> try {
                if (cell.cachedFormulaResultType == CellType.NUMERIC) paiseFromExcelDouble(cell.numericCellValue)
                else Paise.fromRupeesString(cellString(cell, formatter))
            } catch (_: Exception) { Paise.fromRupeesString(cellString(cell, formatter)) }
            CellType.STRING -> Paise.fromRupeesString(cell.stringCellValue)
            CellType.BLANK -> Paise.ZERO
            else -> Paise.ZERO
        }
    }

    /** Excel stores numbers as doubles; convert once at the boundary with HALF_UP paise. */
    private fun paiseFromExcelDouble(value: Double): Paise {
        if (!value.isFinite()) return Paise.ZERO
        val bd = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP)
        return Paise(bd.movePointRight(2).longValueExact())
    }
}
