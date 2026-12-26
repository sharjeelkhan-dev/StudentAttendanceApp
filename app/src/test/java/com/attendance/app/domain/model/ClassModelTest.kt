package com.attendance.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassModelTest {

    @Test
    fun classModel_defaultValues() {
        val model = ClassModel(name = "Math", section = "A")
        assertNotNull(model)
        assertEquals(0L, model.id)
        assertEquals("Math", model.name)
        assertEquals("A", model.section)
        assertEquals(0, model.studentCount)
        assertTrue(model.createdAt > 0)
    }

    @Test
    fun classModel_allValuesExplicit() {
        val model = ClassModel(
            id = 7L,
            name = "Physics",
            section = "B",
            studentCount = 30,
            createdAt = 9876543210L
        )
        assertEquals(7L, model.id)
        assertEquals("Physics", model.name)
        assertEquals("B", model.section)
        assertEquals(30, model.studentCount)
        assertEquals(9876543210L, model.createdAt)
    }

    @Test
    fun classModel_emptyName_storesEmptyWithoutCrashing() {
        val model = ClassModel(name = "", section = "A")
        assertEquals("", model.name)
        assertTrue(model.name.isBlank())
    }

    @Test
    fun classModel_emptySection_storesEmptyWithoutCrashing() {
        val model = ClassModel(name = "Math", section = "")
        assertEquals("", model.section)
        assertTrue(model.section.isBlank())
    }

    @Test
    fun classModel_veryLargeStudentCount() {
        val model = ClassModel(name = "Math", section = "A", studentCount = 9999)
        assertEquals(9999, model.studentCount)
    }

    @Test
    fun classModel_zeroStudentCount() {
        val model = ClassModel(name = "Math", section = "A", studentCount = 0)
        assertEquals(0, model.studentCount)
    }

    @Test
    fun classModel_specialCharactersInName() {
        val model = ClassModel(name = "Math's Class", section = "A")
        assertEquals("Math's Class", model.name)
    }

    @Test
    fun classModel_singleCharacterSection() {
        val model = ClassModel(name = "Math", section = "X")
        assertEquals("X", model.section)
    }

    @Test
    fun classModel_specialCharactersInSection() {
        val model = ClassModel(name = "Math", section = "1A")
        assertEquals("1A", model.section)
    }

    @Test
    fun classModel_negativeStudentCount_doesNotCrash() {
        val model = ClassModel(name = "Math", section = "A", studentCount = -1)
        assertNotNull(model)
        assertEquals(-1, model.studentCount)
    }
}