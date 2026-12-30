package com.nexora.teacher.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.security.Pin

@Composable
private fun PinField(value: String, label: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, label = { Text(tr(label)) }, singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
}

@Composable
fun LockScreen(vm: SchoolViewModel) {
    var pin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        PinField(pin, "Enter PIN") { pin = it }
        Button({ vm.unlock(pin) { message = it; pin = "" } }, enabled = Pin.valid(pin)) { Text(tr("Unlock")) }
        message?.let { Text(tr(it), color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
fun SetupScreen(vm: SchoolViewModel) {
    var name by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text(tr("Welcome to NEXORA TEACHER"), style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(name, { name = it }, label = { Text(tr("Your name")) }, singleLine = true)
        Button({ vm.unlocked = true; vm.saveName(name) }, enabled = name.isNotBlank()) { Text(tr("Continue")) }
    }
}

@Composable
fun SettingsScreen(vm: SchoolViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val current = settings ?: return
    var name by remember { mutableStateOf(current.teacherName) }
    var old by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val hasPin = current.pinHash != null

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(name, { name = it }, label = { Text(tr("Teacher name")) }, singleLine = true)
        Button({ vm.saveName(name) }, enabled = name.isNotBlank()) { Text(tr("Save name")) }
        Text(tr("Theme"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("System", "Dark", "Light").forEach {
                FilterChip(vm.theme == it, { vm.chooseTheme(it) }, { Text(tr(it)) })
            }
        }
        Text(tr("App PIN (4–8 digits). A forgotten PIN cannot be recovered."))
        if (hasPin) PinField(old, "Current PIN") { old = it }
        PinField(new, "New PIN") { new = it }
        Button({ vm.changePin(old, new) { message = it; old = ""; new = "" } },
            enabled = Pin.valid(new)) { Text(tr(if (hasPin) "Change PIN" else "Set PIN")) }
        if (hasPin) TextButton({ vm.changePin(old, "") { message = it; old = "" } },
            enabled = Pin.valid(old)) { Text(tr("Remove PIN")) }
        Text(tr(message))
        Text(tr("Language"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!Lang.bengali, { vm.chooseLanguage(false) }, { Text("English") })
            FilterChip(Lang.bengali, { vm.chooseLanguage(true) }, { Text("বাংলা") })
        }
        BackupSection()
    }
}
