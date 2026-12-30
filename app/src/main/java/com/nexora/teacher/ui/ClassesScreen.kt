package com.nexora.teacher.ui

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.R
import com.nexora.teacher.data.local.ClassEntity
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxConfirmDialog
import com.nexora.teacher.ui.design.NxDivider
import com.nexora.teacher.ui.design.NxEmptyState
import com.nexora.teacher.ui.design.NxIconButton
import com.nexora.teacher.ui.design.NxTextButton
import com.nexora.teacher.ui.design.NxTextField
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.format.formatNumber

@Composable
fun ClassesScreen(vm: SchoolViewModel) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    val students by vm.students.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<ClassEntity?>(null) }
    var deleting by remember { mutableStateOf<ClassEntity?>(null) }

    val p = palette()
    val t = type()

    Column(Modifier.fillMaxSize().background(p.bg).padding(horizontal = Ds.screen)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = Ds.lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.classes_title), style = t.screenTitle, color = p.textPrimary)
            NxButton(onClick = { vm.error = null; editing = ClassEntity(name = "") }) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(Ds.icon))
                Text(stringResource(R.string.add_class), style = t.body)
            }
        }
        vm.error?.let {
            Text(stringResource(it), style = t.supporting, color = p.error,
                modifier = Modifier.padding(bottom = Ds.sm))
        }
        if (classes.isEmpty()) {
            NxEmptyState(
                title = stringResource(R.string.no_classes_title),
                body = stringResource(R.string.no_classes_body_manage),
                icon = Icons.Outlined.School,
                action = {
                    NxButton(onClick = { vm.error = null; editing = ClassEntity(name = "") }) {
                        Text(stringResource(R.string.add_class), style = t.body)
                    }
                }
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Ds.lg)) {
                items(classes, key = { it.id }) { c ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = Ds.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Ds.md)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
                            Text(c.name, style = t.cardTitle, color = p.textPrimary,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                stringResource(R.string.students_count, students.count { it.classId == c.id }),
                                style = t.supporting, color = p.textSecondary
                            )
                        }
                        NxIconButton(onClick = { vm.error = null; editing = c }, icon = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.cd_edit))
                        NxIconButton(onClick = { deleting = c }, icon = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.cd_delete), tint = p.error)
                    }
                    NxDivider()
                }
            }
        }
    }

    editing?.let { item ->
        var name by remember(item) { mutableStateOf(item.name) }
        val duplicate = classes.any { it.id != item.id && it.name.equals(name.trim(), true) }
        val invalid = name.isBlank() || duplicate
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { editing = null },
            containerColor = p.surfaceElevated,
            title = {
                Text(
                    stringResource(if (item.id == 0L) R.string.add_class else R.string.edit_class),
                    style = t.cardTitle, color = p.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.sm)) {
                    NxTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = stringResource(R.string.class_name),
                        isError = invalid && name.isNotBlank(),
                        contentDescription = stringResource(R.string.class_name)
                    )
                    when {
                        duplicate -> Text(stringResource(R.string.error_duplicate_class), style = t.supporting, color = p.error)
                        name.isBlank() -> Text(stringResource(R.string.class_name_required), style = t.supporting, color = p.error)
                        vm.error != null -> Text(stringResource(vm.error!!), style = t.supporting, color = p.error)
                    }
                }
            },
            confirmButton = {
                NxButton(
                    onClick = { vm.saveClass(item.copy(name = name.trim())) { editing = null } },
                    enabled = !invalid
                ) { Text(stringResource(R.string.save), style = t.body) }
            },
            dismissButton = {
                NxTextButton(onClick = { editing = null }) {
                    Text(stringResource(R.string.cancel), style = t.body)
                }
            }
        )
    }
    deleting?.let { c ->
        NxConfirmDialog(
            title = stringResource(R.string.delete_class_title, c.name),
            body = stringResource(R.string.delete_class_body),
            confirmLabel = stringResource(R.string.delete),
            cancelLabel = stringResource(R.string.cancel),
            onConfirm = { vm.deleteClass(c) {}; deleting = null },
            onDismiss = { deleting = null },
            destructive = true
        )
    }
}
