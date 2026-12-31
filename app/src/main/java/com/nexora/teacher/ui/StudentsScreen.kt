package com.nexora.teacher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.automirrored.outlined.Sort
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
import com.nexora.teacher.data.local.StudentEntity
import com.nexora.teacher.domain.Validation
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxConfirmDialog
import com.nexora.teacher.ui.design.NxDivider
import com.nexora.teacher.ui.design.NxEmptyState
import com.nexora.teacher.ui.design.NxFilterChip
import com.nexora.teacher.ui.design.NxIconButton
import com.nexora.teacher.ui.design.NxSearchField
import com.nexora.teacher.ui.design.NxTextButton
import com.nexora.teacher.ui.design.NxTextField
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.format.formatNumber
import com.nexora.teacher.ui.format.normalizeDigits
import com.nexora.teacher.ui.tutorial.TutorialTarget
import com.nexora.teacher.ui.tutorial.tutorialAnchor

@Composable
fun StudentsScreen(vm: SchoolViewModel) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    val students by vm.students.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var classFilter by rememberSaveable { mutableStateOf<Long?>(null) }
    var byName by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<StudentEntity?>(null) }
    var deleting by remember { mutableStateOf<StudentEntity?>(null) }
    var openId by rememberSaveable { mutableStateOf<Long?>(null) }

    val p = palette()
    val t = type()

    // A deleted class must not stay selected as the filter.
    val filter = classFilter?.takeIf { id -> classes.any { it.id == id } }
    val shown = students
        .filter { filter == null || it.classId == filter }
        .filter {
            val q = normalizeDigits(query.trim())
            it.name.contains(q, true) || it.roll.toString() == q
        }
        .let { list -> if (byName) list.sortedBy { it.name.lowercase() } else list.sortedBy { it.roll } }

    val open = students.find { it.id == openId }
    if (open != null) {
        BackHandler { openId = null }
        StudentDetails(vm, open, classes.find { it.id == open.classId }?.name.orEmpty(),
            onEdit = { vm.error = null; editing = open }, onBack = { openId = null })
    } else {
        Column(Modifier.fillMaxSize().background(p.bg).padding(horizontal = Ds.screen)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = Ds.lg),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(stringResource(R.string.students_title), style = t.screenTitle, color = p.textPrimary)
                    Text(stringResource(R.string.students_count, students.size), style = t.supporting, color = p.textSecondary)
                }
                NxIconButton(
                    onClick = { vm.error = null; editing = StudentEntity(name = "", roll = 0, classId = filter ?: 0) },
                    icon = Icons.Outlined.Add,
                    contentDescription = stringResource(R.string.cd_add),
                    enabled = classes.isNotEmpty()
                )
            }
            NxSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = stringResource(R.string.search_name_or_roll),
                contentDescription = stringResource(R.string.cd_search),
                modifier = Modifier.tutorialAnchor(TutorialTarget.StudentSearch)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = Ds.sm)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Ds.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NxFilterChip(
                    selected = filter == null,
                    onClick = { classFilter = null },
                    label = stringResource(R.string.all_classes)
                )
                classes.forEach { c ->
                    NxFilterChip(
                        selected = filter == c.id,
                        onClick = { classFilter = c.id },
                        label = c.name
                    )
                }
                NxTextButton(onClick = { byName = !byName }) {
                    Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = null, modifier = Modifier.size(Ds.icon))
                    Text(
                        stringResource(if (byName) R.string.sort_by_name else R.string.sort_by_roll),
                        style = t.supporting
                    )
                }
            }
            when {
                classes.isEmpty() -> NxEmptyState(
                    title = stringResource(R.string.no_classes_title),
                    body = stringResource(R.string.no_classes_body),
                    icon = Icons.Outlined.Group
                )
                students.isEmpty() -> NxEmptyState(
                    title = stringResource(R.string.no_students_title),
                    body = stringResource(R.string.no_students_body),
                    icon = Icons.Outlined.Group,
                    action = {
                        NxButton(onClick = { vm.error = null; editing = StudentEntity(name = "", roll = 0, classId = filter ?: 0) }) {
                            Text(stringResource(R.string.add_student), style = t.body)
                        }
                    }
                )
                shown.isEmpty() -> NxEmptyState(
                    title = stringResource(R.string.no_match_title),
                    body = stringResource(R.string.no_match_body),
                    icon = Icons.Outlined.SearchOff
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = Ds.lg)
                ) {
                    items(shown, key = { it.id }) { s ->
                        val className = classes.find { it.id == s.classId }?.name.orEmpty()
                        StudentRow(
                            student = s,
                            className = className,
                            onOpen = { openId = s.id },
                            onDelete = { deleting = s }
                        )
                    }
                }
            }
        }
    }

    editing?.let { item -> StudentFormSheet(vm, item, classes, onClose = { editing = null }) }
    deleting?.let { s ->
        NxConfirmDialog(
            title = stringResource(R.string.error_delete_student, s.name),
            body = stringResource(R.string.error_delete_student_body),
            confirmLabel = stringResource(R.string.delete),
            cancelLabel = stringResource(R.string.cancel),
            onConfirm = { vm.deleteStudent(s) {}; deleting = null },
            onDismiss = { deleting = null },
            destructive = true
        )
    }
}

@Composable
private fun StudentRow(
    student: StudentEntity,
    className: String,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val p = palette()
    val t = type()
    val description = stringResource(R.string.cd_student_row, student.name)
    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable(onClick = onOpen)
            .semantics { contentDescription = description }
            .padding(vertical = Ds.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Ds.md)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
            Text(student.name, style = t.cardTitle, color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(
                    "${stringResource(R.string.roll_label)} ${formatNumber(student.roll)}",
                    className.ifBlank { null },
                    student.phone
                ).joinToString(" • "),
                style = t.supporting, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        NxIconButton(
            onClick = onDelete,
            icon = Icons.Outlined.Delete,
            contentDescription = stringResource(R.string.cd_delete_student, student.name),
            tint = p.textSecondary
        )
    }
    NxDivider()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudentFormSheet(
    vm: SchoolViewModel,
    item: StudentEntity,
    classes: List<com.nexora.teacher.data.local.ClassEntity>,
    onClose: () -> Unit
) {
    val p = palette()
    val t = type()
    var name by remember(item) { mutableStateOf(item.name) }
    var roll by remember(item) { mutableStateOf(if (item.roll > 0) item.roll.toString() else "") }
    var phone by remember(item) { mutableStateOf(item.phone.orEmpty()) }
    var classId by remember(item) { mutableStateOf(item.classId.takeIf { it > 0 }) }
    val invalid = Validation.student(name, normalizeDigits(roll), classId, phone)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                stringResource(if (item.id == 0L) R.string.add_student else R.string.edit_student),
                style = t.screenTitle, color = p.textPrimary
            )
            NxTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.student_name),
                contentDescription = stringResource(R.string.student_name)
            )
            NxTextField(
                value = roll,
                onValueChange = { roll = normalizeDigits(it).filter(Char::isDigit) },
                label = stringResource(R.string.roll_number),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                contentDescription = stringResource(R.string.roll_number)
            )
            NxTextField(
                value = phone,
                onValueChange = { phone = it },
                label = stringResource(R.string.phone_optional),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                contentDescription = stringResource(R.string.phone_optional)
            )
            Text(stringResource(R.string.select_class), style = t.caption, color = p.textSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Ds.sm)
            ) {
                classes.forEach { c ->
                    NxFilterChip(selected = classId == c.id, onClick = { classId = c.id }, label = c.name)
                }
            }
            (invalid ?: vm.error)?.let {
                Text(stringResource(it), style = t.supporting, color = p.error)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Ds.sm)) {
                NxButton(
                    onClick = {
                        vm.saveStudent(item.copy(
                            name = name.trim(), roll = normalizeDigits(roll).trim().toInt(), classId = classId!!,
                            phone = phone.trim().ifEmpty { null }
                        )) { onClose() }
                    },
                    enabled = invalid == null,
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
