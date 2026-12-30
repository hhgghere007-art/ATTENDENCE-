package com.nexora.teacher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.R
import com.nexora.teacher.data.local.AttendanceStatus
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxCard
import com.nexora.teacher.ui.design.NxDivider
import com.nexora.teacher.ui.design.NxEmptyState
import com.nexora.teacher.ui.design.NxSecondaryButton
import com.nexora.teacher.ui.design.NxSectionHeader
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.format.formatDate
import com.nexora.teacher.ui.format.formatMoney
import com.nexora.teacher.ui.format.formatNumber
import com.nexora.teacher.ui.format.formatToday
import java.time.LocalDate

private data class ActivityItem(val date: String, val text: String)

@Composable
fun DashboardScreen(vm: SchoolViewModel, openTab: (Int) -> Unit) {
    val students by vm.students.collectAsStateWithLifecycle()
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val p = palette()
    val t = type()

    val todayIso = LocalDate.now().toString()
    val today = attendance.filter { it.date == todayIso }
    fun n(s: AttendanceStatus) = today.count { it.status == s }
    val present = n(AttendanceStatus.PRESENT)
    val absent = n(AttendanceStatus.ABSENT)
    val late = n(AttendanceStatus.LATE)
    val leave = n(AttendanceStatus.LEAVE)
    val marked = present + absent + late + leave
    val outstanding = students.sumOf { s ->
        maxOf(0, s.totalPayablePaisa - payments.filter { it.studentId == s.id }.sumOf { it.amountPaisa })
    }
    val received = payments.sumOf { it.amountPaisa }

    fun name(id: Long) = students.find { it.id == id }?.name.orEmpty()
    val recent = (payments.take(5).map {
        ActivityItem(it.date, "${name(it.studentId)} · ${stringResource(R.string.paid)} ${formatMoney(it.amountPaisa)}")
    } + attendance.take(5).map {
        ActivityItem(it.date, "${name(it.studentId)} · ${statusLabel(it.status)}")
    }).sortedByDescending { it.date }.take(5)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(p.bg).padding(horizontal = Ds.screen),
        verticalArrangement = Arrangement.spacedBy(Ds.lg),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = Ds.lg)
    ) {
        // Greeting header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
                val teacher = settings?.teacherName.orEmpty()
                Text(
                    if (teacher.isNotBlank()) stringResource(R.string.dashboard_greeting, teacher)
                    else stringResource(R.string.dashboard_greeting_generic),
                    style = t.screenTitle, color = p.textPrimary
                )
                Text(formatToday(), style = t.supporting, color = p.textSecondary)
            }
        }

        // Today's attendance hero
        item {
            NxCard {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.today_attendance), style = t.sectionTitle, color = p.textPrimary)
                        Text(
                            stringResource(R.string.attendance_marked_of, marked, students.size),
                            style = t.caption, color = p.textSecondary
                        )
                    }
                    // Segmented bar: present / late / absent / leave
                    val total = maxOf(1, marked)
                    val chartDescription = stringResource(
                        R.string.attendance_chart_cd, present, absent, late, leave
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().height(Ds.sm)
                            .clip(RoundedCornerShape(Ds.radiusSm))
                            .background(p.bgSecondary)
                            .semantics { contentDescription = chartDescription }
                    ) {
                        if (present > 0) Box(Modifier.weight(present.toFloat() / total).fillMaxSize().background(p.success))
                        if (late > 0) Box(Modifier.weight(late.toFloat() / total).fillMaxSize().background(p.warning))
                        if (absent > 0) Box(Modifier.weight(absent.toFloat() / total).fillMaxSize().background(p.error))
                        if (leave > 0) Box(Modifier.weight(leave.toFloat() / total).fillMaxSize().background(p.textSecondary))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AttendanceLegend(stringResource(R.string.status_present), present, p.success)
                        AttendanceLegend(stringResource(R.string.status_late), late, p.warning)
                        AttendanceLegend(stringResource(R.string.status_absent), absent, p.error)
                        AttendanceLegend(stringResource(R.string.status_leave), leave, p.textSecondary)
                    }
                    if (marked < students.size) {
                        Text(
                            stringResource(R.string.attendance_unmarked, students.size - marked),
                            style = t.caption, color = p.warning
                        )
                    }
                }
            }
        }

        // Finance band — visually distinct from attendance
        item {
            NxCard {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FinanceStat(
                            label = stringResource(R.string.stat_received),
                            value = formatMoney(received),
                            color = p.success,
                            modifier = Modifier.weight(1f)
                        )
                        FinanceStat(
                            label = stringResource(R.string.stat_outstanding),
                            value = formatMoney(outstanding),
                            color = if (outstanding > 0) p.warning else p.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    NxDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FinanceStat(
                            label = stringResource(R.string.stat_students),
                            value = formatNumber(students.size),
                            color = p.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        FinanceStat(
                            label = stringResource(R.string.stat_present_today),
                            value = formatNumber(present),
                            color = p.success,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Quick actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
                NxSectionHeader(stringResource(R.string.quick_actions))
                Row(horizontalArrangement = Arrangement.spacedBy(Ds.sm)) {
                    NxButton(onClick = { openTab(2) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.AutoMirrored.Outlined.EventNote, contentDescription = null, modifier = Modifier.size(Ds.icon))
                        Text(stringResource(R.string.action_mark_attendance), style = t.caption, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    NxSecondaryButton(onClick = { openTab(1) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(Ds.icon))
                        Text(stringResource(R.string.action_add_student), style = t.caption, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    NxSecondaryButton(onClick = { openTab(3) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(Ds.icon))
                        Text(stringResource(R.string.action_record_payment), style = t.caption, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Recent activity
        item { NxSectionHeader(stringResource(R.string.recent_activity)) }
        if (recent.isEmpty()) {
            item {
                NxEmptyState(
                    title = stringResource(R.string.no_activity_title),
                    body = stringResource(R.string.no_activity_body)
                )
            }
        } else {
            items(recent) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = Ds.xs),
                    horizontalArrangement = Arrangement.spacedBy(Ds.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(formatDate(it.date), style = t.caption, color = p.textSecondary,
                        modifier = Modifier.weight(0.35f))
                    Text(it.text, style = t.body, color = p.textPrimary, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AttendanceLegend(label: String, count: Int, color: androidx.compose.ui.graphics.Color) {
    val t = type()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Ds.xs)) {
        Box(Modifier.size(Ds.sm).clip(RoundedCornerShape(50)).background(color))
        Text("$label ${formatNumber(count)}", style = t.caption, color = color)
    }
}

@Composable
private fun FinanceStat(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    val t = type()
    val p = palette()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
        Text(label, style = t.caption, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = t.numericMedium, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun statusLabel(status: AttendanceStatus): String = stringResource(
    when (status) {
        AttendanceStatus.PRESENT -> R.string.status_present
        AttendanceStatus.ABSENT -> R.string.status_absent
        AttendanceStatus.LATE -> R.string.status_late
        AttendanceStatus.LEAVE -> R.string.status_leave
    }
)
