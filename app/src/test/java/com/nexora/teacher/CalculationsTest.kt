package com.nexora.teacher

import com.nexora.teacher.domain.Calculations
import com.nexora.teacher.domain.FeeStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculationsTest {
    @Test fun partialPayment() {
        assertEquals(400L, Calculations.due(1000, listOf(600)))
        assertEquals(FeeStatus.PARTIAL, Calculations.status(1000, listOf(600)))
    }
    @Test fun unpaidAndPaid() {
        assertEquals(FeeStatus.UNPAID, Calculations.status(1000, emptyList()))
        assertEquals(FeeStatus.PAID, Calculations.status(1000, listOf(500, 500)))
    }
    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativePayment() { Calculations.due(1000, listOf(-1)) }
    @Test fun attendance() {
        assertEquals(75.0, Calculations.attendancePercent(2, 1, 1), 0.001)
        assertEquals(0.0, Calculations.attendancePercent(0, 0, 0), 0.001)
    }
}
