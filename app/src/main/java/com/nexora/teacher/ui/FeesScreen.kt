package com.nexora.teacher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nexora.teacher.ui.Lang
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.R
import com.nexora.teacher.data.local.PaymentEntity
import com.nexora.teacher.data.local.PaymentMethod
import com.nexora.teacher.data.local.StudentEntity
import com.nexora.teacher.domain.Calculations
import com.nexora.teacher.domain.FeeStatus
import com.nexora.teacher.domain.Money
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxCard
import com.nexora.teacher.ui.design.NxConfirmDialog
import com.nexora.teacher.ui.design.NxDivider
import com.nexora.teacher.ui.design.NxEmptyState
import com.nexora.teacher.ui.design.NxFilterChip
import com.nexora.teacher.ui.design.NxIconButton
import com.nexora.teacher.ui.design.NxSearchField
import com.nexora.teacher.ui.design.NxSecondaryButton
import com.nexora.teacher.ui.design.NxStatusChip
import com.nexora.teacher.ui.design.NxTextButton
import com.nexora.teacher.ui.design.NxTextField
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.format.formatDate
import com.nexora.teacher.ui.format.formatMoney
import com.nexora.teacher.ui.format.formatMonth
import com.nexora.teacher.ui.format.formatNumber
import com.nexora.teacher.ui.format.normalizeDigits
import java.time.LocalDate
import com.nexora.teacher.ui.tutorial.TutorialTarget
import com.nexora.teacher.ui.tutorial.tutorialAnchor

private fun feeStatusOf(s: StudentEntity, paidAmounts: List<Long>): FeeStatus? =
    if (s.totalPayablePaisa == 0L && paidAmounts.isEmpty()) null
    else Calculations.status(s.totalPayablePaisa, paidAmounts)

@Composable
private fun feeStatusLabel(status: FeeStatus?): String = stringResource(
    when (status) {
        FeeStatus.PAID -> R.string.status_paid
        FeeStatus.PARTIAL -> R.string.status_partial
        FeeStatus.UNPAID -> R.string.status_unpaid
        null -> R.string.no_fee_set
    }
)

@Composable
private fun feeStatusColor(status: FeeStatus?): androidx.compose.ui.graphics.Color {
    val p = palette()
    return when (status) {
        FeeStatus.PAID -> p.success
        FeeStatus.PARTIAL -> p.warning
        FeeStatus.UNPAID -> p.error
        null -> p.textSecondary
    }
}

@Composable
private fun feeStatusSoft(status: FeeStatus?): androidx.compose.ui.graphics.Color {
    val p = palette()
    return when (status) {
        FeeStatus.PAID -> p.successSoft
        FeeStatus.PARTIAL -> p.warningSoft
        FeeStatus.UNPAID -> p.errorSoft
        null -> p.neutralSoft
    }
}

/** Collections for the last six calendar months, from real payment records. */
@Composable
private fun MonthlyCollectionChart(payments: List<PaymentEntity>) {
    val p = palette()
    val t = type()
    val thisMonth = YearMonth.now()
    val months = (5 downTo 0).map { thisMonth.minusMonths(it.toLong()) }
    val sums = payments.groupBy { it.date.take(7) }.mapValues { e -> e.value.sumOf { it.amountPaisa } }
    val values = months.map { sums[it.toString()] ?: 0L }
    val max = (values.maxOrNull() ?: 0L).coerceAtLeast(1L).toFloat()
    val fmt = DateTimeFormatter.ofPattern("MMM", Lang.locale())
    NxCard {
        Text(stringResource(R.string.fees_collection_last6), style = t.sectionTitle, color = p.textPrimary)
        if (values.all { it == 0L }) {
            Text(
                stringResource(R.string.fees_chart_empty),
                style = t.supporting, color = p.textSecondary,
                modifier = Modifier.padding(top = Ds.md)
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = Ds.md),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(Ds.sm)
            ) {
                months.forEachIndexed { i, m ->
                    val value = values[i]
                    val label = m.format(fmt)
                    val cellDescription = stringResource(R.string.fees_month_cd, label, formatMoney(value))
                    Column(
                        modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {
                            contentDescription = cellDescription
                        },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Ds.xs)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(88.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            if (value > 0L) {
                                Box(
                                    Modifier.fillMaxWidth()
                                        .height((88f * value.toFloat() / max).dp)
                                        .clip(RoundedCornerShape(topStart = Ds.radiusSm, topEnd = Ds.radiusSm))
                                        .background(p.accent)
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

@Composable
fun FeesScreen(vm: SchoolViewModel) {
    val students by vm.students.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    var openId by rememberSaveable { mutableStateOf<Long?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("All") }
    var byMonth by rememberSaveable { mutableStateOf(false) }
    val byStudent = payments.groupBy { it.studentId }
    fun paid(s: StudentEntity) = byStudent[s.id].orEmpty().map { it.amountPaisa }

    val p = palette()
    val t = type()

    val open = students.find { it.id == openId }
    if (open != null) {
        BackHandler { openId = null }
        StudentFees(vm, open, byStudent[open.id].orEmpty()) { openId = null }
        return
    }

    val totalPayable = students.sumOf { it.totalPayablePaisa }
    val totalPaid = payments.sumOf { it.amountPaisa }
    val totalDue = students.sumOf { maxOf(0, it.totalPayablePaisa - paid(it).sum()) }

    val shown = students.filter {
        val q = normalizeDigits(query.trim())
        it.name.contains(q, true) || it.roll.toString() == q
    }.filter {
        when (filter) {
            "Due" -> it.totalPayablePaisa > paid(it).sum()
            "Partial" -> feeStatusOf(it, paid(it)) == FeeStatus.PARTIAL
            "Unpaid" -> feeStatusOf(it, paid(it)) == FeeStatus.UNPAID
            "Paid" -> feeStatusOf(it, paid(it)) == FeeStatus.PAID
            else -> true
        }
    }

    Column(Modifier.fillMaxSize().background(p.bg).padding(horizontal = Ds.screen)) {
        Text(
            stringResource(R.string.fees_title),
            style = t.screenTitle, color = p.textPrimary,
            modifier = Modifier.padding(vertical = Ds.lg)
        )
        // Financial summary band
        NxCard(modifier = Modifier.tutorialAnchor(TutorialTarget.FeesSummary)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                FinanceStat(stringResource(R.string.total_payable), formatMoney(totalPayable), p.textPrimary, Modifier.weight(1f))
                FinanceStat(stringResource(R.string.total_paid), formatMoney(totalPaid), p.success, Modifier.weight(1f))
                FinanceStat(stringResource(R.string.total_due), formatMoney(totalDue), if (totalDue > 0) p.warning else p.textSecondary, Modifier.weight(1f))
            }
            if (totalPayable > 0L) {
                val fraction = (minOf(totalPaid, totalPayable).toDouble() / totalPayable.toDouble()).toFloat()
                val collectedDescription = stringResource(
                    R.string.fees_collected_cd, formatNumber((fraction * 100).toInt())
                )
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth().padding(top = Ds.md).height(Ds.sm)
                        .clip(RoundedCornerShape(Ds.radiusSm))
                        .semantics { contentDescription = collectedDescription },
                    color = p.accent,
                    trackColor = p.bgSecondary
                )
            }
        }
        // Mode tabs
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.sm),
            horizontalArrangement = Arrangement.spacedBy(Ds.sm)
        ) {
            NxFilterChip(selected = !byMonth, onClick = { byMonth = false }, label = stringResource(R.string.students_tab))
            NxFilterChip(selected = byMonth, onClick = { byMonth = true }, label = stringResource(R.string.monthly_tab))
        }
        if (byMonth) {
            val grouped = payments.groupBy { it.date.take(7) }.toList().sortedByDescending { it.first }
            if (grouped.isEmpty()) {
                NxEmptyState(
                    title = stringResource(R.string.no_payments_month),
                    icon = Icons.Outlined.Payments
                )
            } else {
                MonthlyCollectionChart(payments)
                LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = Ds.lg)) {
                    items(grouped, key = { it.first }) { (month, list) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(formatMonth(month), style = t.cardTitle, color = p.textPrimary)
                                Text(stringResource(R.string.payment_count, list.size), style = t.supporting, color = p.textSecondary)
                            }
                            Text(formatMoney(list.sumOf { it.amountPaisa }), style = t.numericMedium, color = p.success)
                        }
                        NxDivider()
                    }
                }
            }
            return@Column
        }
        NxSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = stringResource(R.string.search_name_or_roll),
            contentDescription = stringResource(R.string.cd_search)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.sm)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Ds.sm)
        ) {
            listOf("All", "Due", "Partial", "Unpaid", "Paid").forEach { f ->
                NxFilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = stringResource(
                        when (f) {
                            "Due" -> R.string.filter_due
                            "Partial" -> R.string.filter_partial
                            "Unpaid" -> R.string.filter_unpaid
                            "Paid" -> R.string.filter_paid
                            else -> R.string.all
                        }
                    )
                )
            }
        }
        when {
            students.isEmpty() -> NxEmptyState(
                title = stringResource(R.string.no_fees_title),
                body = stringResource(R.string.no_fees_body),
                icon = Icons.Outlined.Payments
            )
            shown.isEmpty() -> NxEmptyState(
                title = stringResource(R.string.no_fees_match),
                icon = Icons.Outlined.Payments
            )
            else -> LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Ds.lg)) {
                items(shown, key = { it.id }) { s ->
                    val amounts = paid(s)
                    val status = feeStatusOf(s, amounts)
                    val due = s.totalPayablePaisa - amounts.sum()
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { vm.error = null; openId = s.id }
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
                                if (due < 0) stringResource(R.string.advance) + " " + formatMoney(-due)
                                else stringResource(R.string.due) + " " + formatMoney(due),
                                style = t.supporting, color = p.textSecondary
                            )
                        }
                        NxStatusChip(
                            label = feeStatusLabel(status),
                            color = feeStatusColor(status),
                            softColor = feeStatusSoft(status)
                        )
                    }
                    NxDivider()
                }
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
    val newPayable = Money.parse(normalizeDigits(payable))
    val export = rememberPdfExport()

    val p = palette()
    val t = type()
    val due = student.totalPayablePaisa - total

    Column(Modifier.fillMaxSize().background(p.bg).padding(horizontal = Ds.screen)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Ds.sm)
        ) {
            NxIconButton(onClick = onBack, icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = stringResource(R.string.cd_back))
            Text(student.name, style = t.screenTitle, color = p.textPrimary,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        NxCard {
            Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    FinanceStat(stringResource(R.string.payable), formatMoney(student.totalPayablePaisa), p.textPrimary, Modifier.weight(1f))
                    FinanceStat(stringResource(R.string.paid), formatMoney(total), p.success, Modifier.weight(1f))
                    FinanceStat(
                        if (due < 0) stringResource(R.string.advance) else stringResource(R.string.due),
                        formatMoney(kotlin.math.abs(due)),
                        if (due > 0) p.warning else p.textSecondary,
                        Modifier.weight(1f)
                    )
                }
                NxDivider()
                Row(horizontalArrangement = Arrangement.spacedBy(Ds.sm), verticalAlignment = Alignment.CenterVertically) {
                    NxTextField(
                        value = payable,
                        onValueChange = { payable = normalizeDigits(it) },
                        label = stringResource(R.string.payable_amount),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        contentDescription = stringResource(R.string.payable_amount)
                    )
                    NxSecondaryButton(
                        onClick = { vm.saveStudent(student.copy(totalPayablePaisa = newPayable!!)) {} },
                        enabled = newPayable != null && newPayable != student.totalPayablePaisa
                    ) {
                        Text(stringResource(R.string.set_payable), style = t.body)
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.payment_history), style = t.sectionTitle, color = p.textPrimary)
            NxButton(onClick = {
                vm.error = null
                editing = PaymentEntity(studentId = student.id, amountPaisa = 0,
                    date = LocalDate.now().toString(), method = PaymentMethod.CASH)
            }) {
                Text(stringResource(R.string.add_payment), style = t.body)
            }
        }
        vm.error?.let {
            Text(stringResource(it), style = t.supporting, color = p.error,
                modifier = Modifier.padding(bottom = Ds.sm))
        }
        if (history.isEmpty()) {
            NxEmptyState(
                title = stringResource(R.string.no_payment_history),
                icon = Icons.Outlined.Payments
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Ds.lg)) {
                items(history, key = { it.id }) { payment ->
                    val receiptLines = listOf(
                        stringResource(R.string.receipt) + " #${payment.id}",
                        "",
                        "${stringResource(R.string.student_name)}: ${student.name} " +
                            "(${stringResource(R.string.roll_label)} ${student.roll})",
                        "${stringResource(R.string.payment_date)}: ${payment.date}",
                        "${stringResource(R.string.amount_taka)}: ${formatMoney(payment.amountPaisa)}",
                        "${stringResource(R.string.payment_method)}: ${payment.method}",
                        "${stringResource(R.string.description)}: ${payment.description}",
                        "${stringResource(R.string.remaining_balance)}: " +
                            if (due < 0) "${stringResource(R.string.advance)} ${formatMoney(-due)}"
                            else "${stringResource(R.string.due)} ${formatMoney(due)}"
                    )
                    val rowDescription = stringResource(R.string.cd_payment_row, formatMoney(payment.amountPaisa))
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { vm.error = null; editing = payment }
                            .semantics { contentDescription = rowDescription }
                            .padding(vertical = Ds.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Ds.sm)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
                            Text(formatMoney(payment.amountPaisa), style = t.cardTitle, color = p.textPrimary)
                            Text(
                                "${formatDate(payment.date)} · ${paymentMethodLabel(payment.method)}" +
                                    if (payment.description.isNotBlank()) " · ${payment.description}" else "",
                                style = t.supporting, color = p.textSecondary,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        NxIconButton(
                            onClick = { export("receipt-${payment.id}", receiptLines) },
                            icon = Icons.Outlined.Receipt,
                            contentDescription = stringResource(R.string.cd_receipt, formatMoney(payment.amountPaisa))
                        )
                        NxIconButton(
                            onClick = { deleting = payment },
                            icon = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = p.error
                        )
                    }
                    NxDivider()
                }
            }
        }
    }

    editing?.let { item ->
        PaymentFormSheet(vm, item, student, totalPaid = total, onClose = { editing = null })
    }
    deleting?.let { payment ->
        NxConfirmDialog(
            title = stringResource(R.string.delete_payment_title, formatMoney(payment.amountPaisa)),
            body = formatDate(payment.date),
            confirmLabel = stringResource(R.string.delete),
            cancelLabel = stringResource(R.string.cancel),
            onConfirm = { vm.deletePayment(payment.id); deleting = null },
            onDismiss = { deleting = null },
            destructive = true
        )
    }
}

@Composable
private fun FinanceStat(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val t = type()
    val p = palette()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
        Text(label, style = t.caption, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = t.numericMedium, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentFormSheet(
    vm: SchoolViewModel,
    item: PaymentEntity,
    student: StudentEntity,
    totalPaid: Long,
    onClose: () -> Unit
) {
    val p = palette()
    val t = type()
    var amount by remember(item) {
        mutableStateOf(if (item.amountPaisa > 0) Money.plain(item.amountPaisa) else "")
    }
    var date by remember(item) { mutableStateOf(item.date) }
    var note by remember(item) { mutableStateOf(item.description) }
    var method by remember(item) { mutableStateOf(item.method) }
    val paisa = Money.parse(normalizeDigits(amount))?.takeIf { it > 0 }
    val validDate = runCatching { LocalDate.parse(date) }.isSuccess
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Remaining balance preview after this payment (editing replaces the old amount).
    val basePaid = totalPaid - if (item.id != 0L) item.amountPaisa else 0L
    val remaining = student.totalPayablePaisa - basePaid - (paisa ?: 0L)

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        containerColor = p.surfaceElevated
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Ds.xl).padding(bottom = Ds.xl)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Ds.md)
        ) {
            Text(
                stringResource(if (item.id == 0L) R.string.add_payment else R.string.edit_payment),
                style = t.screenTitle, color = p.textPrimary
            )
            Text(student.name, style = t.supporting, color = p.textSecondary)
            NxTextField(
                value = amount,
                onValueChange = { amount = normalizeDigits(it) },
                label = stringResource(R.string.amount_taka),
                isError = amount.isNotEmpty() && paisa == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                contentDescription = stringResource(R.string.amount_taka)
            )
            NxTextField(
                value = date,
                onValueChange = { date = it },
                label = stringResource(R.string.payment_date),
                isError = !validDate,
                supportingText = if (!validDate) stringResource(R.string.error_invalid_date) else null,
                contentDescription = stringResource(R.string.payment_date)
            )
            Text(stringResource(R.string.payment_method), style = t.caption, color = p.textSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Ds.sm)
            ) {
                PaymentMethod.entries.forEach { m ->
                    NxFilterChip(selected = method == m, onClick = { method = m }, label = paymentMethodLabel(m))
                }
            }
            NxTextField(
                value = note,
                onValueChange = { note = it },
                label = stringResource(R.string.description),
                singleLine = false,
                contentDescription = stringResource(R.string.description)
            )
            if (paisa != null) {
                Text(
                    stringResource(R.string.remaining_after, formatMoney(remaining)),
                    style = t.supporting, color = p.textSecondary
                )
            }
            vm.error?.let {
                Text(stringResource(it), style = t.supporting, color = p.error)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Ds.sm)) {
                NxButton(
                    onClick = {
                        vm.savePayment(item.copy(amountPaisa = paisa!!, date = date,
                            method = method, description = note.trim())) { onClose() }
                    },
                    enabled = paisa != null && validDate,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.save), style = t.body)
                }
                NxTextButton(onClick = onClose) {
                    Text(stringResource(R.string.cancel), style = t.body)
                }
            }
        }
    }
}
