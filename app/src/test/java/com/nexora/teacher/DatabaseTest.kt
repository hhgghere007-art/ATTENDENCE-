package com.nexora.teacher

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.nexora.teacher.data.local.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DatabaseTest {
    private lateinit var db: AppDatabase
    private val student = StudentEntity(1, "Rafi", 1, 1)

    @Before fun open() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .allowMainThreadQueries().build()
        runBlocking {
            db.classes().insert(ClassEntity(1, "Six"))
            db.students().insert(student)
        }
    }

    @After fun close() = db.close()

    private suspend fun rejected(block: suspend () -> Unit) {
        try {
            block()
            fail("Expected a constraint error")
        } catch (e: SQLiteConstraintException) {
            // expected
        }
    }

    @Test fun studentCrud() = runBlocking {
        db.students().update(student.copy(name = "Karim"))
        assertEquals("Karim", db.students().observeAll().first().single().name)
        db.students().delete(student)
        assertTrue(db.students().observeAll().first().isEmpty())
    }

    @Test fun integrity() = runBlocking {
        rejected { db.students().insert(student.copy(id = 2)) } // duplicate roll
        rejected { db.students().insert(student.copy(id = 3, roll = 2, classId = 99)) }
        rejected { db.classes().delete(ClassEntity(1, "Six")) }
    }

    @Test fun attendanceNotDuplicated() = runBlocking {
        val row = AttendanceEntity(studentId = 1, classId = 1, date = "2026-01-01",
            status = AttendanceStatus.PRESENT)
        db.attendance().save(listOf(row))
        db.attendance().save(listOf(row))
        assertEquals(1, db.attendance().observeDay(1, "2026-01-01").first().size)
    }

    @Test fun paymentsAndCascade() = runBlocking {
        val id = db.payments().insert(PaymentEntity(studentId = 1, amountPaisa = 100,
            date = "2026-01-01", method = PaymentMethod.CASH))
        assertEquals(1, db.payments().observeAll().first().size)
        db.payments().softDelete(id)
        assertTrue(db.payments().observeAll().first().isEmpty())
        db.students().delete(student)
        assertTrue(db.backup().payments().isEmpty())
    }
}
