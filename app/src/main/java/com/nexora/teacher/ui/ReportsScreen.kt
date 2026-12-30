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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.R
import com.nexora.teacher.data.local.AttendanceStatus
import com.nexora.teacher.data.local.PaymentMethod
import com.nexora.teacher.domain.FeeStatus
import com.nexora.teacher.domain.ReportLabels
import com.nexora.teacher.domain.Reports
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxCard
import com.nexora.teacher.ui.design.NxDateField
import com.nexora.teacher.ui.design.NxFilterChip
import com.nexora.teacher.ui.design.NxSectionHeader
import com.nexora.teacher.ui.design.NxTextButton
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.format.formatDate
import com.nexora.teacher.ui.format.formatNumber
import java.time.LocalDate

private enum class ReportKind { DAILY, MONTHLY, HISTORY, PAYMENTS, UNPAID, PARTIAL }

@Composable
fun ReportsScreen(vm: SchoolViewModel) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    val students by vm.students.collectAsStateWithLifecycle()
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    var kind by rememberSaveable { mutableStateOf(ReportKind.DAILY) }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var classFilter by rememberSaveable { mutableStateOf<Long?>(null) }
    var historyStudentId by rememberSaveable { mutableStateOf<Long?>(null) }
    var choosingStudent by remember { mutableStateOf(false) }
    val export = rememberPdfExport()

    val p = palette()
    val t = type()
    val valid = runCatching { LocalDate.parse(date) }.isSuccess
    val month = date.take(7)

    val statusLabels = AttendanceStatus.entries.associateWith { statusLabel(it) }
    val methodLabels = PaymentMethod.entries.associateWith { paymentMethodLabel(it) }
    val labels = ReportLabels(
        present = stringResource(R.string.status_present),
        absent = stringResource(R.string.status_absent),
        late = stringResource(R.string.status_late),
        leave = stringResource(R.string.status_leave),
        notMarked = stringResource(R.string.no_records),
        classLabel = stringResource(R.string.class_label),
        total = stringResource(R.string.total_paid),
        payable = stringResource(R.string.payable),
        due = stringResource(R.string.due),
        statusText = { statusLabels[it] ?: it.name },
        methodText = { methodLabels[it] ?: it.name }
    )
    val generatedOn = stringResource(
        R.string.report_generated_on, formatDate(LocalDate.now().toString())
    )

    val scopedClasses = classes.filter { classFilter == null || it.id == classFilter }
    val scopedStudents = students.filter { classFilter == null || it.classId == classFilter }

    val title = stringResource(
        when (kind) {
            ReportKind.DAILY -> R.string.report_daily_title
            ReportKind.MONTHLY -> R.string.report_monthly_title
            ReportKind.HISTORY -> R.string.report_history_title
            ReportKind.PAYMENTS -> R.string.report_payments_title
            ReportKind.UNPAID -> R.string.report_due_title
            ReportKind.PARTIAL -> R.string.report_partial_title
        },
        when (kind) {
            ReportKind.DAILY -> formatDate(date)
            ReportKind.MONTHLY -> month
            ReportKind.HISTORY -> students.find { it.id == historyStudentId }?.name.orEmpty()
            else -> ""
        }
    )

    val lines = when (kind) {
        ReportKind.DAILY -> Reports.daily(date, scopedClasses, scopedStudents, attendance, labels)
        ReportKind.MONTHLY -> Reports.monthly(month, scopedClasses, scopedStudents, attendance, labels)
        ReportKind.HISTORY -> historyStudentId?.let { id ->
            students.find { it.id == id }?.let { Reports.history(it, attendance, labels) }
        }.orEmpty()
        ReportKind.PAYMENTS -> Reports.payments(scopedStudents, payments, labels)
        ReportKind.UNPAID -> Reports.dues(FeeStatus.UNPAID, scopedStudents, payments, labels)
        ReportKind.PARTIAL -> Reports.dues(FeeStatus.PARTIAL, scopedStudents, payments, labels)
    }

    Column(Modifier.fillMaxSize().background(p.bg).padding(horizontal = Ds.screen)) {
        Text(
            stringResource(R.string.reports_title),
            style = t.screenTitle, color = p.textPrimary,
            modifier = Modifier.padding(vertical = Ds.lg)
        )
        NxSectionHeader(stringResource(R.string.report_scope))
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.sm)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Ds.sm)
        ) {
            ReportKind.entries.forEach { k ->
                NxFilterChip(
                    selected = kind == k,
                    onClick = { kind = k },
                    label = stringResource(
                        when (k) {
                            ReportKind.DAILY -> R.string.report_daily
                            ReportKind.MONTHLY -> R.string.report_monthly
                            ReportKind.HISTORY -> R.string.report_student_history
                            ReportKind.PAYMENTS -> R.string.report_payments
                            ReportKind.UNPAID -> R.string.report_due
                            ReportKind.PARTIAL -> R.string.report_partial
                        }
                    )
                )
            }
        }
        if (kind == ReportKind.DAILY || kind == ReportKind.MONTHLY) {
            NxDateField(
                value = date,
                onValueChange = { date = it },
                label = stringResource(R.string.from_date),
                isError = !valid,
                supportingText = if (!valid) stringResource(R.string.error_invalid_date) else null,
                contentDescription = stringResource(R.string.from_date)
            )
        }
        if (kind == ReportKind.HISTORY) {
            NxButton(onClick = { choosingStudent = true }, enabled = students.isNotEmpty()) {
                Text(
                    students.find { it.id == historyStudentId }?.name
                        ?: stringResource(R.string.choose_student),
                    style = t.body, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
        // Class filter
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.sm)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Ds.sm)
        ) {
            NxFilterChip(
                selected = classFilter == null,
                onClick = { classFilter = null },
                label = stringResource(R.string.all_classes)
            )
            classes.forEach { c ->
                NxFilterChip(selected = classFilter == c.id, onClick = { classFilter = c.id }, label = c.name)
            }
        }
        // Preview
        NxSectionHeader(
            stringResource(R.string.report_preview),
            action = {
                Text(
                    stringResource(R.string.report_lines_count, lines.size),
                    style = t.caption, color = p.textSecondary
                )
            }
        )
        NxCard(modifier = Modifier.fillMaxWidth().padding(vertical = Ds.sm)) {
            if (lines.isEmpty()) {
                Text(stringResource(R.string.no_report_data), style = t.body, color = p.textSecondary)
            } else {
                LazyColumn(Modifier.heightIn(max = 260.dp)) {
                    items(lines) {
                        Text(it, style = t.supporting, color = p.textPrimary,
                            modifier = Modifier.padding(vertical = Ds.xs))
                    }
                }
            }
        }
        NxButton(
            onClick = {
                val file = when (kind) {
                    ReportKind.DAILY -> "daily-$date"
                    ReportKind.MONTHLY -> "monthly-$month"
                    ReportKind.HISTORY -> "history-${historyStudentId ?: 0}"
                    ReportKind.PAYMENTS -> "payments"
                    ReportKind.UNPAID -> "unpaid"
                    ReportKind.PARTIAL -> "partial"
                }
                export(file, listOf(title, generatedOn, "") + lines)
            },
            enabled = valid && lines.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.md)
        ) {
            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(Ds.icon))
            Text(stringResource(R.string.export_pdf), style = t.body)
        }
    }

    if (choosingStudent) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { choosingStudent = false },
            containerColor = p.surfaceElevated,
            title = { Text(stringResource(R.string.choose_student), style = t.cardTitle, color = p.textPrimary) },
            text = {
                LazyColumn(Modifier.heightIn(max = 300.dp)) {
                    items(students, key = { it.id }) { s ->
                        val className = classes.find { it.id == s.classId }?.name.orEmpty()
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .padding(vertical = Ds.md)
                                .clickable {
                                    historyStudentId = s.id
                                    choosingStudent = false
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Description, contentDescription = null,
                                tint = p.textSecondary, modifier = Modifier.size(Ds.icon))
                            Text(
                                "$className · ${formatNumber(s.roll)}. ${s.name}",
                                style = t.body, color = p.textPrimary,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = Ds.sm)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                NxTextButton(onClick = { choosingStudent = false }) {
                    Text(stringResource(R.string.cancel), style = t.body)
                }
            }
        )
    }
}
