package com.nexora.teacher.ui

import android.app.Application
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.withTransaction
import com.nexora.teacher.R
import com.nexora.teacher.data.backup.BackupCodec
import com.nexora.teacher.data.backup.BackupData
import com.nexora.teacher.data.local.AppDatabase
import com.nexora.teacher.data.local.TeacherSettingsEntity
import com.nexora.teacher.domain.Money
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxConfirmDialog
import com.nexora.teacher.ui.design.NxSecondaryButton
import com.nexora.teacher.ui.design.NxTextButton
import com.nexora.teacher.ui.design.NxTextField
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BackupViewModel(private val app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    var password by mutableStateOf("")
    /** String resource id of the last status message, or null. */
    var message by mutableStateOf<Int?>(null)
    var pending by mutableStateOf<BackupData?>(null)
    var busy by mutableStateOf(false)
        private set

    private fun run(failure: Int, block: suspend () -> Unit) {
        busy = true
        message = null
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

    fun backup(uri: Uri) = run(R.string.backup_failed) {
        check(password.length >= 8)
        val data = snapshot()
        write(uri, withContext(Dispatchers.Default) { BackupCodec.encode(data, password) })
        message = R.string.backup_saved
        password = ""
    }

    fun read(uri: Uri) = run(R.string.restore_wrong_password) {
        val bytes = withContext(Dispatchers.IO) {
            app.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
        }
        pending = withContext(Dispatchers.Default) { BackupCodec.decode(bytes, password) }
    }

    fun restore() {
        val data = pending ?: return
        pending = null
        run(R.string.restore_failed) {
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
            message = R.string.data_restored
            password = ""
        }
    }

    fun exportCsv(uri: Uri) = run(R.string.csv_failed) {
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
        message = R.string.csv_exported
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
    val p = palette()
    val t = type()

    Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
        androidx.compose.material3.Text(stringResource(R.string.backup_info), style = t.supporting, color = p.textSecondary)
        NxTextField(
            value = vm.password,
            onValueChange = { vm.password = it },
            label = stringResource(R.string.backup_password),
            visualTransformation = PasswordVisualTransformation(),
            contentDescription = stringResource(R.string.backup_password)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Ds.sm)) {
            NxButton(onClick = { create.launch("prime-math-academy-backup.nxt") }, enabled = ready) {
                Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(Ds.icon))
                androidx.compose.material3.Text(stringResource(R.string.create_backup), style = t.body)
            }
            NxSecondaryButton(onClick = { open.launch(arrayOf("*/*")) }, enabled = ready) {
                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(Ds.icon))
                androidx.compose.material3.Text(stringResource(R.string.restore_backup), style = t.body)
            }
        }
        NxTextButton(onClick = { csv.launch("prime-math-academy-students.csv") }, enabled = !vm.busy) {
            Icon(Icons.Outlined.Upload, contentDescription = null, modifier = Modifier.size(Ds.icon))
            androidx.compose.material3.Text(stringResource(R.string.export_csv), style = t.body)
        }
        androidx.compose.material3.Text(stringResource(R.string.csv_note), style = t.caption, color = p.textSecondary)
        if (vm.busy) {
            androidx.compose.material3.Text(stringResource(R.string.backup_in_progress), style = t.supporting, color = p.textSecondary)
        } else {
            vm.message?.let {
                androidx.compose.material3.Text(stringResource(it), style = t.supporting, color = p.textSecondary)
            }
        }
    }

    vm.pending?.let { d ->
        NxConfirmDialog(
            title = stringResource(R.string.replace_all_title),
            body = stringResource(R.string.replace_all_body) + " " +
                stringResource(R.string.students_count, d.students.size),
            confirmLabel = stringResource(R.string.replace),
            cancelLabel = stringResource(R.string.cancel),
            onConfirm = { vm.restore() },
            onDismiss = { vm.pending = null },
            destructive = true
        )
    }
}
