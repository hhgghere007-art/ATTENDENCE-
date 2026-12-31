package com.nexora.teacher

import android.content.Context
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.ui.AttendanceScreen
import com.nexora.teacher.ui.DashboardScreen
import com.nexora.teacher.ui.FeesScreen
import com.nexora.teacher.ui.KEY_BENGALI
import com.nexora.teacher.ui.PREFS_UI
import com.nexora.teacher.ui.Lang
import com.nexora.teacher.ui.LockScreen
import com.nexora.teacher.ui.PmaTheme
import com.nexora.teacher.ui.MoreScreen
import com.nexora.teacher.ui.SchoolViewModel
import com.nexora.teacher.ui.SetupScreen
import com.nexora.teacher.ui.SplashScreen
import com.nexora.teacher.ui.StudentsScreen
import com.nexora.teacher.ui.design.Ds
import com.nexora.teacher.ui.design.PmaLogo
import com.nexora.teacher.ui.design.palette
import com.nexora.teacher.ui.design.type
import com.nexora.teacher.ui.withAppLocale
import com.nexora.teacher.ui.tutorial.LocalTutorialAnchors
import com.nexora.teacher.ui.tutorial.TutorialAnchors
import com.nexora.teacher.ui.tutorial.TutorialFlow
import com.nexora.teacher.ui.tutorial.TutorialLayer
import com.nexora.teacher.ui.tutorial.TutorialPhase
import com.nexora.teacher.ui.tutorial.TutorialState

class MainActivity : ComponentActivity() {
    private val vm: SchoolViewModel by viewModels()

    /** Applies the persisted UI language before the activity (and its resources) exist. */
    override fun attachBaseContext(newBase: Context) {
        val prefs = newBase.getSharedPreferences(PREFS_UI, 0)
        Lang.bengali = prefs.getBoolean(KEY_BENGALI, false)
        super.attachBaseContext(newBase.withAppLocale(Lang.bengali))
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) vm.stoppedAt = SystemClock.elapsedRealtime()
    }

    override fun onStart() {
        super.onStart()
        if (vm.stoppedAt > 0 && SystemClock.elapsedRealtime() - vm.stoppedAt > 30_000) vm.unlocked = false
        vm.stoppedAt = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PmaTheme(vm.theme) {
                val settings by vm.settings.collectAsStateWithLifecycle()
                // Keeps screen state while the lock screen is showing.
                val holder = rememberSaveableStateHolder()
                val s = settings
                when {
                    s == null -> SplashScreen()
                    s.teacherName.isBlank() -> SetupScreen(vm)
                    s.pinHash != null && !vm.unlocked -> LockScreen(vm)
                    else -> holder.SaveableStateProvider("main") { Main() }
                }
            }
        }
    }

    @Composable
    private fun Main() {
        var tab by rememberSaveable { mutableStateOf(0) }
        val tutorial by vm.tutorial.collectAsStateWithLifecycle()
        val anchors = remember { TutorialAnchors() }
        val activeStep = tutorial?.takeIf { it.phase == TutorialPhase.Steps }?.let { TutorialFlow.steps[it.step] }
        LaunchedEffect(Unit) { vm.evaluateTutorial() }
        val p = palette()
        val t = type()
        val tabs = listOf(
            R.string.nav_home to Icons.Outlined.Home,
            R.string.nav_students to Icons.Outlined.People,
            R.string.nav_attendance to Icons.AutoMirrored.Outlined.EventNote,
            R.string.nav_fees to Icons.Outlined.Payments,
            R.string.nav_more to Icons.Outlined.MoreHoriz
        )
        val select: (Int) -> Unit = { tab = it; vm.error = null }
        // Each tour step opens the tab that holds its target.
        LaunchedEffect(activeStep) { activeStep?.let { select(it.tab) } }
        val phase = tutorial?.phase ?: TutorialPhase.Hidden
        BackHandler(enabled = phase != TutorialPhase.Hidden) {
            when (phase) {
                TutorialPhase.Gift -> vm.tutorialContinue()
                TutorialPhase.Steps -> if ((tutorial?.step ?: 0) > 0) vm.tutorialBack() else vm.tutorialSkip()
                else -> vm.tutorialSkip()
            }
        }

        // Window width, not device type, decides the navigation chrome (see Ds.railBreakpoint).
        CompositionLocalProvider(LocalTutorialAnchors provides anchors) {
        BoxWithConstraints(Modifier.fillMaxSize().background(p.bg)) {
            if (maxWidth >= Ds.railBreakpoint) {
                Row(Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = p.bgSecondary,
                        header = { PmaLogo(size = 36.dp) }
                    ) {
                        tabs.forEachIndexed { i, (labelRes, icon) ->
                            NavigationRailItem(
                                selected = tab == i,
                                onClick = { select(i) },
                                icon = { Icon(icon, contentDescription = null) },
                                label = { Text(stringResource(labelRes), style = t.caption) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = p.onAccent,
                                    selectedTextColor = p.accent,
                                    unselectedIconColor = p.textSecondary,
                                    unselectedTextColor = p.textSecondary,
                                    indicatorColor = p.accent
                                )
                            )
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxSize().background(p.bg)) {
                        TabContent(tab, select, activeStep?.tab == TutorialFlow.TAB_MORE)
                    }
                }
            } else {
                Scaffold(
                    containerColor = p.bg,
                    bottomBar = {
                        NavigationBar(containerColor = p.bgSecondary) {
                            tabs.forEachIndexed { i, (labelRes, icon) ->
                                NavigationBarItem(
                                    selected = tab == i,
                                    onClick = { select(i) },
                                    icon = { Icon(icon, contentDescription = null) },
                                    label = { Text(stringResource(labelRes), style = t.caption, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = p.onAccent,
                                        selectedTextColor = p.accent,
                                        unselectedIconColor = p.textSecondary,
                                        unselectedTextColor = p.textSecondary,
                                        indicatorColor = p.accent
                                    )
                                )
                            }
                        }
                    }
                ) { padding ->
                    Box(Modifier.padding(padding).fillMaxSize().background(p.bg)) {
                        TabContent(tab, select, activeStep?.tab == TutorialFlow.TAB_MORE)
                    }
                }
            }
            TutorialLayer(
                state = tutorial ?: TutorialState(TutorialPhase.Hidden),
                anchors = anchors,
                compact = maxWidth < Ds.railBreakpoint,
                onGiftContinue = vm::tutorialContinue,
                onStart = vm::tutorialStart,
                onBack = vm::tutorialBack,
                onNext = vm::tutorialNext,
                onSkip = vm::tutorialSkip
            )
        }
        }
    }

    @Composable
    private fun TabContent(tab: Int, select: (Int) -> Unit, tutorialOnMore: Boolean) {
        when (tab) {
            0 -> DashboardScreen(vm, select)
            1 -> StudentsScreen(vm)
            2 -> AttendanceScreen(vm)
            3 -> FeesScreen(vm)
            else -> MoreScreen(vm, forceRoot = tutorialOnMore)
        }
    }
}
