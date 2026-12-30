package com.nexora.teacher.ui

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import com.nexora.teacher.R
import java.io.OutputStream

private const val PAGE_W = 595
private const val PAGE_H = 842
private const val MARGIN = 40
private const val TEXT_W = PAGE_W - MARGIN * 2

/** Writes lines to an A4 PDF. StaticLayout shapes Bengali conjuncts correctly. */
private fun writePdf(brand: String, lines: List<String>, out: OutputStream) {
    val paint = TextPaint(Paint().apply { textSize = 11f; isAntiAlias = true })
    val doc = PdfDocument()
    try {
        var pageNo = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo).create())
        var y = MARGIN.toFloat()
        // Prime Math Academy masthead on the first page: wordmark plus a gold rule.
        val brandPaint = Paint().apply { textSize = 16f; isFakeBoldText = true; isAntiAlias = true; color = 0xFF101B2D.toInt() }
        val rulePaint = Paint().apply { color = 0xFFB9975B.toInt(); strokeWidth = 1.5f }
        page.canvas.drawText(brand, MARGIN.toFloat(), y + 16f, brandPaint)
        page.canvas.drawLine(MARGIN.toFloat(), y + 26f, (PAGE_W - MARGIN).toFloat(), y + 26f, rulePaint)
        y += 40f
        fun newPage() {
            doc.finishPage(page)
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, ++pageNo).create())
            y = MARGIN.toFloat()
        }
        lines.forEach { line ->
            val layout = StaticLayout.Builder.obtain(line, 0, line.length, paint, TEXT_W)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1.15f)
                .setIncludePad(false)
                .build()
            val lineHeight = layout.height.toFloat()
            // A line is kept whole; long reports simply continue on the next page.
            if (y + lineHeight > PAGE_H - MARGIN) newPage()
            page.canvas.save()
            page.canvas.translate(MARGIN.toFloat(), y)
            layout.draw(page.canvas)
            page.canvas.restore()
            y += lineHeight
        }
        doc.finishPage(page)
        doc.writeTo(out)
    } finally {
        doc.close()
    }
}

/** Returns a function that asks where to save, then writes the lines as a PDF. */
@Composable
fun rememberPdfExport(): (String, List<String>) -> Unit {
    val context = LocalContext.current
    val brand = context.getString(R.string.pdf_brand)
    var pending by rememberSaveable { mutableStateOf(listOf<String>()) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)!!.use { writePdf(brand, pending, it) }
            }.isSuccess
            Toast.makeText(
                context,
                context.getString(if (ok) R.string.report_saved_pdf else R.string.report_failed_pdf),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    return { name, lines ->
        pending = ArrayList(lines)
        launcher.launch("$name.pdf")
    }
}
