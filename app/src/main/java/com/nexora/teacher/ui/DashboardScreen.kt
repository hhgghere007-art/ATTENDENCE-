package com.nexora.teacher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.R
import com.nexora.teacher.data.local.AttendanceStatus
import com.nexora.teacher.domain.Calculations
import com.nexora.teacher.ui.Lang
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxCard
import com.nexora.teacher.ui.design.NxDivider
import com.nexora.teacher.ui.design.NxSecondaryButton
import com.nexora.teacher.ui.design.NxSectionHeader
import com.nexora.teacher.ui.design.PmaLogo
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.format.formatDate
import com.nexora.teacher.ui.format.formatMoney
import com.nexora.teacher.ui.format.formatNumber
import com.nexora.teacher.ui.format.formatPercent
import com.nexora.teacher.ui.format.formatToday
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.nexora.teacher.ui.tutorial.TutorialTarget
import com.nexora.teacher.ui.tutorial.tutorialAnchor

private data class ActivityItem(val date: String, val text: String)

/** One day of the 7-day trend. [rate] is null when nothing was marked that day. */
private data class WeekDay(val day: LocalDate, val rate: Float?)

/**
 * Teacher home. Every figure is computed from the local Room data supplied by [SchoolViewModel];
 * with zero students the screen shows guidance instead of zero-filled charts.
 */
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

    val totalPayable = students.sumOf { it.totalPayablePaisa }
    val received = payments.sumOf { it.amountPaisa }
    val outstanding = students.sumOf { s ->
        maxOf(0L, s.totalPayablePaisa - payments.filter { it.studentId == s.id }.sumOf { it.amountPaisa })
    }
    val collectedFraction = if (totalPayable > 0L) {
        (minOf(received, totalPayable).toDouble() / totalPayable.toDouble()).toFloat()
    } else 0f

    // Pending work, computed from the same Room data as the figures above.
    val paidByStudent = payments.groupBy { it.studentId }.mapValues { e -> e.value.sumOf { it.amountPaisa } }
    val studentsWithDues = students.count { s -> s.totalPayablePaisa > (paidByStudent[s.id] ?: 0L) }
    val unmarked = if (students.isEmpty()) 0 else maxOf(0, students.size - marked)

    // Last 7 days, oldest first. Late counts as attended and leave is excluded (see Calculations).
    val attendanceByDate = attendance.groupBy { it.date }
    val week = (6 downTo 0).map { back ->
        val day = LocalDate.now().minusDays(back.toLong())
        val rows = attendanceByDate[day.toString()].orEmpty()
        val pr = rows.count { it.status == AttendanceStatus.PRESENT }
        val lt = rows.count { it.status == AttendanceStatus.LATE }
        val ab = rows.count { it.status == AttendanceStatus.ABSENT }
        WeekDay(day, if (pr + lt + ab == 0) null else (Calculations.attendancePercent(pr, lt, ab) / 100.0).toFloat())
    }

    fun name(id: Long) = students.find { it.id == id }?.name.orEmpty()
    val recent = (payments.take(5).map {
        ActivityItem(it.date, "${name(it.studentId)} · ${stringResource(R.string.paid)} ${formatMoney(it.amountPaisa)}")
    } + attendance.take(5).map {
        ActivityItem(it.date, "${name(it.studentId)} · ${statusLabel(it.status)}")
    }).sortedByDescending { it.date }.take(5)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(p.bg),
        contentPadding = PaddingValues(horizontal = Ds.screen, vertical = Ds.lg),
        verticalArrangement = Arrangement.spacedBy(Ds.lg)
    ) {
        // Greeting and date. The mark stays small: it identifies the app without decorating the page.
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.xs), modifier = Modifier.weight(1f)) {
                    val teacher = settings?.teacherName.orEmpty()
                    Text(
                        if (teacher.isNotBlank()) stringResource(R.string.dashboard_greeting, teacher)
                        else stringResource(R.string.dashboard_greeting_generic),
                        style = t.screenTitle, color = p.textPrimary,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(formatToday(), style = t.supporting, color = p.textSecondary)
                }
                PmaLogo(size = 40.dp)
            }
        }

        // Students: a single tappable row, not a repeated stat card.
        item(key = "students") {
            NxCard(
                modifier = Modifier.tutorialAnchor(TutorialTarget.DashboardOverview),
                onClick = { openTab(1) },
                contentDescription = "${stringResource(R.string.dash_students)} ${formatNumber(students.size)}"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
                        Text(stringResource(R.string.dash_students), style = t.caption, color = p.textSecondary)
                        Text(formatNumber(students.size), style = t.numericDisplay, color = p.textPrimary)
                    }
                    Icon(
                        Icons.Outlined.ChevronRight, contentDescription = null,
                        tint = p.textSecondary, modifier = Modifier.size(Ds.iconLg)
                    )
                }
            }
        }

        // Pending work: only shown when it is true, so an empty list never reads as "all clear".
        if (students.isNotEmpty() && unmarked == 0 && studentsWithDues == 0) {
            item(key = "all_clear") {
                NxCard {
                    Text(stringResource(R.string.dash_all_clear), style = t.body, color = p.textPrimary)
                }
            }
        } else if (unmarked > 0 || studentsWithDues > 0) {
            item(key = "attention") {
                NxCard {
                    NxSectionHeader(stringResource(R.string.dash_attention))
                    if (unmarked > 0) {
                        AttentionRow(stringResource(R.string.dash_unmarked_today, formatNumber(unmarked))) { openTab(2) }
                    }
                    if (studentsWithDues > 0) {
                        if (unmarked > 0) NxDivider()
                        AttentionRow(stringResource(R.string.dash_students_dues, formatNumber(studentsWithDues))) { openTab(3) }
                    }
                }
            }
        }

        if (students.isEmpty()) {
            item(key = "first_run") {
                NxCard {
                    Text(stringResource(R.string.dash_no_students_title), style = t.cardTitle, color = p.textPrimary)
                    Text(
                        stringResource(R.string.dash_no_students_body),
                        style = t.supporting, color = p.textSecondary,
                        modifier = Modifier.padding(top = Ds.xs, bottom = Ds.md)
                    )
                    NxSecondaryButton(onClick = { openTab(4) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.dash_next_steps), style = t.body)
                    }
                }
            }
        }

        // Today's attendance: the main operational figure, with a real segmented bar.
        item(key = "attendance") {
            NxCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.today_attendance), style = t.sectionTitle, color = p.textPrimary)
                    Text(
                        stringResource(R.string.attendance_marked_of, marked, students.size),
                        style = t.caption, color = p.textSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.padding(top = Ds.md)
                ) {
                    Text(formatNumber(present), style = t.numericDisplay, color = p.success)
                    Text(
                        " / ${formatNumber(students.size)}",
                        style = t.body, color = p.textSecondary,
                        modifier = Modifier.padding(bottom = Ds.xs)
                    )
                }
                Text(
                    stringResource(R.string.status_present),
                    style = t.caption, color = p.textSecondary
                )
                if (marked > 0) {
                    val total = maxOf(1, marked)
                    val chartDescription = stringResource(
                        R.string.attendance_chart_cd, present, absent, late, leave
                    )
                    Row(
                        modifier = Modifier.padding(top = Ds.md).fillMaxWidth().height(Ds.sm)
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
                        modifier = Modifier.fillMaxWidth().padding(top = Ds.sm),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AttendanceLegend(stringResource(R.string.status_present), present, p.success)
                        AttendanceLegend(stringResource(R.string.status_late), late, p.warning)
                        AttendanceLegend(stringResource(R.string.status_absent), absent, p.error)
                        AttendanceLegend(stringResource(R.string.status_leave), leave, p.textSecondary)
                    }
                } else {
                    Text(
                        stringResource(R.string.dash_today_empty),
                        style = t.supporting, color = p.textSecondary,
                        modifier = Modifier.padding(top = Ds.md)
                    )
                }
                if (students.isNotEmpty() && marked < students.size) {
                    Text(
                        stringResource(R.string.attendance_unmarked, students.size - marked),
                        style = t.caption, color = p.warning,
                        modifier = Modifier.padding(top = Ds.sm)
                    )
                }
                NxButton(
                    onClick = { openTab(2) },
                    modifier = Modifier.fillMaxWidth().padding(top = Ds.lg)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.EventNote, contentDescription = null, modifier = Modifier.size(Ds.icon))
                    Text(stringResource(R.string.action_mark_attendance), style = t.body)
                }
            }
        }

        // Seven-day attendance trend. Each bar is the real presence rate for that day.
        item(key = "trend") {
            NxCard {
                NxSectionHeader(stringResource(R.string.dash_week_title))
                if (week.all { it.rate == null }) {
                    Text(
                        stringResource(R.string.dash_week_empty),
                        style = t.supporting, color = p.textSecondary,
                        modifier = Modifier.padding(top = Ds.md)
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = Ds.md),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(Ds.sm)
                    ) {
                        week.forEach { d ->
                            val label = d.day.format(DateTimeFormatter.ofPattern("EEE", Lang.locale()))
                            val pctText = d.rate?.let { formatPercent(it * 100.0) }
                                ?: stringResource(R.string.dash_not_marked)
                            val cellDescription = stringResource(R.string.dash_week_day_cd, label, pctText)
                            Column(
                                modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {
                                    contentDescription = cellDescription
                                },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(Ds.xs)
                            ) {
                                Text(
                                    d.rate?.let { pctText } ?: "–",
                                    style = t.caption, color = p.textSecondary,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(72.dp)
                                        .clip(RoundedCornerShape(Ds.radiusSm))
                                        .background(p.bgSecondary),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    d.rate?.let { r ->
                                        Box(
                                            Modifier.fillMaxWidth().height((72f * r).dp)
                                                .background(if (d.day == LocalDate.now()) p.accent else p.brand)
                                        )
                                    }
                                }
                                Text(
                                    label, style = t.caption, color = p.textSecondary,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fees: collection progress from real payments against payable totals.
        item(key = "fees") {
            NxCard {
                Text(stringResource(R.string.nav_fees), style = t.sectionTitle, color = p.textPrimary)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = Ds.md),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
                        Text(stringResource(R.string.dash_collected), style = t.caption, color = p.textSecondary)
                        Text(
                            formatMoney(received), style = t.numericMedium, color = p.success,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(Modifier.width(Ds.hairline).height(44.dp).background(p.border))
                    Column(
                        Modifier.weight(1f).padding(start = Ds.lg),
                        verticalArrangement = Arrangement.spacedBy(Ds.xs)
                    ) {
                        Text(stringResource(R.string.dash_outstanding), style = t.caption, color = p.textSecondary)
                        Text(
                            formatMoney(outstanding),
                            style = t.numericMedium,
                            color = if (outstanding > 0L) p.warning else p.textPrimary,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (totalPayable > 0L) {
                    val pct = (collectedFraction * 100).toInt()
                    val rateDescription = stringResource(
                        R.string.dash_collection_rate, formatNumber(pct), formatMoney(totalPayable)
                    )
                    LinearProgressIndicator(
                        progress = { collectedFraction },
                        modifier = Modifier.fillMaxWidth().padding(top = Ds.lg).height(Ds.sm)
                            .clip(RoundedCornerShape(Ds.radiusSm))
                            .semantics { contentDescription = rateDescription },
                        color = p.accent,
                        trackColor = p.bgSecondary
                    )
                    Text(
                        rateDescription,
                        style = t.caption, color = p.textSecondary,
                        modifier = Modifier.padding(top = Ds.sm)
                    )
                } else {
                    Text(
                        stringResource(R.string.dash_no_payable),
                        style = t.supporting, color = p.textSecondary,
                        modifier = Modifier.padding(top = Ds.md)
                    )
                }
                NxSecondaryButton(
                    onClick = { openTab(3) },
                    modifier = Modifier.fillMaxWidth().padding(top = Ds.lg)
                ) {
                    Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(Ds.icon))
                    Text(stringResource(R.string.action_record_payment), style = t.body)
                }
            }
        }

        // Quick actions: three equal targets for the most frequent tasks.
        item(key = "quick") {
            Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
                NxSectionHeader(stringResource(R.string.quick_actions))
                Row(horizontalArrangement = Arrangement.spacedBy(Ds.sm)) {
                    NxSecondaryButton(onClick = { openTab(1) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(Ds.icon))
                        Text(stringResource(R.string.action_add_student), style = t.caption, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    NxSecondaryButton(onClick = { openTab(4) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.Group, contentDescription = null, modifier = Modifier.size(Ds.icon))
                        Text(stringResource(R.string.nav_more), style = t.caption, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Recent activity: a single list surface, newest first, real records only.
        item(key = "recent_header") {
            NxSectionHeader(stringResource(R.string.recent_activity))
        }
        if (recent.isEmpty()) {
            item(key = "recent_empty") {
                NxCard {
                    Text(stringResource(R.string.no_activity_title), style = t.cardTitle, color = p.textPrimary)
                    Text(
                        stringResource(R.string.no_activity_body),
                        style = t.supporting, color = p.textSecondary,
                        modifier = Modifier.padding(top = Ds.xs)
                    )
                }
            }
        } else {
            item(key = "recent_list") {
                NxCard {
                    recent.forEachIndexed { index, entry ->
                        if (index > 0) NxDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.sm),
                            horizontalArrangement = Arrangement.spacedBy(Ds.md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                formatDate(entry.date), style = t.caption, color = p.textSecondary,
                                modifier = Modifier.width(96.dp),
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                entry.text, style = t.body, color = p.textPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttentionRow(text: String, onClick: () -> Unit) {
    val p = palette()
    val t = type()
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = Ds.touch)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text, style = t.body, color = p.textPrimary, modifier = Modifier.weight(1f))
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = p.textSecondary, modifier = Modifier.size(Ds.iconLg))
    }
}

@Composable
private fun AttendanceLegend(label: String, count: Int, color: androidx.compose.ui.graphics.Color) {
    val t = type()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Ds.xs)) {
        Box(Modifier.size(Ds.sm).clip(RoundedCornerShape(50)).background(color))
        Text("$label ${formatNumber(count)}", style = t.caption, color = palette().textPrimary)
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
