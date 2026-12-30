package com.nexora.teacher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.data.local.PaymentEntity
import com.nexora.teacher.data.local.PaymentMethod
import com.nexora.teacher.data.local.StudentEntity
import com.nexora.teacher.domain.Calculations
import com.nexora.teacher.domain.Money
import java.time.LocalDate

private fun monthly(payments: List<PaymentEntity>) = payments.groupBy { it.date.take(7) }
    .toList().sortedByDescending { it.first }
    .map { (month, list) -> "$month: ${Money.format(list.sumOf { it.amountPaisa })} (${list.size})" }

private fun state(s: StudentEntity, paid: List<Long>): String =
    if (s.totalPayablePaisa == 0L && paid.isEmpty()) "No fee set"
    else Calculations.status(s.totalPayablePaisa, paid).name

internal fun balance(due: Long) =
    if (due < 0) "${tr("Advance")} ${Money.format(-due)}" else "${tr("Due")} ${Money.format(due)}"

@Composable
fun FeesScreen(vm: SchoolViewModel) {
    val students by vm.students.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    var openId by remember { mutableStateOf<Long?>(null) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var byMonth by remember { mutableStateOf(false) }
    val byStudent = payments.groupBy { it.studentId }
    fun paid(s: StudentEntity) = byStudent[s.id].orEmpty().map { it.amountPaisa }

    val open = students.find { it.id == openId }
    if (open != null) {
        BackHandler { openId = null }
        StudentFees(vm, open, byStudent[open.id].orEmpty()) { openId = null }
        return
    }

    val shown = students.filter {
        it.name.contains(query.trim(), true) || it.roll.toString() == query.trim()
    }.filter {
        when (filter) {
            "Due" -> it.totalPayablePaisa > paid(it).sum()
            "Partial", "Unpaid" -> state(it, paid(it)) == filter.uppercase()
            else -> true
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("${tr("Received")} ${Money.format(payments.sumOf { it.amountPaisa })}")
        Text("${tr("Outstanding")} ${Money.format(students.sumOf {
            maxOf(0, it.totalPayablePaisa - paid(it).sum())
        })}")
        TextButton({ byMonth = !byMonth }) { Text(tr(if (byMonth) "Show students" else "Monthly records")) }
        if (byMonth) {
            LazyColumn { items(monthly(payments)) { Text(it, Modifier.padding(vertical = 8.dp)) } }
            return@Column
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
            label = { Text(tr("Search name or roll")) }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Due", "Partial", "Unpaid").forEach { f ->
                FilterChip(filter == f, { filter = f }, { Text(tr(f)) })
            }
        }
        LazyColumn {
            items(shown, key = { it.id }) { s ->
                ListItem(
                    headlineContent = { Text("${s.roll}. ${s.name}") },
                    supportingContent = {
                        Text("${tr(state(s, paid(s)))} • ${balance(s.totalPayablePaisa - paid(s).sum())}")
                    },
                    modifier = Modifier.clickable { vm.error = null; openId = s.id }
                )
            }
        }
    }
}

@Composable
private fun StudentFees(
    vm: SchoolViewModel, student: StudentEntity, history: List<PaymentEntity>, onBack: () -> Unit
) {
    var payable by remember(student.id) { mutableStateOf(Money.plain(student.totalPayablePaisa)) }
    var editing by remember { mutableStateOf<PaymentEntity?>(null) }
    var deleting by remember { mutableStateOf<PaymentEntity?>(null) }
    val total = history.sumOf { it.amountPaisa }
    val newPayable = Money.parse(payable)
    val export = rememberPdfExport()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onBack) { Text(tr("Back")) }
        Text(student.name, style = MaterialTheme.typography.titleLarge)
        Text("${tr("Payable")} ${Money.format(student.totalPayablePaisa)} • ${tr("Paid")} ${Money.format(total)}")
        Text(balance(student.totalPayablePaisa - total))
        OutlinedTextField(payable, { payable = it }, label = { Text(tr("Total payable")) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                { vm.saveStudent(student.copy(totalPayablePaisa = newPayable!!)) {} },
                enabled = newPayable != null && newPayable != student.totalPayablePaisa
            ) { Text(tr("Set payable")) }
            Button({
                vm.error = null
                editing = PaymentEntity(studentId = student.id, amountPaisa = 0,
                    date = LocalDate.now().toString(), method = PaymentMethod.CASH)
            }) { Text(tr("Add payment")) }
        }
        vm.error?.let { Text(tr(it), color = MaterialTheme.colorScheme.error) }
        LazyColumn {
            items(monthly(history)) { Text(it) }
            items(history, key = { it.id }) { p ->
                ListItem(
                    headlineContent = { Text("${Money.format(p.amountPaisa)} • ${tr(p.method.name)}") },
                    supportingContent = { Text("${p.date} ${p.description}") },
                    trailingContent = {
                        Row {
                            TextButton({
                                export("receipt-${p.id}", listOf(
                                    "NEXORA TEACHER - Payment receipt", "", "Receipt no: ${p.id}",
                                    "Student: ${student.name} (Roll ${student.roll})", "Date: ${p.date}",
                                    "Amount: ${Money.format(p.amountPaisa)}", "Method: ${p.method}",
                                    "Description: ${p.description}",
                                    "Remaining: ${balance(student.totalPayablePaisa - total)}"
                                ))
                            }) { Text(tr("Receipt")) }
                            TextButton({ deleting = p }) { Text(tr("Delete")) }
                        }
                    },
                    modifier = Modifier.clickable { vm.error = null; editing = p }
                )
            }
        }
    }

    editing?.let { item ->
        var amount by remember(item) {
            mutableStateOf(if (item.amountPaisa > 0) Money.plain(item.amountPaisa) else "")
        }
        var date by remember(item) { mutableStateOf(item.date) }
        var note by remember(item) { mutableStateOf(item.description) }
        var method by remember(item) { mutableStateOf(item.method) }
        val paisa = Money.parse(amount)?.takeIf { it > 0 }
        val validDate = runCatching { LocalDate.parse(date) }.isSuccess
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(tr("Payment")) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(amount, { amount = it }, label = { Text(tr("Amount (৳)")) },
                        singleLine = true, isError = amount.isNotEmpty() && paisa == null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(date, { date = it }, label = { Text(tr("Date (YYYY-MM-DD)")) },
                        singleLine = true, isError = !validDate)
                    OutlinedTextField(note, { note = it }, label = { Text(tr("Description")) })
                    Row(Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaymentMethod.entries.forEach { m ->
                            FilterChip(method == m, { method = m }, { Text(tr(m.name)) })
                        }
                    }
                    vm.error?.let { Text(tr(it), color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton({
                    vm.savePayment(item.copy(amountPaisa = paisa!!, date = date,
                        method = method, description = note.trim())) { editing = null }
                }, enabled = paisa != null && validDate) { Text(tr("Save")) }
            },
            dismissButton = { TextButton({ editing = null }) { Text(tr("Cancel")) } }
        )
    }
    deleting?.let { p ->
        ConfirmDelete("${tr("Delete payment of")} ${Money.format(p.amountPaisa)} (${p.date})?",
            { vm.deletePayment(p.id); deleting = null }, { deleting = null })
    }
}
