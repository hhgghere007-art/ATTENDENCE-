package com.nexora.teacher.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexora.teacher.data.local.ClassEntity

@Composable
fun ClassChips(classes: List<ClassEntity>, selected: Long?, allLabel: String?, onSelect: (Long?) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (allLabel != null) FilterChip(selected == null, { onSelect(null) }, { Text(tr(allLabel)) })
        classes.forEach { c -> FilterChip(selected == c.id, { onSelect(c.id) }, { Text(c.name) }) }
    }
}

@Composable
fun ConfirmDelete(text: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Confirm delete")) },
        text = { Text(text) },
        confirmButton = { TextButton(onConfirm) { Text(tr("Delete")) } },
        dismissButton = { TextButton(onDismiss) { Text(tr("Cancel")) } }
    )
}
