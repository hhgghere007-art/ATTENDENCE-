package com.nexora.teacher.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.BuildConfig
import com.nexora.teacher.R
import com.nexora.teacher.security.Pin
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxCard
import com.nexora.teacher.ui.design.NxFilterChip
import com.nexora.teacher.ui.design.NxSectionHeader
import com.nexora.teacher.ui.design.NxTextButton
import com.nexora.teacher.ui.design.NxTextField
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.design.NxSecondaryButton

@Composable
fun SettingsScreen(vm: SchoolViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val current = settings ?: return
    var name by remember { mutableStateOf(current.teacherName) }
    var old by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<Int?>(null) }
    val hasPin = current.pinHash != null
    val context = LocalContext.current

    val p = palette()
    val t = type()

    Column(
        Modifier.fillMaxSize().background(p.bg).verticalScroll(rememberScrollState())
            .padding(horizontal = Ds.screen),
        verticalArrangement = Arrangement.spacedBy(Ds.xl)
    ) {
        Text(
            stringResource(R.string.settings_title),
            style = t.screenTitle, color = p.textPrimary,
            modifier = Modifier.padding(top = Ds.lg)
        )

        // Profile
        Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
            NxSectionHeader(stringResource(R.string.teacher_name_label))
            Row(horizontalArrangement = Arrangement.spacedBy(Ds.sm), verticalAlignment = Alignment.CenterVertically) {
                NxTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = stringResource(R.string.teacher_name_label),
                    modifier = Modifier.weight(1f),
                    contentDescription = stringResource(R.string.teacher_name_label)
                )
                NxButton(onClick = { vm.saveName(name) }, enabled = name.isNotBlank()) {
                    Text(stringResource(R.string.save_name), style = t.body)
                }
            }
        }

        // Appearance
        Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
            NxSectionHeader(stringResource(R.string.appearance))
            NxCard {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.sm)) {
                    Text(stringResource(R.string.appearance_theme), style = t.supporting, color = p.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(Ds.sm)) {
                        NxFilterChip(
                            selected = vm.theme == "System",
                            onClick = { vm.chooseTheme("System") },
                            label = stringResource(R.string.theme_system)
                        )
                        NxFilterChip(
                            selected = vm.theme == "Dark",
                            onClick = { vm.chooseTheme("Dark") },
                            label = stringResource(R.string.theme_dark)
                        )
                        NxFilterChip(
                            selected = vm.theme == "Light",
                            onClick = { vm.chooseTheme("Light") },
                            label = stringResource(R.string.theme_light)
                        )
                    }
                }
            }
        }

        // Language
        Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
            NxSectionHeader(stringResource(R.string.language))
            NxCard {
                Row(horizontalArrangement = Arrangement.spacedBy(Ds.sm), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Language, contentDescription = null, tint = p.textSecondary,
                        modifier = Modifier.size(Ds.icon))
                    NxFilterChip(
                        selected = !Lang.bengali,
                        onClick = {
                            vm.chooseLanguage(false)
                            (context as? Activity)?.recreate()
                        },
                        label = stringResource(R.string.language_english)
                    )
                    NxFilterChip(
                        selected = Lang.bengali,
                        onClick = {
                            vm.chooseLanguage(true)
                            (context as? Activity)?.recreate()
                        },
                        label = stringResource(R.string.language_bengali)
                    )
                }
            }
        }

        // Security
        Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
            NxSectionHeader(stringResource(R.string.security))
            NxCard {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Ds.sm)) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = p.textSecondary,
                            modifier = Modifier.size(Ds.icon))
                        Text(
                            stringResource(if (hasPin) R.string.pin_status_active else R.string.pin_status_off),
                            style = t.body, color = p.textPrimary
                        )
                    }
                    Text(stringResource(R.string.pin_security_note), style = t.caption, color = p.textSecondary)
                    if (hasPin) {
                        NxTextField(
                            value = old,
                            onValueChange = { old = it.filter(Char::isDigit) },
                            label = stringResource(R.string.pin_current),
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            contentDescription = stringResource(R.string.pin_current)
                        )
                    }
                    NxTextField(
                        value = new,
                        onValueChange = { new = it.filter(Char::isDigit) },
                        label = stringResource(R.string.pin_new),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        contentDescription = stringResource(R.string.pin_new)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(Ds.sm)) {
                        NxButton(
                            onClick = { vm.changePin(old, new) { message = it; old = ""; new = "" } },
                            enabled = Pin.valid(new)
                        ) {
                            Text(stringResource(if (hasPin) R.string.change_pin else R.string.set_pin), style = t.body)
                        }
                        if (hasPin) {
                            NxTextButton(
                                onClick = { vm.changePin(old, "") { message = it; old = "" } },
                                enabled = Pin.valid(old)
                            ) {
                                Text(stringResource(R.string.remove_pin), style = t.body)
                            }
                        }
                    }
                    message?.let {
                        Text(stringResource(it), style = t.supporting, color = p.textSecondary)
                    }
                }
            }
        }

        // Data
        Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
            NxSectionHeader(stringResource(R.string.data_section))
            NxCard {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
                    Text(stringResource(R.string.backup_restore), style = t.cardTitle, color = p.textPrimary)
                    BackupSection()
                }
            }
        }

        // Help: replays the welcome tour. Records and settings are not changed.
        Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
            NxSectionHeader(stringResource(R.string.settings_tutorial_title))
            NxCard {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
                    Text(stringResource(R.string.settings_tutorial_body), style = t.supporting, color = p.textSecondary)
                    NxSecondaryButton(onClick = { vm.replayTutorial() }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.settings_replay_tutorial), style = t.body)
                    }
                }
            }
        }

        // About
        Column(verticalArrangement = Arrangement.spacedBy(Ds.md)) {
            NxSectionHeader(stringResource(R.string.about))
            NxCard {
                Column(verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
                    Text(stringResource(R.string.app_name), style = t.cardTitle, color = p.textPrimary)
                    Text(stringResource(R.string.app_version, BuildConfig.VERSION_NAME), style = t.supporting, color = p.textSecondary)
                    Text(stringResource(R.string.about_body), style = t.supporting, color = p.textSecondary)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = Ds.xl), horizontalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.more_footer), style = t.caption, color = p.textSecondary)
        }
    }
}
