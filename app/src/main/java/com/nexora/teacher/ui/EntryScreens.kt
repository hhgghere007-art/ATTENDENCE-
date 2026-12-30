package com.nexora.teacher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nexora.teacher.R
import com.nexora.teacher.security.Pin
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxButton
import com.nexora.teacher.ui.design.NxCard
import com.nexora.teacher.ui.design.NxTextField
import com.nexora.teacher.ui.design.PmaLogo
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type

/** Brand mark shared by splash, setup and lock screens. */
@Composable
fun BrandMark(modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = Ds.xxxl) {
    PmaLogo(modifier = modifier, size = size)
}

@Composable
fun SplashScreen() {
    val p = palette()
    val t = type()
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) { alpha.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
    Column(
        modifier = Modifier.fillMaxSize().background(p.bg).padding(Ds.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.alpha(alpha.value)) {
            BrandMark(size = 80.dp)
        }
        Spacer(Modifier.height(Ds.lg))
        Box(Modifier.alpha(alpha.value)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.app_name), style = t.screenTitle, color = p.textPrimary)
                Spacer(Modifier.height(Ds.xs))
                Text(stringResource(R.string.brand_tagline), style = t.supporting, color = p.textSecondary)
            }
        }
        // Real loading state: shown only while the local settings are being read from Room.
        Spacer(Modifier.height(Ds.xxxl))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Ds.sm),
            modifier = Modifier.alpha(alpha.value)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(Ds.lg),
                strokeWidth = Ds.xs / 2,
                color = p.accent
            )
            Text(stringResource(R.string.splash_loading), style = t.caption, color = p.textSecondary)
        }
    }
}

@Composable
fun SetupScreen(vm: SchoolViewModel) {
    val p = palette()
    val t = type()
    var name by remember { mutableStateOf("") }
    var touched by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().background(p.bg).padding(Ds.xl),
        verticalArrangement = Arrangement.Center
    ) {
        BrandMark()
        Spacer(Modifier.height(Ds.xxl))
        Text(stringResource(R.string.setup_title), style = t.display, color = p.textPrimary)
        Spacer(Modifier.height(Ds.sm))
        Text(stringResource(R.string.onboarding_intro), style = t.body, color = p.textSecondary)
        Spacer(Modifier.height(Ds.xxl))
        NxTextField(
            value = name,
            onValueChange = { name = it; touched = false },
            label = stringResource(R.string.your_name),
            isError = touched && name.isBlank(),
            supportingText = if (touched && name.isBlank()) stringResource(R.string.name_required) else null,
            contentDescription = stringResource(R.string.your_name)
        )
        Spacer(Modifier.height(Ds.lg))
        NxButton(
            onClick = {
                if (name.isBlank()) { touched = true; return@NxButton }
                vm.unlocked = true
                vm.saveName(name)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.continue_btn), style = t.body)
        }
        Spacer(Modifier.height(Ds.xxl))
        NxCard {
            Row(horizontalArrangement = Arrangement.spacedBy(Ds.md), verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Storage, contentDescription = null, tint = p.accent,
                    modifier = Modifier.size(Ds.icon))
                Column(verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
                    Text(stringResource(R.string.local_data_title), style = t.cardTitle, color = p.textPrimary)
                    Text(stringResource(R.string.local_data_body), style = t.supporting, color = p.textSecondary)
                }
            }
        }
    }
}

@Composable
fun LockScreen(vm: SchoolViewModel) {
    val p = palette()
    val t = type()
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<Int?>(null) }

    fun press(digit: String) {
        if (pin.length >= 8) return
        pin += digit
        error = null
    }

    Column(
        modifier = Modifier.fillMaxSize().background(p.bg).padding(Ds.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BrandMark()
        Spacer(Modifier.height(Ds.xxl))
        Text(stringResource(R.string.lock_title), style = t.screenTitle, color = p.textPrimary)
        Spacer(Modifier.height(Ds.xs))
        Text(stringResource(R.string.lock_subtitle), style = t.body, color = p.textSecondary)
        Spacer(Modifier.height(Ds.xxl))
        // PIN dots
        Row(horizontalArrangement = Arrangement.spacedBy(Ds.md)) {
            repeat(8) { i ->
                val filled = i < pin.length
                Box(
                    Modifier.size(Ds.md)
                        .clip(RoundedCornerShape(50))
                        .background(
                            when {
                                filled && error != null -> p.error
                                filled -> p.accent
                                else -> p.border
                            }
                        )
                )
            }
        }
        Spacer(Modifier.height(Ds.md))
        Box(Modifier.height(Ds.xxl), contentAlignment = Alignment.Center) {
            error?.let { Text(stringResource(it), style = t.supporting, color = p.error) }
        }
        // Numeric keypad
        val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "del")
        keys.chunked(3).forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rowKeys.forEach { key ->
                    when (key) {
                        "" -> Spacer(Modifier.size(Ds.touch))
                        "del" -> PinKey(
                            label = stringResource(R.string.pin_delete),
                            icon = { Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = null, tint = p.textSecondary, modifier = Modifier.size(Ds.iconLg)) },
                            onClick = { pin = pin.dropLast(1); error = null }
                        )
                        else -> PinKey(
                            label = key,
                            onClick = { press(key) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(Ds.sm))
        }
        Spacer(Modifier.height(Ds.md))
        NxButton(
            onClick = { vm.unlock(pin) { result -> error = result; pin = "" } },
            enabled = Pin.valid(pin),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(Ds.icon))
            Text(stringResource(R.string.pin_unlock), style = t.body)
        }
        Spacer(Modifier.height(Ds.sm))
        Text(stringResource(R.string.pin_length_hint), style = t.caption, color = p.textSecondary)
    }
}

@Composable
private fun PinKey(
    label: String,
    onClick: () -> Unit,
    icon: @Composable (() -> Unit)? = null
) {
    val p = palette()
    val t = type()
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier.size(Ds.touch)
            .clip(RoundedCornerShape(Ds.radiusMd))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) icon() else Text(label, style = t.screenTitle, color = p.textPrimary)
    }
}
