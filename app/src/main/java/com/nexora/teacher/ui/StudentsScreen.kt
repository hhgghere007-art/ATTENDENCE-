package com.nexora.teacher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.data.local.StudentEntity
import com.nexora.teacher.domain.Validation

@Composable
fun StudentsScreen(vm: SchoolViewModel) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    val students by vm.students.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var classFilter by remember { mutableStateOf<Long?>(null) }
    var byName by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<StudentEntity?>(null) }
    var deleting by remember { mutableStateOf<StudentEntity?>(null) }

    // A deleted class must not stay selected as the filter.
    val filter = classFilter?.takeIf { id -> classes.any { it.id == id } }
    val shown = students
        .filter { filter == null || it.classId == filter }
        .filter { it.name.contains(query.trim(), true) || it.roll.toString() == query.trim() }
        .let { list -> if (byName) list.sortedBy { it.name.lowercase() } else list.sortedBy { it.roll } }

    var openId by rememberSaveable { mutableStateOf<Long?>(null) }
    val open = students.find { it.id == openId }
    if (open != null) {
        BackHandler { openId = null }
        StudentDetails(vm, open, classes.find { it.id == open.classId }?.name.orEmpty(),
            onEdit = { vm.error = null; editing = open }, onBack = { openId = null })
    } else Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
            label = { Text(tr("Search name or roll")) }, singleLine = true)
        ClassChips(classes, filter, "All") { classFilter = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({ vm.error = null; editing = StudentEntity(name = "", roll = 0, classId = filter ?: 0) },
                enabled = classes.isNotEmpty()) { Text(tr("Add student")) }
            TextButton({ byName = !byName }) { Text(tr(if (byName) "Sorted by name" else "Sorted by roll")) }
        }
        if (classes.isEmpty()) Text(tr("Add a class first"))
        LazyColumn {
            items(shown, key = { it.id }) { s ->
                val className = classes.find { it.id == s.classId }?.name.orEmpty()
                ListItem(
                    headlineContent = { Text(s.name) },
                    supportingContent = {
                        Text(listOfNotNull("${tr("Roll")} ${s.roll}", className, s.phone).joinToString(" • "))
                    },
                    trailingContent = { TextButton({ deleting = s }) { Text(tr("Delete")) } },
                    modifier = Modifier.clickable { openId = s.id }
                )
            }
        }
    }

    editing?.let { item ->
        var name by remember(item) { mutableStateOf(item.name) }
        var roll by remember(item) { mutableStateOf(if (item.roll > 0) item.roll.toString() else "") }
        var phone by remember(item) { mutableStateOf(item.phone.orEmpty()) }
        var classId by remember(item) { mutableStateOf(item.classId.takeIf { it > 0 }) }
        val invalid = Validation.student(name, roll, classId, phone)
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(tr(if (item.id == 0L) "Add student" else "Edit student")) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(name, { name = it }, label = { Text(tr("Name")) }, singleLine = true)
                    OutlinedTextField(roll, { roll = it }, label = { Text(tr("Roll")) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(phone, { phone = it }, label = { Text(tr("Phone (optional)")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    ClassChips(classes, classId, null) { classId = it }
                    (invalid ?: vm.error)?.let { Text(tr(it), color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton({
                    vm.saveStudent(item.copy(
                        name = name.trim(), roll = roll.trim().toInt(), classId = classId!!,
                        phone = phone.trim().ifEmpty { null }
                    )) { editing = null }
                }, enabled = invalid == null) { Text(tr("Save")) }
            },
            dismissButton = { TextButton({ editing = null }) { Text(tr("Cancel")) } }
        )
    }
    deleting?.let { s ->
        ConfirmDelete("${tr("Delete")} ${s.name}? ${tr("Attendance and payment records are deleted too.")}",
            { vm.deleteStudent(s) {}; deleting = null }, { deleting = null })
    }
}
