package com.nexora.teacher.ui

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import java.io.OutputStream

private fun writePdf(lines: List<String>, out: OutputStream) {
    val paint = Paint().apply { textSize = 11f; isAntiAlias = true }
    // Wrap long lines to the printable width of an A4 page (595 x 842 points).
    val wrapped = lines.flatMap { line ->
        var rest = line
        buildList {
            do {
                val n = paint.breakText(rest, true, 515f, null).coerceAtLeast(1)
                add(rest.take(n))
                rest = rest.drop(n)
            } while (rest.isNotEmpty())
        }
    }
    val doc = PdfDocument()
    try {
        wrapped.chunked(48).forEachIndexed { i, chunk ->
            val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, i + 1).create())
            chunk.forEachIndexed { row, text -> page.canvas.drawText(text, 40f, 50f + row * 16f, paint) }
            doc.finishPage(page)
        }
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
            Toast.makeText(context, if (ok) "PDF saved" else "Could not save PDF", Toast.LENGTH_SHORT).show()
        }
    }
    return { name, lines ->
        pending = ArrayList(lines)
        launcher.launch("$name.pdf")
    }
}
