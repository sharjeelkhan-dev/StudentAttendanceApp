package com.attendance.app.domain.model

import org.junit.Test
import org.junit.Assert.assertEquals

class AttendanceCalculationTest {

    @Test
    fun `zero records returns zero percentage`() {
        val result = calculatePercentage(0, 0)
        assertEquals(0.0, result, 0.0)
    }

    @Test
    fun `all present returns 100 percentage`() {
        val result = calculatePercentage(10, 10)
        assertEquals(100.0, result, 0.0)
    }

    private fun calculatePercentage(presentCount: Int, totalCount: Int): Double {
        if (totalCount == 0) return 0.0
        return (presentCount.toDouble() / totalCount.toDouble()) * 100.0
    }
}