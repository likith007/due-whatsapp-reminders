package com.example.duewhatsapp.util

import android.content.Context
import android.net.Uri
import com.example.duewhatsapp.data.model.CustomerRow
import com.example.duewhatsapp.data.money.Paise
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.File
import java.io.FileOutputStream

data class ExcelImportIssue(val rowNumber: Int, val message: String, val blocking: Boolean = false)
data class ExcelImportPreview(
    val fileName: String?,
    val sheetName: String,
    val rows: List<CustomerRow>,
    val issues: List<ExcelImportIssue>,
    val totalRowsRead: Int,
    val duplicateCustomerNos: Int,
)

object ExcelParser {
    // Default column indices (0-based) as per existing report template
    private const val COL_ASM = 1
    private const val COL_CUSTOMER_NO = 2
    private const val COL_CUSTOMER_NAME = 3
    private const val COL_CITY = 4
    private const val COL_0_15 = 5
    private const val COL_16_30 = 6
    private const val COL_31_45 = 7
    private const val COL_46_60 = 8
    private const val COL_61_90 = 9
    private const val COL_ABOVE_90 = 10
    private const val COL_VIRTUAL_ACC = 17
    private const val COL_IFSC = 18
    private const val COL_BENEFICIARY = 19
    private const val COL_BANK = 20

    fun parseFromUri(context: Context, uri: Uri): List<CustomerRow> = parsePreviewFromUri(context, uri).rows

    fun parsePreviewFromUri(context: Context, uri: Uri): ExcelImportPreview {
        cleanupOldTempFiles(context)
        val tempFile = File(context.cacheDir, "report_import_${System.currentTimeMillis()}.xlsx")
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { out -> input.copyTo(out) }
            } ?: error("Unable to open the selected file.")
            parseFile(tempFile, uri.lastPathSegment)
        } finally {
            runCatching { if (tempFile.exists()) tempFile.delete() }
            cleanupOldTempFiles(context)
        }
    }

    fun cleanupOldTempFiles(context: Context) {
        context.cacheDir.listFiles()?.forEach { f ->
            if (f.isFile && f.name.startsWith("report_import_") && f.name.endsWith(".xlsx")) {
                runCatching { f.delete() }
            }
        }
    }

    private fun parseFile(file: File, fallbackName: String?): ExcelImportPreview {
        val formatter = DataFormatter()
        file.inputStream().use { input ->
            WorkbookFactory.create(input).use { workbook ->
                val sheet = workbook.getSheetAt(0)
                val result = mutableListOf<CustomerRow>()
                val issues = mutableListOf<ExcelImportIssue>()
                val lastRow = sheet.lastRowNum
                var readRows = 0
                for (i in 1..lastRow) {
                    val row = sheet.getRow(i) ?: continue
                    val name = cellString(row.getCell(COL_CUSTOMER_NAME), formatter).trim()
                    if (name.isBlank()) continue
                    if (name.equals("total", ignoreCase = true) || name.equals("grand total", ignoreCase = true)) continue
                    readRows++
                    val customerNo = Formatters.normalizeCustomerNo(cellString(row.getCell(COL_CUSTOMER_NO), formatter))
                    if (customerNo.isBlank()) {
                        issues += ExcelImportIssue(i + 1, "Missing customer number for '$name'", blocking = false)
                        continue
                    }
                    try {
                        val rowObj = CustomerRow(
                            asmName = cellString(row.getCell(COL_ASM), formatter).trim(),
                            customerNo = customerNo,
                            customerName = name,
                            city = cellString(row.getCell(COL_CITY), formatter).trim(),
                            due0To15Paise = cellMoney(row.getCell(COL_0_15)).value,
                            due16To30Paise = cellMoney(row.getCell(COL_16_30)).value,
                            due31To45Paise = cellMoney(row.getCell(COL_31_45)).value,
                            due46To60Paise = cellMoney(row.getCell(COL_46_60)).value,
                            due61To90Paise = cellMoney(row.getCell(COL_61_90)).value,
                            dueAbove90Paise = cellMoney(row.getCell(COL_ABOVE_90)).value,
                            virtualAccountNo = cellString(row.getCell(COL_VIRTUAL_ACC), formatter).trim(),
                            bankIfsc = cellString(row.getCell(COL_IFSC), formatter).trim(),
                            beneficiaryName = cellString(row.getCell(COL_BENEFICIARY), formatter).trim(),
                            bankName = cellString(row.getCell(COL_BANK), formatter).trim(),
                        )
                        if (rowObj.totalOutstandingPaise <= 0L) continue
                        result.add(rowObj)
                    } catch (e: Exception) {
                        issues += ExcelImportIssue(i + 1, "Invalid amount for '$name': ${e.message}", blocking = false)
                    }
                }
                val grouped = result.groupBy { it.customerNo }
                val dupCount = grouped.values.count { it.size > 1 }
                if (dupCount > 0) issues += ExcelImportIssue(0, "$dupCount duplicate customer code(s) merged by summing amounts.", blocking = false)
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
                return ExcelImportPreview(
                    fileName = fallbackName,
                    sheetName = sheet.sheetName,
                    rows = merged,
                    issues = issues,
                    totalRowsRead = readRows,
                    duplicateCustomerNos = dupCount,
                )
            }
        }
    }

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

    private fun cellMoney(cell: Cell?): Paise {
        if (cell == null) return Paise.ZERO
        return when (cell.cellType) {
            CellType.NUMERIC -> Paise.fromRupeesDoubleLegacy(cell.numericCellValue)
            CellType.FORMULA -> try {
                if (cell.cachedFormulaResultType == CellType.NUMERIC) Paise.fromRupeesDoubleLegacy(cell.numericCellValue)
                else Paise.fromRupeesString(cellString(cell, DataFormatter()))
            } catch (_: Exception) { Paise.fromRupeesString(cellString(cell, DataFormatter())) }
            CellType.STRING -> Paise.fromRupeesString(cell.stringCellValue)
            CellType.BLANK -> Paise.ZERO
            else -> Paise.ZERO
        }
    }
}
