package com.attendance.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class AttendanceRecordModelTest {

    @Test
    fun attendanceRecord_defaultValues() {
        val record = AttendanceRecord(
            studentId = 1L,
            classId = 1L,
            date = "2024-01-15",
            status = AttendanceStatus.PRESENT
        )
        assertNotNull(record)
        assertEquals(0L, record.id)
        assertEquals(1L, record.studentId)
        assertEquals(1L, record.classId)
        assertEquals("2024-01-15", record.date)
        assertEquals(AttendanceStatus.PRESENT, record.status)
    }

    @Test
    fun attendanceRecord_allValuesExplicit() {
        val record = AttendanceRecord(
            id = 10L,
            studentId = 5L,
            classId = 2L,
            date = "2024-01-15",
            status = AttendanceStatus.LATE
        )
        assertEquals(10L, record.id)
        assertEquals(5L, record.studentId)
        assertEquals(2L, record.classId)
        assertEquals("2024-01-15", record.date)
        assertEquals(AttendanceStatus.LATE, record.status)
    }

    @Test
    fun attendanceStatus_enumValues() {
        assertAttendanceStatusEquals(AttendanceStatus.PRESENT, "PRESENT")
        assertAttendanceStatusEquals(AttendanceStatus.ABSENT, "ABSENT")
        assertAttendanceStatusEquals(AttendanceStatus.LATE, "LATE")
    }

    private fun assertAttendanceStatusEquals(status: AttendanceStatus, expected: String) {
        assertNotNull(status)
        assertEquals(expected, status.name)
    }

    @Test
    fun attendanceRecord_dateFormats() {
        val record1 = AttendanceRecord(
            studentId = 1L,
            classId = 1L,
            date = "2024-01-15",
            status = AttendanceStatus.PRESENT
        )
        val record2 = AttendanceRecord(
            studentId = 1L,
            classId = 1L,
            date = "15-01-2024",
            status = AttendanceStatus.ABSENT
        )
        val record3 = AttendanceRecord(
            studentId = 1L,
            classId = 1L,
            date = "20240115",
            status = AttendanceStatus.LATE
        )
        assertNotNull(record1)
        assertNotNull(record2)
        assertNotNull(record3)
    }

    @Test
    fun attendanceRecord_studentIdZero() {
        val record = AttendanceRecord(
            studentId = 0L,
            classId = 1L,
            date = "2024-01-15",
            status = AttendanceStatus.PRESENT
        )
        assertEquals(0L, record.studentId)
    }

    @Test
    fun attendanceRecord_classIdZero() {
        val record = AttendanceRecord(
            studentId = 1L,
            classId = 0L,
            date = "2024-01-15",
            status = AttendanceStatus.PRESENT
        )
        assertEquals(0L, record.classId)
    }
}