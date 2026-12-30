package com.nexora.teacher.domain

import com.nexora.teacher.data.local.*

object Reports {
    private fun who(s: StudentEntity) = "${s.roll}. ${s.name}"
    private fun count(r: List<AttendanceEntity>): String {
        fun n(s: AttendanceStatus) = r.count { it.status == s }
        val p = n(AttendanceStatus.PRESENT)
        val a = n(AttendanceStatus.ABSENT)
        val l = n(AttendanceStatus.LATE)
        val percent = if (p + a + l == 0) "-" else "%.0f%%".format(Calculations.attendancePercent(p, l, a))
        return "Present $p, Absent $a, Late $l, Leave ${n(AttendanceStatus.LEAVE)}, $percent"
    }

    fun daily(date: String, classes: List<ClassEntity>, students: List<StudentEntity>,
              records: List<AttendanceEntity>): List<String> = classes.flatMap { c ->
        val day = records.filter { it.date == date && it.classId == c.id }
        if (day.isEmpty()) emptyList() else listOf("Class ${c.name}: ${count(day)}") +
            students.filter { it.classId == c.id }.map { s ->
                "  ${who(s)} - ${day.find { it.studentId == s.id }?.status ?: "Not marked"}"
            }
    }

    fun monthly(month: String, classes: List<ClassEntity>, students: List<StudentEntity>,
                records: List<AttendanceEntity>): List<String> = classes.flatMap { c ->
        val rows = records.filter { it.date.startsWith(month) && it.classId == c.id }
        if (rows.isEmpty()) emptyList() else listOf("Class ${c.name}") +
            students.filter { it.classId == c.id }.map { s ->
                "  ${who(s)}: ${count(rows.filter { it.studentId == s.id })}"
            }
    }

    fun history(student: StudentEntity, records: List<AttendanceEntity>): List<String> {
        val own = records.filter { it.studentId == student.id }
        return listOf(who(student), count(own)) + own.map { "${it.date}: ${it.status}" }
    }

    fun payments(students: List<StudentEntity>, payments: List<PaymentEntity>): List<String> =
        payments.map { p ->
            val name = students.find { it.id == p.studentId }?.let(::who).orEmpty()
            "${p.date}  $name  ${Money.format(p.amountPaisa)}  ${p.method}"
        } + "Total: ${Money.format(payments.sumOf { it.amountPaisa })}"

    fun dues(status: FeeStatus, students: List<StudentEntity>,
             payments: List<PaymentEntity>): List<String> = students.mapNotNull { s ->
        val paid = payments.filter { it.studentId == s.id }.map { it.amountPaisa }
        if (s.totalPayablePaisa > 0 && Calculations.status(s.totalPayablePaisa, paid) == status)
            "${who(s)}: payable ${Money.format(s.totalPayablePaisa)}, " +
                "due ${Money.format(Calculations.due(s.totalPayablePaisa, paid))}"
        else null
    }
}
