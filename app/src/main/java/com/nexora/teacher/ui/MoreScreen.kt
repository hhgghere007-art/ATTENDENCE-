package com.nexora.teacher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier

@Composable
fun MoreScreen(vm: SchoolViewModel) {
    var page by rememberSaveable { mutableStateOf("") }
    BackHandler(page.isNotEmpty()) { page = "" }
    Column {
        if (page.isEmpty()) {
            listOf("Classes", "Reports", "Settings").forEach { p ->
                ListItem({ Text(tr(p)) }, Modifier.clickable { vm.error = null; page = p })
            }
        } else {
            TextButton({ page = "" }) { Text(tr("Back")) }
            when (page) {
                "Classes" -> ClassesScreen(vm)
                "Reports" -> ReportsScreen(vm)
                else -> SettingsScreen(vm)
            }
        }
    }
}
