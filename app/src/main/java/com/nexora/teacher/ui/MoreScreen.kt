package com.nexora.teacher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.nexora.teacher.R
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.NxDivider
import com.nexora.teacher.ui.design.NxIconButton
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.tutorial.TutorialTarget
import com.nexora.teacher.ui.tutorial.tutorialAnchor
import androidx.compose.runtime.LaunchedEffect

@Composable
fun MoreScreen(vm: SchoolViewModel, forceRoot: Boolean = false) {
    var page by rememberSaveable { mutableStateOf("") }
    BackHandler(page.isNotEmpty()) { page = "" }
    // The tour points at rows on this root list, so show it while the tour is here.
    LaunchedEffect(forceRoot) { if (forceRoot) page = "" }

    val p = palette()
    val t = type()

    if (page.isNotEmpty()) {
        Column(Modifier.fillMaxSize().background(p.bg)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Ds.screen, vertical = Ds.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Ds.sm)
            ) {
                NxIconButton(onClick = { page = "" }, icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back))
                Text(
                    stringResource(
                        when (page) {
                            "Classes" -> R.string.classes_title
                            "Reports" -> R.string.reports_title
                            else -> R.string.settings_title
                        }
                    ),
                    style = t.screenTitle, color = p.textPrimary
                )
            }
            when (page) {
                "Classes" -> ClassesScreen(vm)
                "Reports" -> ReportsScreen(vm)
                else -> SettingsScreen(vm)
            }
        }
        return
    }

    Column(Modifier.fillMaxSize().background(p.bg).padding(horizontal = Ds.screen)) {
        Text(
            stringResource(R.string.more_title),
            style = t.screenTitle, color = p.textPrimary,
            modifier = Modifier.padding(vertical = Ds.lg)
        )
        MoreRow(
            icon = Icons.Outlined.School,
            title = stringResource(R.string.classes_title),
            subtitle = stringResource(R.string.more_classes_subtitle),
            onClick = { vm.error = null; page = "Classes" },
            anchor = TutorialTarget.MoreClasses
        )
        MoreRow(
            icon = Icons.Outlined.Assessment,
            title = stringResource(R.string.reports_title),
            subtitle = stringResource(R.string.more_reports_subtitle),
            onClick = { vm.error = null; page = "Reports" },
            anchor = TutorialTarget.MoreReports
        )
        MoreRow(
            icon = Icons.Outlined.Settings,
            title = stringResource(R.string.settings_title),
            subtitle = stringResource(R.string.more_settings_subtitle),
            onClick = { vm.error = null; page = "Settings" },
            anchor = TutorialTarget.MoreSettings
        )
        Text(
            stringResource(R.string.more_footer),
            style = t.caption, color = p.textSecondary,
            modifier = Modifier.padding(top = Ds.xl)
        )
    }
}

@Composable
private fun MoreRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    anchor: TutorialTarget? = null
) {
    val p = palette()
    val t = type()
    Row(
        modifier = Modifier.fillMaxWidth()
            .tutorialAnchor(anchor)
            .clickable(onClick = onClick)
            .padding(vertical = Ds.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Ds.md)
    ) {
        Icon(icon, contentDescription = null, tint = p.accent, modifier = Modifier.size(Ds.iconLg))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Ds.xs)) {
            Text(title, style = t.cardTitle, color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = t.supporting, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = p.textSecondary,
            modifier = Modifier.size(Ds.icon))
    }
    NxDivider()
}
