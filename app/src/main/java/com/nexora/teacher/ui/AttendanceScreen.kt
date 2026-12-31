@file:OptIn(ExperimentalMaterial3Api::class)

package com.nexora.teacher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.R
import com.nexora.teacher.data.local.AttendanceEntity
import com.nexora.teacher.data.local.AttendanceStatus
import com.nexora.teacher.data.local.StudentEntity
import com.nexora.teacher.domain.Calculations
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxDivider
import com.nexora.teacher.ui.design.NxEmptyState
import com.nexora.teacher.ui.design.NxFilterChip
import com.nexora.teacher.ui.design.NxIconButton
import com.nexora.teacher.ui.design.NxSecondaryButton
import com.nexora.teacher.ui.design.NxStatusChip
import com.nexora.teacher.ui.design.NxTextButton
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.format.formatDate
import com.nexora.teacher.ui.format.formatNumber
import com.nexora.teacher.ui.format.formatPercent
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import com.nexora.teacher.ui.tutorial.TutorialTarget
import com.nexora.teacher.ui.tutorial.tutorialAnchor

private fun summaryText(
    records: List<AttendanceEntity>,
    present: String, absent: String, late: String, leave: String
): String {
    fun n(s: AttendanceStatus) = records.count { it.status == s }
    val p = n(AttendanceStatus.PRESENT)
    val a = n(AttendanceStatus.ABSENT)
    val l = n(AttendanceStatus.LATE)
    val percent = if (p + a + l == 0) "—" else formatPercent(Calculations.attendancePercent(p, l, a))
    return "$present $p • $absent $a • $late $l • $leave ${n(AttendanceStatus.LEAVE)} • $percent"
}

@Composable
fun AttendanceScreen(vm: SchoolViewModel) {
    val haptic = LocalHapticFeedback.current
    val classes by vm.classes.collectAsStateWithLifecycle()
    val students by vm.students.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<Long?>(null) }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var monthly by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf<StudentEntity?>(null) }
    val classId = selected?.takeIf { id -> classes.any { it.id == id } } ?: classes.firstOrNull()?.id

    val p = palette()
    val t = type()

    Column(Modifier.fillMaxSize().background(p.bg).padding(horizontal = Ds.screen)) {
        Text(
            stringResource(R.string.attendance_title),
            style = t.screenTitle, color = p.textPrimary,
            modifier = Modifier.padding(vertical = Ds.lg)
        )
        if (classId == null) {
            NxEmptyState(
                title = stringResource(R.string.no_classes_title),
                body = stringResource(R.string.no_classes_body),
                icon = Icons.Outlined.Group
            )
            return@Column
        }
        // Class selector
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Ds.sm)
        ) {
            classes.forEach { c ->
                NxFilterChip(selected = classId == c.id, onClick = { selected = c.id }, label = c.name)
            }
        }
        // Date + mode row
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NxIconButton(
                    onClick = { date = date.minusDays(1) },
                    icon = Icons.Outlined.ChevronLeft,
                    contentDescription = stringResource(R.string.previous_day)
                )
                NxSecondaryButton(onClick = { picking = true }) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(Ds.icon))
                    Text(formatDate(date.toString()), style = t.body)
                }
                NxIconButton(
                    onClick = { date = date.plusDays(1) },
                    icon = Icons.Outlined.ChevronRight,
                    contentDescription = stringResource(R.string.next_day)
                )
            }
            NxTextButton(onClick = { monthly = !monthly }) {
                Text(stringResource(if (monthly) R.string.daily else R.string.monthly), style = t.body)
            }
        }

        val list = students.filter { it.classId == classId }.sortedBy { it.roll }
        if (list.isEmpty()) {
            NxEmptyState(
                title = stringResource(R.string.no_students_in_class),
                body = stringResource(R.string.no_students_in_class_body),
                icon = Icons.Outlined.Group
            )
            return@Column
        }

        if (monthly) {
            val month = date.toString().take(7)
            val records by remember(classId, month) { vm.attendanceMonth(classId, month) }
                .collectAsStateWithLifecycle(emptyList())
            Text(
                stringResource(R.string.monthly_hint),
                style = t.caption, color = p.textSecondary,
                modifier = Modifier.padding(bottom = Ds.sm)
            )
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Ds.lg)) {
                items(list, key = { it.id }) { s ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { history = s }
                            .padding(vertical = Ds.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Ds.md)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
                            Text(
                                "${formatNumber(s.roll)}. ${s.name}",
                                style = t.cardTitle, color = p.textPrimary,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                summaryText(
                                    records.filter { it.studentId == s.id && it.classId == classId },
                                    stringResource(R.string.present_count),
                                    stringResource(R.string.absent_count),
                                    stringResource(R.string.late_count),
                                    stringResource(R.string.leave_count)
                                ),
                                style = t.supporting, color = p.textSecondary,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    NxDivider()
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

            Row(
                modifier = Modifier.fillMaxWidth().tutorialAnchor(TutorialTarget.AttendanceActions),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.marked_count, list.count { it.id in marks }, list.size),
                    style = t.supporting, color = p.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Ds.xs)) {
                    NxTextButton(onClick = {
                        marks = list.associate { it.id to AttendanceStatus.PRESENT }
                        saved = false
                    }) { Text(stringResource(R.string.all_present), style = t.body) }
                    NxTextButton(onClick = { marks = emptyMap(); saved = false }) {
                        Text(stringResource(R.string.clear_marks), style = t.body)
                    }
                }
            }
            vm.error?.let {
                Text(stringResource(it), style = t.supporting, color = p.error,
                    modifier = Modifier.padding(vertical = Ds.xs))
            }
            LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = Ds.sm)) {
                items(list, key = { it.id }) { s ->
                    AttendanceRow(
                        student = s,
                        mark = marks[s.id],
                        onMark = { status ->
                            marks = marks + (s.id to status)
                            saved = false
                        }
                    )
                }
            }
            NxButton(
                onClick = {
                    val items = list.mapNotNull { s ->
                        marks[s.id]?.let { status ->
                            AttendanceEntity(
                                id = records.find { it.studentId == s.id }?.id ?: 0,
                                studentId = s.id, classId = classId, date = day, status = status
                            )
                        }
                    }
                    vm.saveAttendance(items) {
                        saved = true
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                },
                enabled = marks.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().padding(vertical = Ds.md)
            ) {
                Text(
                    if (saved) stringResource(R.string.attendance_saved) else stringResource(R.string.save_attendance),
                    style = t.body
                )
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
                NxTextButton(onClick = {
                    state.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    picking = false
                }) { Text(stringResource(R.string.ok), style = t.body) }
            }
        ) { DatePicker(state) }
    }

    history?.let { s ->
        val records by remember(s.id) { vm.attendanceHistory(s.id) }
            .collectAsStateWithLifecycle(emptyList())
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { history = null },
            containerColor = p.surfaceElevated,
            title = { Text(s.name, style = t.cardTitle, color = p.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.sm)) {
                    Text(
                        summaryText(
                            records,
                            stringResource(R.string.present_count),
                            stringResource(R.string.absent_count),
                            stringResource(R.string.late_count),
                            stringResource(R.string.leave_count)
                        ),
                        style = t.supporting, color = p.textSecondary
                    )
                    if (records.isEmpty()) {
                        Text(stringResource(R.string.no_history), style = t.body, color = p.textSecondary)
                    } else {
                        LazyColumn(Modifier.heightIn(max = 300.dp)) {
                            items(records, key = { it.id }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = Ds.xs),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(formatDate(it.date), style = t.body, color = p.textPrimary)
                                    NxStatusChip(
                                        label = statusLabel(it.status),
                                        color = statusColor(it.status),
                                        softColor = statusSoftColor(it.status)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                NxTextButton(onClick = { history = null }) {
                    Text(stringResource(R.string.close), style = t.body)
                }
            }
        )
    }
}

private fun statusIcon(status: AttendanceStatus): ImageVector = when (status) {
    AttendanceStatus.PRESENT -> Icons.Outlined.Check
    AttendanceStatus.ABSENT -> Icons.Outlined.Close
    AttendanceStatus.LATE -> Icons.Outlined.Schedule
    AttendanceStatus.LEAVE -> Icons.Outlined.EventBusy
}

@Composable
private fun AttendanceRow(
    student: StudentEntity,
    mark: AttendanceStatus?,
    onMark: (AttendanceStatus) -> Unit
) {
    val p = palette()
    val t = type()
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = Ds.sm),
        verticalArrangement = Arrangement.spacedBy(Ds.xs)
    ) {
        Text(
            "${formatNumber(student.roll)}. ${student.name}",
            style = t.cardTitle, color = p.textPrimary,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Ds.xs)
        ) {
            AttendanceStatus.entries.forEach { status ->
                val selected = mark == status
                val color = statusColor(status)
                val soft = statusSoftColor(status)
                val description = stringResource(R.string.cd_mark_status, student.name, statusLabel(status))
                Row(
                    modifier = Modifier.weight(1f)
                        .heightIn(min = Ds.touch)
                        .semantics { contentDescription = description }
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onMark(status)
                        }
                        .background(
                            if (selected) soft else p.surface,
                            androidx.compose.foundation.shape.RoundedCornerShape(Ds.radiusMd)
                        )
                        .padding(horizontal = Ds.xs, vertical = Ds.sm),
                    horizontalArrangement = Arrangement.spacedBy(Ds.xs, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon shape + text label carry the status; colour only reinforces it.
                    Icon(
                        statusIcon(status), contentDescription = null,
                        tint = if (selected) color else p.textSecondary,
                        modifier = Modifier.size(Ds.iconSm)
                    )
                    Text(
                        statusLabel(status),
                        style = t.caption,
                        color = if (selected) color else p.textSecondary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
    NxDivider()
}
