package com.nexora.teacher.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextButtonDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nexora.teacher.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Convenience accessors so screens read `val p = palette()` / `val t = type()`. */
@Composable fun palette(): NexoraPalette = LocalNexoraPalette.current
@Composable fun type(): NexoraTypography = LocalNexoraTypography.current

// ---------------------------------------------------------------------------
// Buttons
// ---------------------------------------------------------------------------

@Composable
fun NxButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val p = palette()
    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = Ds.button)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        enabled = enabled,
        shape = RoundedCornerShape(Ds.radiusMd),
        colors = ButtonDefaults.buttonColors(
            containerColor = p.accent, contentColor = p.onAccent,
            disabledContainerColor = p.surfaceElevated, disabledContentColor = p.textSecondary
        ),
        contentPadding = PaddingValues(horizontal = Ds.lg, vertical = Ds.sm),
        content = content
    )
}

@Composable
fun NxSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val p = palette()
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = Ds.button)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        enabled = enabled,
        shape = RoundedCornerShape(Ds.radiusMd),
        border = BorderStroke(Ds.border, p.border),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = p.textPrimary, disabledContentColor = p.textSecondary
        ),
        contentPadding = PaddingValues(horizontal = Ds.lg, vertical = Ds.sm),
        content = content
    )
}

@Composable
fun NxTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val p = palette()
    TextButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = Ds.touch)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        enabled = enabled,
        shape = RoundedCornerShape(Ds.radiusMd),
        colors = TextButtonDefaults.textButtonColors(
            contentColor = p.accent, disabledContentColor = p.textSecondary
        ),
        contentPadding = PaddingValues(horizontal = Ds.md, vertical = Ds.xs),
        content = content
    )
}

@Composable
fun NxIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color? = null
) {
    val p = palette()
    IconButton(
        onClick = onClick,
        modifier = modifier.size(Ds.touch),
        enabled = enabled
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint ?: p.textPrimary,
            modifier = Modifier.size(Ds.iconLg))
    }
}

// ---------------------------------------------------------------------------
// Text fields
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NxTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    contentDescription: String? = null
) {
    val p = palette()
    val t = type()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Ds.field)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        label = label?.let { { Text(it, style = t.body) } },
        placeholder = placeholder?.let { { Text(it, style = t.body, color = p.textSecondary) } },
        singleLine = singleLine,
        readOnly = readOnly,
        isError = isError,
        supportingText = supportingText?.let { { Text(it, style = t.supporting) } },
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(Ds.radiusMd),
        textStyle = t.body.copy(color = p.textPrimary),
        colors = OutlinedTextFieldDefaults.colors(
            focusedIndicatorColor = p.accent,
            unfocusedIndicatorColor = p.border,
            errorIndicatorColor = p.error,
            focusedContainerColor = p.surface,
            unfocusedContainerColor = p.surface,
            errorContainerColor = p.surface,
            cursorColor = p.accent,
            focusedLabelColor = p.accent,
            unfocusedLabelColor = p.textSecondary,
            errorLabelColor = p.error
        )
    )
}

/** Read-only date field with a calendar button that opens the Material date picker. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NxDateField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    isError: Boolean = false,
    supportingText: String? = null,
    contentDescription: String? = null
) {
    val p = palette()
    var picking by remember { mutableStateOf(false) }
    NxTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        readOnly = true,
        isError = isError,
        supportingText = supportingText,
        trailingIcon = {
            IconButton(onClick = { picking = true }, modifier = Modifier.size(Ds.touch)) {
                Icon(
                    Icons.Outlined.CalendarMonth,
                    contentDescription = contentDescription,
                    tint = p.textSecondary,
                    modifier = Modifier.size(Ds.icon)
                )
            }
        },
        contentDescription = contentDescription
    )
    if (picking) {
        val current = runCatching { LocalDate.parse(value) }.getOrNull() ?: LocalDate.now()
        val state = rememberDatePickerState(
            initialSelectedDateMillis = current.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                NxTextButton(onClick = {
                    state.selectedDateMillis?.let {
                        onValueChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    picking = false
                }) { Text(stringResource(R.string.ok), style = type().body) }
            },
            dismissButton = {
                NxTextButton(onClick = { picking = false }) {
                    Text(stringResource(R.string.cancel), style = type().body)
                }
            }
        ) { DatePicker(state) }
    }
}

@Composable
fun NxSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    NxTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        leadingIcon = {
            val p = palette()
            Icon(Icons.Outlined.Search, contentDescription = null, tint = p.textSecondary,
                modifier = Modifier.size(Ds.icon))
        },
        contentDescription = contentDescription
    )
}

// ---------------------------------------------------------------------------
// Layout primitives
// ---------------------------------------------------------------------------

@Composable
fun NxCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = palette()
    val cardModifier = modifier
        .semantics { if (contentDescription != null) this.contentDescription = contentDescription }
        .then(if (onClick != null) Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null, role = Role.Button, onClick = onClick
        ) else Modifier)
    Surface(
        modifier = cardModifier,
        shape = RoundedCornerShape(Ds.radiusLg),
        color = p.surface,
        border = BorderStroke(Ds.border, p.border)
    ) {
        Column(Modifier.padding(Ds.lg), content = content)
    }
}

@Composable
fun NxSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null
) {
    val t = type()
    val p = palette()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = t.sectionTitle, color = p.textPrimary)
        action?.invoke()
    }
}

@Composable
fun NxDivider(modifier: Modifier = Modifier) {
    val p = palette()
    Box(modifier.fillMaxWidth().height(Ds.border).background(p.border))
}

// ---------------------------------------------------------------------------
// Status chip — label + dot so status is never conveyed by color alone
// ---------------------------------------------------------------------------

@Composable
fun NxStatusChip(
    label: String,
    color: Color,
    softColor: Color,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val t = type()
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(Ds.radiusSm))
            .background(softColor)
            .padding(horizontal = Ds.sm, vertical = Ds.xs)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Ds.xs)
    ) {
        Box(Modifier.size(Ds.sm).clip(RoundedCornerShape(50)).background(color))
        Text(label, style = t.caption, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ---------------------------------------------------------------------------
// Filter chip
// ---------------------------------------------------------------------------

@Composable
fun NxFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val p = palette()
    val t = type()
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = t.supporting, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier
            .heightIn(min = Ds.touch)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        shape = RoundedCornerShape(Ds.radiusMd),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = p.surface,
            labelColor = p.textSecondary,
            selectedContainerColor = p.accentSoft,
            selectedLabelColor = p.accent
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true, selected = selected,
            borderColor = p.border, selectedBorderColor = p.accent,
            borderWidth = Ds.border, selectedBorderWidth = Ds.border
        )
    )
}

// ---------------------------------------------------------------------------
// States
// ---------------------------------------------------------------------------

@Composable
fun NxEmptyState(
    title: String,
    body: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null
) {
    val p = palette()
    val t = type()
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = Ds.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Ds.md)
    ) {
        if (icon != null) {
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(Ds.radiusLg)).background(p.bgSecondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = p.textSecondary, modifier = Modifier.size(Ds.iconLg))
            }
        }
        Text(title, style = t.cardTitle, color = p.textPrimary)
        if (body != null) Text(body, style = t.supporting, color = p.textSecondary)
        action?.invoke()
    }
}

@Composable
fun NxErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    retryLabel: String? = null
) {
    val p = palette()
    val t = type()
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = Ds.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Ds.md)
    ) {
        Text(message, style = t.body, color = p.error)
        if (onRetry != null && retryLabel != null) {
            NxSecondaryButton(onClick = onRetry) { Text(retryLabel, style = t.body) }
        }
    }
}

@Composable
fun NxLoadingState(modifier: Modifier = Modifier, label: String? = null) {
    val p = palette()
    val t = type()
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = Ds.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Ds.md)
    ) {
        CircularProgressIndicator(color = p.accent, modifier = Modifier.size(Ds.xxxl))
        if (label != null) Text(label, style = t.supporting, color = p.textSecondary)
    }
}

// ---------------------------------------------------------------------------
// Dialogs
// ---------------------------------------------------------------------------

@Composable
fun NxConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false
) {
    val p = palette()
    val t = type()
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.surfaceElevated,
        title = { Text(title, style = t.cardTitle, color = p.textPrimary) },
        text = { Text(body, style = t.body, color = p.textSecondary) },
        confirmButton = {
            NxTextButton(onClick = onConfirm) {
                Text(confirmLabel, style = t.body,
                    color = if (destructive) p.error else p.accent)
            }
        },
        dismissButton = {
            NxTextButton(onClick = onDismiss) {
                Text(cancelLabel, style = t.body, color = p.textSecondary)
            }
        }
    )
}

// ---------------------------------------------------------------------------
// Small helpers
// ---------------------------------------------------------------------------

@Composable
fun NxSpacer(height: Dp = Ds.md) {
    Spacer(Modifier.height(height))
}

@Composable
fun NxHSpacer(width: Dp = Ds.sm) {
    Spacer(Modifier.width(width))
}
