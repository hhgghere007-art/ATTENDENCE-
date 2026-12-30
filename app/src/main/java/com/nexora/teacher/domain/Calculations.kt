package com.nexora.teacher.domain

enum class FeeStatus { PAID, PARTIAL, UNPAID }

object Calculations {
    /** Negative result means the student paid in advance. */
    fun due(payable: Long, payments: List<Long>): Long {
        require(payable >= 0 && payments.all { it > 0 }) { "Invalid amount" }
        return payable - payments.sum()
    }

    fun status(payable: Long, payments: List<Long>): FeeStatus {
        val due = due(payable, payments)
        return when {
            due <= 0 -> FeeStatus.PAID
            payments.isEmpty() -> FeeStatus.UNPAID
            else -> FeeStatus.PARTIAL
        }
    }

    /** Late counts as attended; leave is excluded from the total. */
    fun attendancePercent(present: Int, late: Int, absent: Int): Double {
        val total = present + late + absent
        return if (total == 0) 0.0 else (present + late) * 100.0 / total
    }
}
