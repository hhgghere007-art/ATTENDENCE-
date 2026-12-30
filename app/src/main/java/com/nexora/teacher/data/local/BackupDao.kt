package com.nexora.teacher.data.local

import androidx.room.*

@Dao
interface BackupDao {
    @Query("SELECT * FROM classes") suspend fun classes(): List<ClassEntity>
    @Query("SELECT * FROM students") suspend fun students(): List<StudentEntity>
    @Query("SELECT * FROM attendance") suspend fun attendance(): List<AttendanceEntity>
    @Query("SELECT * FROM payments") suspend fun payments(): List<PaymentEntity>
    @Query("DELETE FROM attendance") suspend fun clearAttendance()
    @Query("DELETE FROM payments") suspend fun clearPayments()
    @Query("DELETE FROM students") suspend fun clearStudents()
    @Query("DELETE FROM classes") suspend fun clearClasses()
    @Insert suspend fun addClasses(items: List<ClassEntity>)
    @Insert suspend fun addStudents(items: List<StudentEntity>)
    @Insert suspend fun addAttendance(items: List<AttendanceEntity>)
    @Insert suspend fun addPayments(items: List<PaymentEntity>)
}
