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
private fun writePdf(lines: List<String>, out: OutputStream) {
    val paint = TextPaint(Paint().apply { textSize = 11f; isAntiAlias = true })
    val doc = PdfDocument()
    try {
        var pageNo = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo).create())
        var y = MARGIN.toFloat()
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
            var offset = 0
            while (offset < layout.lineCount) {
                val lineHeight = layout.getLineBottom(offset) - layout.getLineTop(offset)
                if (y + lineHeight > PAGE_H - MARGIN) newPage()
                page.canvas.save()
                page.canvas.translate(MARGIN.toFloat(), y)
                layout.draw(page.canvas, line, offset, offset + 1)
                page.canvas.restore()
                y += lineHeight
                offset++
            }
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
    var pending by rememberSaveable { mutableStateOf(listOf<String>()) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)!!.use { writePdf(pending, it) }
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
