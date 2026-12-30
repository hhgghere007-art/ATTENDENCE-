package com.nexora.teacher.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.data.local.AttendanceStatus
import com.nexora.teacher.domain.Money
import java.time.LocalDate

@Composable
fun DashboardScreen(vm: SchoolViewModel, openTab: (Int) -> Unit) {
    val students by vm.students.collectAsStateWithLifecycle()
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val today = attendance.filter { it.date == LocalDate.now().toString() }
    fun n(s: AttendanceStatus) = today.count { it.status == s }
    val outstanding = students.sumOf { s ->
        maxOf(0, s.totalPayablePaisa - payments.filter { it.studentId == s.id }.sumOf { it.amountPaisa })
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${tr("Welcome")}, ${settings?.teacherName.orEmpty()}", style = MaterialTheme.typography.titleLarge)
        listOf(
            "Total students" to "${students.size}",
            "Present today" to "${n(AttendanceStatus.PRESENT)}",
            "Absent today" to "${n(AttendanceStatus.ABSENT)}",
            "Late today" to "${n(AttendanceStatus.LATE)}",
            "Money received" to Money.format(payments.sumOf { it.amountPaisa }),
            "Outstanding due" to Money.format(outstanding)
        ).forEach { (label, value) ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tr(label))
                    Text(value, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({ openTab(1) }) { Text(tr("Students")) }
            Button({ openTab(2) }) { Text(tr("Attendance")) }
            Button({ openTab(3) }) { Text(tr("Payment")) }
        }
        Text(tr("Recent activity"), style = MaterialTheme.typography.titleMedium)
        fun name(id: Long) = students.find { it.id == id }?.name.orEmpty()
        val recent = payments.take(5).map {
            it.date to "${name(it.studentId)} ${tr("paid")} ${Money.format(it.amountPaisa)}"
        } + attendance.take(5).map { it.date to "${name(it.studentId)}: ${tr(it.status.name)}" }
        if (recent.isEmpty()) Text(tr("Nothing yet"))
        recent.sortedByDescending { it.first }.take(5).forEach { Text("${it.first}  ${it.second}") }
    }
}
