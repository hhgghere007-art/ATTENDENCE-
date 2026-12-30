package com.nexora.teacher.ui

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import android.os.SystemClock
import com.nexora.teacher.security.Pin
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.nexora.teacher.data.local.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SchoolViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    val classes = db.classes().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val students = db.students().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    var error by mutableStateOf<String?>(null)

    private fun write(conflict: String, done: () -> Unit, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
                error = null
                done()
            } catch (e: SQLiteConstraintException) {
                error = conflict
            }
        }
    }

    fun attendanceDay(classId: Long, date: String) = db.attendance().observeDay(classId, date)
    fun attendanceMonth(classId: Long, month: String) = db.attendance().observeMonth(classId, month)
    fun attendanceHistory(studentId: Long) = db.attendance().observeStudent(studentId)
    fun saveAttendance(items: List<AttendanceEntity>, done: () -> Unit) =
        write("Could not save attendance", done) { db.attendance().save(items) }

    val payments = db.payments().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    /** An edit voids the old row and adds a new one, so history is kept. */
    fun savePayment(item: PaymentEntity, done: () -> Unit) = write("Could not save payment", done) {
        db.withTransaction {
            if (item.id != 0L) db.payments().softDelete(item.id)
            db.payments().insert(item.copy(id = 0))
        }
    }
    fun deletePayment(id: Long) = write("Could not delete payment", {}) { db.payments().softDelete(id) }

    val attendance = db.attendance().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    /** Null while loading; a blank name means first-launch setup is needed. */
    val settings = db.settings().observe().map { it ?: TeacherSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private val prefs = app.getSharedPreferences("ui", 0)
    var theme by mutableStateOf(prefs.getString("theme", "System")!!)
        private set
    var unlocked by mutableStateOf(false)
    var stoppedAt = 0L
    private var failures = 0
    private var blockedUntil = 0L

    init { Lang.bengali = prefs.getBoolean("bengali", false) }

    fun chooseLanguage(bengali: Boolean) {
        Lang.bengali = bengali
        prefs.edit().putBoolean("bengali", bengali).apply()
    }
    fun chooseTheme(value: String) {
        theme = value
        prefs.edit().putString("theme", value).apply()
    }
    fun saveName(name: String) {
        val current = settings.value ?: return
        viewModelScope.launch { db.settings().save(current.copy(teacherName = name.trim())) }
    }
    private suspend fun matches(pin: String): Boolean {
        val s = settings.value ?: return false
        val hash = s.pinHash ?: return true
        return withContext(Dispatchers.Default) { Pin.verify(pin, s.pinSalt!!, hash) }
    }
    fun unlock(pin: String, result: (String?) -> Unit) {
        if (SystemClock.elapsedRealtime() < blockedUntil) return result("Too many attempts. Wait 30 seconds")
        viewModelScope.launch {
            if (matches(pin)) {
                failures = 0
                unlocked = true
                result(null)
            } else {
                if (++failures >= 5) {
                    failures = 0
                    blockedUntil = SystemClock.elapsedRealtime() + 30_000
                }
                result("Wrong PIN")
            }
        }
    }
    /** An empty new PIN removes the lock. */
    fun changePin(old: String, new: String, result: (String) -> Unit) {
        viewModelScope.launch {
            if (!matches(old)) return@launch result("Current PIN is wrong")
            val salt = if (new.isEmpty()) null else Pin.newSalt()
            val hash = salt?.let { withContext(Dispatchers.Default) { Pin.hash(new, it) } }
            db.settings().save(settings.value!!.copy(pinHash = hash, pinSalt = salt))
            unlocked = true
            result(if (new.isEmpty()) "PIN removed" else "PIN saved")
        }
    }

    fun saveClass(item: ClassEntity, done: () -> Unit) = write("Class already exists", done) {
        if (item.id == 0L) db.classes().insert(item) else db.classes().update(item)
    }
    fun deleteClass(item: ClassEntity, done: () -> Unit) =
        write("Class has students or records", done) { db.classes().delete(item) }
    fun saveStudent(item: StudentEntity, done: () -> Unit) =
        write("Roll number already used in this class", done) {
            if (item.id == 0L) db.students().insert(item) else db.students().update(item)
        }
    fun deleteStudent(item: StudentEntity, done: () -> Unit) =
        write("Could not delete", done) { db.students().delete(item) }
}
