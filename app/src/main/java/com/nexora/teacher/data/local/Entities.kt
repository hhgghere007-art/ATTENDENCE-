package com.nexora.teacher.data.local

import androidx.room.*

@Entity(tableName = "classes", indices = [Index("name", unique = true)])
data class ClassEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String)

@Entity(
    tableName = "students",
    foreignKeys = [ForeignKey(ClassEntity::class, ["id"], ["classId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("classId", "roll", unique = true)]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val roll: Int,
    val classId: Long,
    val phone: String? = null,
    val totalPayablePaisa: Long = 0
)

enum class AttendanceStatus { PRESENT, ABSENT, LATE, LEAVE }

@Entity(
    tableName = "attendance",
    foreignKeys = [
        ForeignKey(StudentEntity::class, ["id"], ["studentId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(ClassEntity::class, ["id"], ["classId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("studentId", "classId", "date", unique = true), Index("classId", "date")]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val classId: Long,
    val date: String, // yyyy-MM-dd
    val status: AttendanceStatus
)

enum class PaymentMethod { CASH, BKASH, NAGAD, BANK, OTHER }

@Entity(
    tableName = "payments",
    foreignKeys = [ForeignKey(StudentEntity::class, ["id"], ["studentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("studentId")]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val amountPaisa: Long,
    val date: String,
    val method: PaymentMethod,
    val description: String = "",
    val deleted: Boolean = false
)

@Entity(tableName = "settings")
data class TeacherSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val teacherName: String = "",
    val pinHash: String? = null,
    val pinSalt: String? = null
)
