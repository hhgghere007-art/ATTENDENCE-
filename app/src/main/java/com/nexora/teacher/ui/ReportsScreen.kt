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
import com.nexora.teacher.domain.FeeStatus
import com.nexora.teacher.domain.Reports
import java.time.LocalDate

@Composable
fun ReportsScreen(vm: SchoolViewModel) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    val students by vm.students.collectAsStateWithLifecycle()
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var choosing by remember { mutableStateOf(false) }
    val export = rememberPdfExport()
    val valid = runCatching { LocalDate.parse(date) }.isSuccess
    val month = date.take(7)

    fun save(file: String, title: String, lines: List<String>) =
        export(file, listOf(title, "") + lines.ifEmpty { listOf("No records") })

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(date, { date = it }, label = { Text(tr("Date (YYYY-MM-DD)")) },
            singleLine = true, isError = !valid)
        Button({ save("daily-$date", "Daily attendance $date",
            Reports.daily(date, classes, students, attendance)) }, enabled = valid) { Text(tr("Daily attendance")) }
        Button({ save("monthly-$month", "Monthly attendance $month",
            Reports.monthly(month, classes, students, attendance)) }, enabled = valid) { Text(tr("Monthly attendance")) }
        Button({ choosing = true }, enabled = students.isNotEmpty()) { Text(tr("Student history")) }
        Button({ save("payments", "Total payments",
            Reports.payments(students, payments)) }) { Text(tr("Total payments")) }
        Button({ save("unpaid", "Unpaid students",
            Reports.dues(FeeStatus.UNPAID, students, payments)) }) { Text(tr("Unpaid students")) }
        Button({ save("partial", "Partial payments",
            Reports.dues(FeeStatus.PARTIAL, students, payments)) }) { Text(tr("Partial payments")) }
    }
    if (choosing) {
        AlertDialog(
            onDismissRequest = { choosing = false },
            title = { Text(tr("Choose student")) },
            text = {
                LazyColumn(Modifier.heightIn(max = 300.dp)) {
                    items(students, key = { it.id }) { s ->
                        val className = classes.find { it.id == s.classId }?.name.orEmpty()
                        Text("$className ${s.roll}. ${s.name}", Modifier.fillMaxWidth().clickable {
                            choosing = false
                            save("history-${s.roll}", "Attendance history", Reports.history(s, attendance))
                        }.padding(12.dp))
                    }
                }
            },
            confirmButton = { TextButton({ choosing = false }) { Text(tr("Cancel")) } }
        )
    }
}
