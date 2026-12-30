package com.nexora.teacher.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.data.local.StudentEntity
import com.nexora.teacher.domain.Money

@Composable
fun StudentDetails(
    vm: SchoolViewModel, student: StudentEntity, className: String,
    onEdit: () -> Unit, onBack: () -> Unit
) {
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    val days = attendance.filter { it.studentId == student.id }
    val paid = payments.filter { it.studentId == student.id }
    val total = paid.sumOf { it.amountPaisa }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        item {
            Row {
                TextButton(onBack) { Text(tr("Back")) }
                TextButton(onEdit) { Text(tr("Edit")) }
            }
            Text(student.name, style = MaterialTheme.typography.titleLarge)
            Text("$className • ${tr("Roll")} ${student.roll}")
            student.phone?.let { Text(it) }
            Text(tr("Fees"), style = MaterialTheme.typography.titleMedium)
            Text("${tr("Payable")} ${Money.format(student.totalPayablePaisa)} • ${tr("Paid")} ${Money.format(total)}")
            Text(balance(student.totalPayablePaisa - total))
        }
        items(paid) { Text("${it.date}  ${Money.format(it.amountPaisa)}  ${tr(it.method.name)}") }
        item {
            Text(tr("Attendance"), style = MaterialTheme.typography.titleMedium)
            Text(summary(days))
        }
        items(days) { Text("${it.date}: ${tr(it.status.name)}") }
    }
}
