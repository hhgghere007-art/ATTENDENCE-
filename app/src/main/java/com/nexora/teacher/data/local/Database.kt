package com.nexora.teacher.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassDao {
    @Query("SELECT * FROM classes ORDER BY name") fun observeAll(): Flow<List<ClassEntity>>
    @Insert suspend fun insert(item: ClassEntity): Long
    @Update suspend fun update(item: ClassEntity)
    @Delete suspend fun delete(item: ClassEntity)
}

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY classId, roll") fun observeAll(): Flow<List<StudentEntity>>
    @Insert suspend fun insert(item: StudentEntity): Long
    @Update suspend fun update(item: StudentEntity)
    @Delete suspend fun delete(item: StudentEntity)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance WHERE classId = :classId AND date = :date")
    fun observeDay(classId: Long, date: String): Flow<List<AttendanceEntity>>
    @Query("SELECT * FROM attendance ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<AttendanceEntity>>
    @Query("SELECT * FROM attendance WHERE studentId = :studentId ORDER BY date DESC")
    fun observeStudent(studentId: Long): Flow<List<AttendanceEntity>>
    @Query("SELECT * FROM attendance WHERE classId = :classId AND date LIKE :month || '%'")
    fun observeMonth(classId: Long, month: String): Flow<List<AttendanceEntity>>
    // Upsert matches on primary key: pass the existing id when editing.
    @Upsert suspend fun save(items: List<AttendanceEntity>)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE deleted = 0 ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<PaymentEntity>>
    @Insert suspend fun insert(item: PaymentEntity): Long
    @Update suspend fun update(item: PaymentEntity)
    @Query("UPDATE payments SET deleted = 1 WHERE id = :id") suspend fun softDelete(id: Long)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1") fun observe(): Flow<TeacherSettingsEntity?>
    @Upsert suspend fun save(item: TeacherSettingsEntity)
}

@Database(
    entities = [ClassEntity::class, StudentEntity::class, AttendanceEntity::class,
        PaymentEntity::class, TeacherSettingsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun classes(): ClassDao
    abstract fun students(): StudentDao
    abstract fun attendance(): AttendanceDao
    abstract fun payments(): PaymentDao
    abstract fun settings(): SettingsDao
    abstract fun backup(): BackupDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, "teacher.db"
            ).build().also { instance = it }
        }
    }
}
