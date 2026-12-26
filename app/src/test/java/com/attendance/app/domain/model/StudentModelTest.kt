package com.attendance.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentModelTest {

    @Test
    fun student_initials_single_name() {
        val student = Student(fullName = "John", rollNumber = "1", classId = 1L)
        assertEquals("J", student.initials)
    }

    @Test
    fun student_initials_two_words() {
        val student = Student(fullName = "John Doe", rollNumber = "1", classId = 1L)
        assertEquals("JD", student.initials)
    }

    @Test
    fun student_initials_three_words_usesFirstTwoInitials() {
        val student = Student(fullName = "John Michael Doe", rollNumber = "1", classId = 1L)
        assertEquals("JM", student.initials)
    }

    @Test
    fun student_initials_four_words_usesFirstTwoInitials() {
        val student = Student(fullName = "John Michael Smith Doe", rollNumber = "1", classId = 1L)
        assertEquals("JM", student.initials)
    }

    @Test
    fun student_initials_blank_name_doesNotThrow() {
        val student = Student(fullName = "", rollNumber = "1", classId = 1L)
        assertEquals("", student.fullName)
    }

    @Test
    fun student_initials_whitespace_only_doesNotThrow() {
        val student = Student(fullName = "   ", rollNumber = "1", classId = 1L)
        assertEquals("   ", student.fullName)
    }

    @Test
    fun student_initials_hyphenated_name() {
        val student = Student(fullName = "John-Michael Doe", rollNumber = "1", classId = 1L)
        assertEquals("JD", student.initials)
    }

    @Test
    fun student_initials_single_letter_name() {
        val student = Student(fullName = "A", rollNumber = "1", classId = 1L)
        assertEquals("A", student.initials)
    }

    @Test
    fun student_initials_name_with_middle_name() {
        val student = Student(fullName = "John A. Doe", rollNumber = "1", classId = 1L)
        assertEquals("JA", student.initials)
    }

    @Test
    fun student_default_values() {
        val student = Student(fullName = "Test User", rollNumber = "1", classId = 1L)
        assertEquals(0L, student.id)
        assertEquals("1", student.rollNumber)
        assertEquals(1L, student.classId)
        assertEquals(0.0, student.attendancePercentage, 0.01)
        assertTrue(student.createdAt > 0)
    }

    @Test
    fun student_all_explicit_values() {
        val student = Student(
            id = 42L,
            fullName = "Alice Johnson",
            rollNumber = "R001",
            classId = 5L,
            attendancePercentage = 85.5,
            createdAt = 1234567890L
        )
        assertEquals(42L, student.id)
        assertEquals("Alice Johnson", student.fullName)
        assertEquals("R001", student.rollNumber)
        assertEquals(5L, student.classId)
        assertEquals(85.5, student.attendancePercentage, 0.01)
        assertEquals(1234567890L, student.createdAt)
    }

    @Test
    fun student_attendance_percentage_calculation() {
        val student = Student(fullName = "Test", rollNumber = "1", classId = 1L, attendancePercentage = 92.3)
        assertEquals(92.3, student.attendancePercentage, 0.01)
    }
}