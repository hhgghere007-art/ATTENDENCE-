package com.nexora.teacher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.R
import com.nexora.teacher.data.local.AttendanceStatus
import com.nexora.teacher.data.local.StudentEntity
import com.nexora.teacher.domain.Calculations
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxCard
import com.nexora.teacher.ui.design.NxConfirmDialog
import com.nexora.teacher.ui.design.NxIconButton
import com.nexora.teacher.ui.design.NxSectionHeader
import com.nexora.teacher.ui.design.NxStatusChip
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.format.formatDate
import com.nexora.teacher.ui.format.formatMoney
import com.nexora.teacher.ui.format.formatNumber
import com.nexora.teacher.ui.format.formatPercent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun StudentDetails(
    vm: SchoolViewModel, student: StudentEntity, className: String,
    onEdit: () -> Unit, onBack: () -> Unit
) {
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    val p = palette()
    val t = type()
    var confirmingDelete by remember { mutableStateOf(false) }

    val days = attendance.filter { it.studentId == student.id }
    val paid = payments.filter { it.studentId == student.id }
    val total = paid.sumOf { it.amountPaisa }
    fun n(s: AttendanceStatus) = days.count { it.status == s }
    val present = n(AttendanceStatus.PRESENT)
    val absent = n(AttendanceStatus.ABSENT)
    val late = n(AttendanceStatus.LATE)
    val leave = n(AttendanceStatus.LEAVE)
    val rate = Calculations.attendancePercent(present, late, absent)
    val due = student.totalPayablePaisa - total

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(p.bg).padding(horizontal = Ds.screen),
        verticalArrangement = Arrangement.spacedBy(Ds.lg),
        contentPadding = PaddingValues(vertical = Ds.lg)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NxIconButton(onClick = onBack, icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back))
                Row(horizontalArrangement = Arrangement.spacedBy(Ds.xs)) {
                    NxIconButton(onClick = onEdit, icon = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.cd_edit))
                    NxIconButton(onClick = { confirmingDelete = true }, icon = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.cd_delete), tint = p.error)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
                Text(student.name, style = t.display, color = p.textPrimary)
                Text(
                    listOfNotNull(
                        className.ifBlank { null },
                        "${stringResource(R.string.roll_label)} ${formatNumber(student.roll)}",
                        student.phone
                    ).joinToString(" • "),
                    style = t.body, color = p.textSecondary
                )
            }
        }

        // Attendance summary
        item {
            NxCard {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.attendance_overview), style = t.sectionTitle, color = p.textPrimary)
                        Text(formatPercent(rate), style = t.numericMedium, color = p.accent)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryStat(stringResource(R.string.present_count), present.toLong(), p.success, Modifier.weight(1f))
                        SummaryStat(stringResource(R.string.absent_count), absent.toLong(), p.error, Modifier.weight(1f))
                        SummaryStat(stringResource(R.string.late_count), late.toLong(), p.warning, Modifier.weight(1f))
                        SummaryStat(stringResource(R.string.leave_count), leave.toLong(), p.textSecondary, Modifier.weight(1f))
                    }
                }
            }
        }

        // Payment summary
        item {
            NxCard {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
                    Text(stringResource(R.string.payment_overview), style = t.sectionTitle, color = p.textPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryStat(stringResource(R.string.payable), student.totalPayablePaisa, p.textPrimary, Modifier.weight(1f), money = true)
                        SummaryStat(stringResource(R.string.paid), total, p.success, Modifier.weight(1f), money = true)
                        SummaryStat(
                            if (due < 0) stringResource(R.string.advance) else stringResource(R.string.due),
                            kotlin.math.abs(due), if (due > 0) p.warning else p.textSecondary,
                            Modifier.weight(1f), money = true
                        )
                    }
                }
            }
        }

        // Recent attendance
        item { NxSectionHeader(stringResource(R.string.recent_attendance)) }
        if (days.isEmpty()) {
            item { Text(stringResource(R.string.no_attendance_yet), style = t.supporting, color = p.textSecondary) }
        } else {
            items(days.take(10), key = { it.id }) {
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

        // Recent payments
        item { NxSectionHeader(stringResource(R.string.recent_payments)) }
        if (paid.isEmpty()) {
            item { Text(stringResource(R.string.no_payments_yet), style = t.supporting, color = p.textSecondary) }
        } else {
            items(paid.take(10), key = { it.id }) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = Ds.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(formatMoney(it.amountPaisa), style = t.body, color = p.textPrimary)
                        Text(
                            "${formatDate(it.date)} · ${paymentMethodLabel(it.method)}",
                            style = t.supporting, color = p.textSecondary
                        )
                    }
                }
            }
        }
    }

    if (confirmingDelete) {
        NxConfirmDialog(
            title = stringResource(R.string.error_delete_student, student.name),
            body = stringResource(R.string.error_delete_student_body),
            confirmLabel = stringResource(R.string.delete),
            cancelLabel = stringResource(R.string.cancel),
            onConfirm = { vm.deleteStudent(student) {}; confirmingDelete = false; onBack() },
            onDismiss = { confirmingDelete = false },
            destructive = true
        )
    }
}

@Composable
private fun SummaryStat(
    label: String, value: Long, color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier, money: Boolean = false
) {
    val t = type()
    val p = palette()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
        Text(label, style = t.caption, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            if (money) formatMoney(value) else formatNumber(value),
            style = t.numericMedium, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun statusColor(status: AttendanceStatus): androidx.compose.ui.graphics.Color {
    val p = palette()
    return when (status) {
        AttendanceStatus.PRESENT -> p.success
        AttendanceStatus.ABSENT -> p.error
        AttendanceStatus.LATE -> p.warning
        AttendanceStatus.LEAVE -> p.textSecondary
    }
}

@Composable
internal fun statusSoftColor(status: AttendanceStatus): androidx.compose.ui.graphics.Color {
    val p = palette()
    return when (status) {
        AttendanceStatus.PRESENT -> p.successSoft
        AttendanceStatus.ABSENT -> p.errorSoft
        AttendanceStatus.LATE -> p.warningSoft
        AttendanceStatus.LEAVE -> p.neutralSoft
    }
}

@Composable
internal fun paymentMethodLabel(method: com.nexora.teacher.data.local.PaymentMethod): String = stringResource(
    when (method) {
        com.nexora.teacher.data.local.PaymentMethod.CASH -> R.string.method_cash
        com.nexora.teacher.data.local.PaymentMethod.BKASH -> R.string.method_bkash
        com.nexora.teacher.data.local.PaymentMethod.NAGAD -> R.string.method_nagad
        com.nexora.teacher.data.local.PaymentMethod.BANK -> R.string.method_bank
        com.nexora.teacher.data.local.PaymentMethod.OTHER -> R.string.method_other
    }
)
