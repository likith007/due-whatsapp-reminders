package com.example.duewhatsapp.util

import android.content.Context
import android.net.Uri
import com.example.duewhatsapp.data.model.CustomerRow
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.File
import java.io.FileOutputStream

object ExcelParser {
    // Column indices (0-based) as per spec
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

    /**
     * Copies the picked Uri to a single temp file in cacheDir, parses it, and ALWAYS deletes
     * the temp file in finally. Also deletes any stale previous temp report files before reading.
     */
    fun parseFromUri(context: Context, uri: Uri): List<CustomerRow> {
        cleanupOldTempFiles(context)
        val tempFile = File(context.cacheDir, "report_import_${System.currentTimeMillis()}.xlsx")
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { out -> input.copyTo(out) }
            } ?: error("Unable to open the selected file.")

            parseFile(tempFile)
        } finally {
            runCatching { if (tempFile.exists()) tempFile.delete() }
            // Extra safety: remove any leftovers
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

    private fun parseFile(file: File): List<CustomerRow> {
        val formatter = DataFormatter()
        file.inputStream().use { input ->
            WorkbookFactory.create(input).use { workbook ->
                val sheet = workbook.getSheetAt(0)
                val result = mutableListOf<CustomerRow>()
                val lastRow = sheet.lastRowNum
                // Row 0 is header; start at 1
                for (i in 1..lastRow) {
                    val row = sheet.getRow(i) ?: continue
                    val name = cellString(row.getCell(COL_CUSTOMER_NAME), formatter).trim()
                    // Skip blank rows and bottom Total/summary rows
                    if (name.isBlank()) continue
                    if (name.equals("total", ignoreCase = true) || name.equals("grand total", ignoreCase = true)) continue

                    val customerNo = Formatters.normalizeCustomerNo(
                        cellString(row.getCell(COL_CUSTOMER_NO), formatter)
                    )
                    if (customerNo.isBlank()) continue

                    val asm = cellString(row.getCell(COL_ASM), formatter).trim()
                    val city = cellString(row.getCell(COL_CITY), formatter).trim()
                    val d0 = cellNumber(row.getCell(COL_0_15))
                    val d16 = cellNumber(row.getCell(COL_16_30))
                    val d31 = cellNumber(row.getCell(COL_31_45))
                    val d46 = cellNumber(row.getCell(COL_46_60))
                    val d61 = cellNumber(row.getCell(COL_61_90))
                    val d90p = cellNumber(row.getCell(COL_ABOVE_90))
                    val totalOutstanding = d0 + d16 + d31 + d46 + d61 + d90p
                    if (totalOutstanding <= 0.0) continue

                    result.add(
                        CustomerRow(
                            asmName = asm,
                            customerNo = customerNo,
                            customerName = name,
                            city = city,
                            due0To15 = d0,
                            due16To30 = d16,
                            due31To45 = d31,
                            due46To60 = d46,
                            due61To90 = d61,
                            dueAbove90 = d90p,
                            virtualAccountNo = cellString(row.getCell(COL_VIRTUAL_ACC), formatter).trim(),
                            bankIfsc = cellString(row.getCell(COL_IFSC), formatter).trim(),
                            beneficiaryName = cellString(row.getCell(COL_BENEFICIARY), formatter).trim(),
                            bankName = cellString(row.getCell(COL_BANK), formatter).trim(),
                        )
                    )
                }
                // Deduplicate by customerNo within the same report, summing dues defensively
                return result.groupBy { it.customerNo }.map { (_, rows) ->
                    if (rows.size == 1) rows.first() else rows.reduce { a, b ->
                        a.copy(
                            due0To15 = a.due0To15 + b.due0To15,
                            due16To30 = a.due16To30 + b.due16To30,
                            due31To45 = a.due31To45 + b.due31To45,
                            due46To60 = a.due46To60 + b.due46To60,
                            due61To90 = a.due61To90 + b.due61To90,
                            dueAbove90 = a.dueAbove90 + b.dueAbove90,
                            // keep latest/non-blank identity fields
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
            }
        }
    }

    private fun cellString(cell: Cell?, formatter: DataFormatter): String {
        if (cell == null) return ""
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue ?: ""
            CellType.NUMERIC -> formatter.formatCellValue(cell) ?: ""
            CellType.BOOLEAN -> cell.booleanCellValue.toString()
            CellType.FORMULA -> {
                try {
                    when (cell.cachedFormulaResultType) {
                        CellType.STRING -> cell.stringCellValue ?: ""
                        CellType.NUMERIC -> formatter.formatCellValue(cell) ?: ""
                        CellType.BOOLEAN -> cell.booleanCellValue.toString()
                        else -> formatter.formatCellValue(cell) ?: ""
                    }
                } catch (_: Exception) {
                    formatter.formatCellValue(cell) ?: ""
                }
            }
            else -> formatter.formatCellValue(cell) ?: ""
        }
    }

    private fun cellNumber(cell: Cell?): Double {
        if (cell == null) return 0.0
        return when (cell.cellType) {
            CellType.NUMERIC -> cell.numericCellValue
            CellType.FORMULA -> try {
                if (cell.cachedFormulaResultType == CellType.NUMERIC) cell.numericCellValue
                else cellString(cell, DataFormatter()).toDoubleSafe()
            } catch (_: Exception) {
                cellString(cell, DataFormatter()).toDoubleSafe()
            }
            CellType.STRING -> cell.stringCellValue.toDoubleSafe()
            else -> 0.0
        }
    }

    private fun String?.toDoubleSafe(): Double {
        if (this.isNullOrBlank()) return 0.0
        val cleaned = this.trim().replace(",", "").replace("₹", "").replace("Rs.", "", ignoreCase = true)
        return cleaned.toDoubleOrNull() ?: 0.0
    }
}
