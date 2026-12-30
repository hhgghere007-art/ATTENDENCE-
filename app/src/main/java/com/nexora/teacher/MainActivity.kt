package com.nexora.teacher

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.teacher.ui.*

class MainActivity : ComponentActivity() {
    private val vm: SchoolViewModel by viewModels()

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
            NexoraTheme(vm.theme) {
                val settings by vm.settings.collectAsStateWithLifecycle()
                // Keeps screen state while the lock screen is showing.
                val holder = rememberSaveableStateHolder()
                Surface(Modifier.fillMaxSize()) {
                    val s = settings
                    when {
                        s == null -> Unit
                        s.teacherName.isBlank() -> SetupScreen(vm)
                        s.pinHash != null && !vm.unlocked -> LockScreen(vm)
                        else -> holder.SaveableStateProvider("main") { Main() }
                    }
                }
            }
        }
    }

    @Composable
    private fun Main() {
        var tab by rememberSaveable { mutableStateOf(0) }
        Scaffold(bottomBar = {
            NavigationBar {
                listOf("Home", "Students", "Attendance", "Fees", "More").forEachIndexed { i, label ->
                    NavigationBarItem(tab == i, { tab = i; vm.error = null },
                        icon = { Text(tr(label).take(1)) }, label = { Text(tr(label)) })
                }
            }
        }) { padding ->
            Box(Modifier.padding(padding)) {
                when (tab) {
                    0 -> DashboardScreen(vm) { tab = it }
                    1 -> StudentsScreen(vm)
                    2 -> AttendanceScreen(vm)
                    3 -> FeesScreen(vm)
                    else -> MoreScreen(vm)
                }
            }
        }
    }
}
