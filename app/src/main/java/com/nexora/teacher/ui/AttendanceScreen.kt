@file:OptIn(ExperimentalMaterial3Api::class)

package com.nexora.teacher.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.data.local.AttendanceEntity
import com.nexora.teacher.data.local.AttendanceStatus
import com.nexora.teacher.data.local.StudentEntity
import com.nexora.teacher.domain.Calculations
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

internal fun summary(records: List<AttendanceEntity>): String {
    fun n(s: AttendanceStatus) = records.count { it.status == s }
    val p = n(AttendanceStatus.PRESENT)
    val a = n(AttendanceStatus.ABSENT)
    val l = n(AttendanceStatus.LATE)
    val percent = if (p + a + l == 0) "—" else
        "%.0f%%".format(Calculations.attendancePercent(p, l, a))
    return "${tr("Present")} $p • ${tr("Absent")} $a • ${tr("Late")} $l • " +
        "${tr("Leave")} ${n(AttendanceStatus.LEAVE)} • $percent"
}

@Composable
fun AttendanceScreen(vm: SchoolViewModel) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    val students by vm.students.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<Long?>(null) }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var monthly by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf<StudentEntity?>(null) }
    val classId = selected?.takeIf { id -> classes.any { it.id == id } } ?: classes.firstOrNull()?.id

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        if (classId == null) {
            Text(tr("Add a class first"))
            return@Column
        }
        ClassChips(classes, classId, null) { selected = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ picking = true }) { Text(date.toString()) }
            TextButton({ monthly = !monthly }) { Text(tr(if (monthly) "Show daily" else "Show monthly")) }
        }
        val list = students.filter { it.classId == classId }
        if (list.isEmpty()) Text(tr("No students in this class"))
        else if (monthly) {
            val month = date.toString().take(7)
            val records by remember(classId, month) { vm.attendanceMonth(classId, month) }
                .collectAsStateWithLifecycle(emptyList())
            Text("${tr("Month")} $month. ${tr("Tap a student for full history.")}")
            LazyColumn {
                items(list, key = { it.id }) { s ->
                    ListItem(
                        headlineContent = { Text("${s.roll}. ${s.name}") },
                        supportingContent = {
                            Text(summary(records.filter { it.studentId == s.id && it.classId == classId }))
                        },
                        modifier = Modifier.clickable { history = s }
                    )
                }
            }
        } else {
            val day = date.toString()
            val loaded by remember(classId, day) { vm.attendanceDay(classId, day) }
                .collectAsStateWithLifecycle(emptyList())
            // Ignore rows still held from the previously selected class or date.
            val records = loaded.filter { it.classId == classId && it.date == day }
            var marks by remember(classId, day, records) {
                mutableStateOf(records.associate { it.studentId to it.status })
            }
            var saved by remember(classId, day) { mutableStateOf(false) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton({
                    marks = list.associate { it.id to AttendanceStatus.PRESENT }
                    saved = false
                }) { Text(tr("All present")) }
                Button({
                    val items = list.mapNotNull { s ->
                        marks[s.id]?.let { status ->
                            AttendanceEntity(
                                id = records.find { it.studentId == s.id }?.id ?: 0,
                                studentId = s.id, classId = classId, date = day, status = status
                            )
                        }
                    }
                    vm.saveAttendance(items) { saved = true }
                }, enabled = marks.isNotEmpty()) { Text(tr("Save")) }
            }
            Text(if (saved) tr("Saved") else "${tr("Marked")} ${list.count { it.id in marks }}/${list.size}")
            vm.error?.let { Text(tr(it), color = MaterialTheme.colorScheme.error) }
            LazyColumn {
                items(list, key = { it.id }) { s ->
                    Column(Modifier.padding(vertical = 4.dp)) {
                        Text("${s.roll}. ${s.name}")
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            AttendanceStatus.entries.forEach { status ->
                                FilterChip(
                                    marks[s.id] == status,
                                    { marks = marks + (s.id to status); saved = false },
                                    { Text(tr(status.name.lowercase().replaceFirstChar { it.uppercase() })) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (picking) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton({
                    state.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    picking = false
                }) { Text(tr("OK")) }
            }
        ) { DatePicker(state) }
    }

    history?.let { s ->
        val records by remember(s.id) { vm.attendanceHistory(s.id) }
            .collectAsStateWithLifecycle(emptyList())
        AlertDialog(
            onDismissRequest = { history = null },
            title = { Text(s.name) },
            text = {
                Column {
                    Text(summary(records))
                    LazyColumn(Modifier.heightIn(max = 300.dp)) {
                        items(records, key = { it.id }) { Text("${it.date}: ${tr(it.status.name)}") }
                    }
                }
            },
            confirmButton = { TextButton({ history = null }) { Text(tr("Close")) } }
        )
    }
}
