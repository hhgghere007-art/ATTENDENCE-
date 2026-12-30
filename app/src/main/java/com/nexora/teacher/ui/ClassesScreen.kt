package com.nexora.teacher.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.data.local.ClassEntity

@Composable
fun ClassesScreen(vm: SchoolViewModel) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    val students by vm.students.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<ClassEntity?>(null) }
    var deleting by remember { mutableStateOf<ClassEntity?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Button({ vm.error = null; editing = ClassEntity(name = "") }) { Text(tr("Add class")) }
        vm.error?.let { Text(tr(it), color = MaterialTheme.colorScheme.error) }
        LazyColumn {
            items(classes, key = { it.id }) { c ->
                ListItem(
                    headlineContent = { Text(c.name) },
                    supportingContent = { Text("${students.count { it.classId == c.id }} ${tr("students")}") },
                    trailingContent = {
                        Row {
                            TextButton({ vm.error = null; editing = c }) { Text(tr("Edit")) }
                            TextButton({ deleting = c }) { Text(tr("Delete")) }
                        }
                    }
                )
            }
        }
    }
    editing?.let { item ->
        var name by remember(item) { mutableStateOf(item.name) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(tr("Class")) },
            text = {
                Column {
                    OutlinedTextField(name, { name = it }, label = { Text(tr("Name")) }, singleLine = true)
                    vm.error?.let { Text(tr(it), color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(
                    { vm.saveClass(item.copy(name = name.trim())) { editing = null } },
                    enabled = name.isNotBlank()
                ) { Text(tr("Save")) }
            },
            dismissButton = { TextButton({ editing = null }) { Text(tr("Cancel")) } }
        )
    }
    deleting?.let { c ->
        ConfirmDelete("${tr("Delete")} ${c.name}?", { vm.deleteClass(c) {}; deleting = null }, { deleting = null })
    }
}
