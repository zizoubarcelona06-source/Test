package com.example.core.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

data class BtpPrintableDocument(
    val fileNamePrefix: String,
    val companyName: String,
    val documentTitle: String,
    val documentNumber: String,
    val issueDate: String,
    val currency: String,
    val metadataPairs: List<Pair<String, String>>,
    val tableHeaders: List<String>,
    val tableRows: List<List<String>>,
    val totalAmount: Double? = null,
    val footerNotes: String = "",
    val signatureLeft: String = "المسؤول المالي / المحاسب",
    val signatureRight: String = "المدير العام"
)

object BtpDocumentExporter {

    private fun exportsDir(context: Context): File =
        File(context.filesDir, "exports").apply { if (!exists()) mkdirs() }

    fun generatePdf(context: Context, doc: BtpPrintableDocument): Result<File> {
        return try {
            val safeName = doc.fileNamePrefix.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val outFile = File(exportsDir(context), "${safeName}_${System.currentTimeMillis()}.pdf")

            val pdf = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = pdf.startPage(pageInfo)
            var canvas: Canvas = page.canvas

            val headerBgPaint = Paint().apply { color = Color.rgb(10, 29, 63) }
            val accentPaint = Paint().apply { color = Color.rgb(245, 158, 11) }
            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val subHeaderPaint = Paint().apply {
                color = Color.rgb(226, 232, 240)
                textSize = 11f
                isAntiAlias = true
            }
            val labelPaint = Paint().apply {
                color = Color.rgb(15, 23, 42)
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(51, 65, 85)
                textSize = 10.5f
                isAntiAlias = true
            }
            val linePaint = Paint().apply {
                color = Color.rgb(203, 213, 225)
                strokeWidth = 1f
            }
            val rowAltPaint = Paint().apply { color = Color.rgb(248, 250, 252) }

            fun drawHeader(c: Canvas) {
                c.drawRect(0f, 0f, pageWidth.toFloat(), 88f, headerBgPaint)
                c.drawRect(0f, 84f, pageWidth.toFloat(), 88f, accentPaint)
                c.drawText(doc.companyName, 28f, 34f, titlePaint)
                c.drawText("${doc.documentTitle}  |  رقم: ${doc.documentNumber}", 28f, 56f, subHeaderPaint)
                c.drawText("التاريخ: ${doc.issueDate}  |  العملة: ${doc.currency}", 28f, 74f, subHeaderPaint)
            }

            drawHeader(canvas)
            var y = 112f

            // Metadata section
            doc.metadataPairs.chunked(2).forEach { pair ->
                val left = pair.getOrNull(0)
                val right = pair.getOrNull(1)
                if (left != null) {
                    canvas.drawText("${left.first}: ${left.second}".take(46), 28f, y, bodyPaint)
                }
                if (right != null) {
                    canvas.drawText("${right.first}: ${right.second}".take(46), 310f, y, bodyPaint)
                }
                y += 18f
            }
            y += 6f
            canvas.drawLine(28f, y, pageWidth - 28f, y, linePaint)
            y += 20f

            // Table headers
            if (doc.tableHeaders.isNotEmpty()) {
                val colCount = doc.tableHeaders.size.coerceAtLeast(1)
                val usableW = (pageWidth - 56).toFloat()
                val colW = usableW / colCount
                canvas.drawRect(28f, y - 14f, pageWidth - 28f, y + 6f, rowAltPaint)
                doc.tableHeaders.forEachIndexed { idx, h ->
                    canvas.drawText(h.take(18), 32f + idx * colW, y, labelPaint)
                }
                y += 14f
                canvas.drawLine(28f, y, pageWidth - 28f, y, linePaint)
                y += 16f

                doc.tableRows.forEachIndexed { rowIdx, row ->
                    if (y > pageHeight - 130) {
                        pdf.finishPage(page)
                        pageNumber++
                        pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                        page = pdf.startPage(pageInfo)
                        canvas = page.canvas
                        drawHeader(canvas)
                        y = 112f
                    }
                    if (rowIdx % 2 == 1) {
                        canvas.drawRect(28f, y - 12f, pageWidth - 28f, y + 6f, rowAltPaint)
                    }
                    row.forEachIndexed { colIdx, cell ->
                        if (colIdx < colCount) {
                            canvas.drawText(cell.take(22), 32f + colIdx * colW, y, bodyPaint)
                        }
                    }
                    y += 18f
                }
            }

            y += 10f
            canvas.drawLine(28f, y, pageWidth - 28f, y, linePaint)
            y += 22f

            if (doc.totalAmount != null) {
                val numStr = CurrencyAndWordsHelper.formatMoneyExplicit(doc.totalAmount, doc.currency)
                val wordsStr = CurrencyAndWordsHelper.amountToArabicWords(doc.totalAmount, doc.currency)
                canvas.drawText("الإجمالي بالأرقام: $numStr", 28f, y, labelPaint)
                y += 18f
                canvas.drawText("الإجمالي بالحروف: $wordsStr".take(85), 28f, y, bodyPaint)
                y += 22f
            }

            if (doc.footerNotes.isNotBlank()) {
                canvas.drawText("ملاحظات: ${doc.footerNotes}".take(85), 28f, y, bodyPaint)
                y += 26f
            }

            val sigY = (y + 24f).coerceAtLeast(pageHeight - 84f)
            if (sigY <= pageHeight - 36f) {
                canvas.drawLine(40f, sigY, 220f, sigY, linePaint)
                canvas.drawLine(365f, sigY, 555f, sigY, linePaint)
                canvas.drawText(doc.signatureLeft, 52f, sigY + 16f, labelPaint)
                canvas.drawText(doc.signatureRight, 405f, sigY + 16f, labelPaint)
            }

            pdf.finishPage(page)
            FileOutputStream(outFile).use { fos ->
                pdf.writeTo(fos)
            }
            pdf.close()
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun generateCsvExcel(
        context: Context,
        fileNamePrefix: String,
        headers: List<String>,
        rows: List<List<String>>
    ): Result<File> {
        return try {
            val safeName = fileNamePrefix.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val outFile = File(exportsDir(context), "${safeName}_${System.currentTimeMillis()}.csv")
            val sb = StringBuilder()
            sb.append('\uFEFF') // UTF-8 BOM for Arabic compatibility in Excel
            fun escapeCsv(v: String): String = "\"${v.replace("\"", "\"\"")}\""
            sb.append(headers.joinToString(",") { escapeCsv(it) }).append("\r\n")
            rows.forEach { row ->
                sb.append(row.joinToString(",") { escapeCsv(it) }).append("\r\n")
            }
            outFile.writeText(sb.toString(), Charsets.UTF_8)
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun fileUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun openOrShareFile(context: Context, file: File, mimeType: String, shareChooserTitle: String) {
        val uri = fileUri(context, file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, shareChooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun printPdfFile(context: Context, pdfFile: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }
}
