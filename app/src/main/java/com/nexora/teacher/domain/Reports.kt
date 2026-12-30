package com.nexora.teacher.domain

import com.nexora.teacher.data.local.*

/** Labels used inside generated report documents; localized by the UI layer. */
data class ReportLabels(
    val present: String = "Present",
    val absent: String = "Absent",
    val late: String = "Late",
    val leave: String = "Leave",
    val notMarked: String = "Not marked",
    val classLabel: String = "Class",
    val total: String = "Total",
    val payable: String = "payable",
    val due: String = "due",
    val statusText: (AttendanceStatus) -> String = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
    val methodText: (PaymentMethod) -> String = { it.name.lowercase().replaceFirstChar(Char::uppercase) }
)

object Reports {
    private fun who(s: StudentEntity) = "${s.roll}. ${s.name}"

    private fun count(r: List<AttendanceEntity>, l: ReportLabels): String {
        fun n(s: AttendanceStatus) = r.count { it.status == s }
        val p = n(AttendanceStatus.PRESENT)
        val a = n(AttendanceStatus.ABSENT)
        val late = n(AttendanceStatus.LATE)
        val percent = if (p + a + late == 0) "-" else "%.0f%%".format(Calculations.attendancePercent(p, late, a))
        return "${l.present} $p, ${l.absent} $a, ${l.late} $late, ${l.leave} ${n(AttendanceStatus.LEAVE)}, $percent"
    }

    fun daily(date: String, classes: List<ClassEntity>, students: List<StudentEntity>,
              records: List<AttendanceEntity>, l: ReportLabels = ReportLabels()): List<String> =
        classes.flatMap { c ->
            val day = records.filter { it.date == date && it.classId == c.id }
            if (day.isEmpty()) emptyList() else listOf("${l.classLabel} ${c.name}: ${count(day, l)}") +
                students.filter { it.classId == c.id }.map { s ->
                    "  ${who(s)} - ${day.find { it.studentId == s.id }?.status?.let(l.statusText) ?: l.notMarked}"
                }
        }

    fun monthly(month: String, classes: List<ClassEntity>, students: List<StudentEntity>,
                records: List<AttendanceEntity>, l: ReportLabels = ReportLabels()): List<String> =
        classes.flatMap { c ->
            val rows = records.filter { it.date.startsWith(month) && it.classId == c.id }
            if (rows.isEmpty()) emptyList() else listOf("${l.classLabel} ${c.name}") +
                students.filter { it.classId == c.id }.map { s ->
                    "  ${who(s)}: ${count(rows.filter { it.studentId == s.id }, l)}"
                }
        }

    fun history(student: StudentEntity, records: List<AttendanceEntity>,
                l: ReportLabels = ReportLabels()): List<String> {
        val own = records.filter { it.studentId == student.id }
        return listOf(who(student), count(own, l)) +
            own.map { "${it.date}: ${l.statusText(it.status)}" }
    }

    fun payments(students: List<StudentEntity>, payments: List<PaymentEntity>,
                 l: ReportLabels = ReportLabels()): List<String> =
        payments.map { p ->
            val name = students.find { it.id == p.studentId }?.let(::who).orEmpty()
            "${p.date}  $name  ${Money.format(p.amountPaisa)}  ${l.methodText(p.method)}"
        } + "${l.total}: ${Money.format(payments.sumOf { it.amountPaisa })}"

    fun dues(status: FeeStatus, students: List<StudentEntity>,
             payments: List<PaymentEntity>, l: ReportLabels = ReportLabels()): List<String> =
        students.mapNotNull { s ->
            val paid = payments.filter { it.studentId == s.id }.map { it.amountPaisa }
            if (s.totalPayablePaisa > 0 && Calculations.status(s.totalPayablePaisa, paid) == status)
                "${who(s)}: ${l.payable} ${Money.format(s.totalPayablePaisa)}, " +
                    "${l.due} ${Money.format(Calculations.due(s.totalPayablePaisa, paid))}"
            else null
        }
}
