package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import java.io.FileOutputStream

object PrintPdfHelper {

    fun printDocument(
        context: Context,
        jobName: String,
        title: String,
        subtitle: String,
        lines: List<Pair<String, String>>,
        footerNote: String = "SUCCESS COMPUTER INSTITUTE • Kalukhali Bypass More, Bhagwangola, Murshidabad, WB - 742135 • Ph: 6369026191"
    ) {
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
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                val pdf = PdfDocument()
                try {
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                    val page = pdf.startPage(pageInfo)
                    drawPage(page.canvas, title, subtitle, lines, footerNote)
                    pdf.finishPage(page)

                    destination?.fileDescriptor?.let { fd ->
                        FileOutputStream(fd).use { out ->
                            pdf.writeTo(out)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                } finally {
                    pdf.close()
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    private fun drawPage(
        canvas: Canvas,
        title: String,
        subtitle: String,
        lines: List<Pair<String, String>>,
        footerNote: String
    ) {
        val headerPaint = Paint().apply { color = Color.rgb(11, 31, 58) }
        canvas.drawRect(0f, 0f, 595f, 110f, headerPaint)

        val cyanBar = Paint().apply { color = Color.rgb(6, 182, 212) }
        canvas.drawRect(0f, 110f, 595f, 116f, cyanBar)

        val brandPaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("SUCCESS COMPUTER INSTITUTE", 36f, 48f, brandPaint)

        val subHeaderPaint = Paint().apply {
            color = Color.rgb(165, 243, 252)
            textSize = 12f
        }
        canvas.drawText(title, 36f, 74f, subHeaderPaint)
        canvas.drawText(subtitle, 36f, 94f, subHeaderPaint)

        val labelPaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 13f
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 1f
        }

        var y = 152f
        for ((k, v) in lines) {
            if (y > 760f) break
            canvas.drawText(k, 36f, y, labelPaint)
            canvas.drawText(v.take(65), 220f, y, valuePaint)
            canvas.drawLine(36f, y + 10f, 559f, y + 10f, dividerPaint)
            y += 28f
        }

        val footerPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 10f
        }
        canvas.drawText(footerNote.take(95), 36f, 808f, footerPaint)
    }

    fun shareExportText(context: Context, title: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
