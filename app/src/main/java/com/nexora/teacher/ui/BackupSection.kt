package com.nexora.teacher.ui

import android.app.Application
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.withTransaction
import com.nexora.teacher.data.backup.BackupCodec
import com.nexora.teacher.data.backup.BackupData
import com.nexora.teacher.data.local.AppDatabase
import com.nexora.teacher.data.local.TeacherSettingsEntity
import com.nexora.teacher.domain.Money
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BackupViewModel(private val app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    var password by mutableStateOf("")
    var message by mutableStateOf("")
    var pending by mutableStateOf<BackupData?>(null)
    var busy by mutableStateOf(false)
        private set

    private fun run(failure: String, block: suspend () -> Unit) {
        busy = true
        message = ""
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                message = failure
            } finally {
                busy = false
            }
        }
    }

    private suspend fun snapshot() = db.withTransaction {
        val dao = db.backup()
        BackupData(db.settings().observe().first()?.teacherName.orEmpty(),
            dao.classes(), dao.students(), dao.attendance(), dao.payments())
    }

    private suspend fun write(uri: Uri, bytes: ByteArray) = withContext(Dispatchers.IO) {
        app.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(bytes) }
    }

    fun backup(uri: Uri) = run("Backup failed") {
        check(password.length >= 8)
        val data = snapshot()
        write(uri, withContext(Dispatchers.Default) { BackupCodec.encode(data, password) })
        message = "Backup saved"
        password = ""
    }

    fun read(uri: Uri) = run("Could not open: wrong password or damaged file") {
        val bytes = withContext(Dispatchers.IO) {
            app.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
        }
        pending = withContext(Dispatchers.Default) { BackupCodec.decode(bytes, password) }
    }

    fun restore() {
        val data = pending ?: return
        pending = null
        run("Restore failed. Your data was not changed") {
            db.withTransaction {
                val dao = db.backup()
                dao.clearAttendance()
                dao.clearPayments()
                dao.clearStudents()
                dao.clearClasses()
                dao.addClasses(data.classes)
                dao.addStudents(data.students)
                dao.addAttendance(data.attendance)
                dao.addPayments(data.payments)
                // The PIN on this device is kept.
                val current = db.settings().observe().first() ?: TeacherSettingsEntity()
                db.settings().save(current.copy(teacherName = data.teacherName))
            }
            message = "Data restored"
            password = ""
        }
    }

    fun exportCsv(uri: Uri) = run("Export failed") {
        val data = snapshot()
        // Quote every cell and stop spreadsheet apps reading text as a formula.
        fun cell(v: String) = "\"" + (if (v.firstOrNull() in listOf('=', '+', '-', '@')) "'$v" else v)
            .replace("\"", "\"\"") + "\""
        val rows = listOf(listOf("Class", "Roll", "Name", "Phone", "Payable", "Paid")) +
            data.students.map { s ->
                listOf(data.classes.first { it.id == s.classId }.name, "${s.roll}", s.name,
                    s.phone.orEmpty(), Money.plain(s.totalPayablePaisa),
                    Money.plain(data.payments.filter { it.studentId == s.id && !it.deleted }
                        .sumOf { it.amountPaisa }))
            }
        // The leading BOM lets Excel show Bengali text correctly.
        write(uri, ("\uFEFF" + rows.joinToString("\n") { r -> r.joinToString(",") { cell(it) } }).toByteArray())
        message = "CSV exported"
    }
}

@Composable
fun BackupSection(vm: BackupViewModel = viewModel()) {
    val create = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")) { it?.let(vm::backup) }
    val open = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()) { it?.let(vm::read) }
    val csv = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")) { it?.let(vm::exportCsv) }
    val ready = !vm.busy && vm.password.length >= 8

    Text(tr("Backup & restore"), style = MaterialTheme.typography.titleMedium)
    Text(tr("Keep the password safe. A backup cannot be opened without it."))
    OutlinedTextField(vm.password, { vm.password = it }, label = { Text(tr("Backup password (8+)")) },
        singleLine = true, visualTransformation = PasswordVisualTransformation())
    Button({ create.launch("nexora-teacher.nxt") }, enabled = ready) { Text(tr("Create backup")) }
    OutlinedButton({ open.launch(arrayOf("*/*")) }, enabled = ready) { Text(tr("Restore backup")) }
    TextButton({ csv.launch("students.csv") }, enabled = !vm.busy) { Text(tr("Export students (CSV, not encrypted)")) }
    Text(tr(if (vm.busy) "Working…" else vm.message))

    vm.pending?.let { d ->
        AlertDialog(
            onDismissRequest = { vm.pending = null },
            title = { Text(tr("Replace all data?")) },
            text = { Text(tr("Current records will be replaced by this backup.") +
                " (${tr("Students")}: ${d.students.size})") },
            confirmButton = { TextButton({ vm.restore() }) { Text(tr("Replace")) } },
            dismissButton = { TextButton({ vm.pending = null }) { Text(tr("Cancel")) } }
        )
    }
}
