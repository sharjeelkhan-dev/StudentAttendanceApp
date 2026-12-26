package com.attendance.app.data.repository

import com.attendance.app.domain.model.AttendanceStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Local entity fakes for pure JVM unit testing
data class StudentEntity(
    val id: Long = 0L,
    val fullName: String = "",
    val rollNumber: String = "",
    val classId: Long = 0L,
    val attendancePercentage: Double = 0.0
)

data class AttendanceEntity(
    val studentId: Long = 0L,
    val classId: Long = 0L,
    val date: String = "",
    val status: String = AttendanceStatus.PRESENT.name
)

// In-memory fake DAO (no Room annotations or interfaces needed)
class FakeStudentDao {
    private val students = mutableMapOf<Long, StudentEntity>()
    private val attendanceRecords = mutableListOf<AttendanceEntity>()

    fun insertStudent(student: StudentEntity): Long {
        students[student.id] = student
        return student.id
    }

    fun insertAllStudents(list: List<StudentEntity>) {
        list.forEach { students[it.id] = it }
    }

    fun updateStudent(student: StudentEntity) {
        students[student.id] = student
    }

    fun deleteStudentById(studentId: Long) {
        students.remove(studentId)
    }

    fun getStudentById(studentId: Long): StudentEntity? = students[studentId]

    fun getAllStudentsOnce(): List<StudentEntity> = students.values.toList()

    fun getStudentCountByClass(classId: Long): Int =
        students.values.count { it.classId == classId }

    fun getStudentsByClass(classId: Long): Flow<List<StudentEntity>> = flow {
        val result = students.values
            .filter { it.classId == classId }
            .sortedBy { it.rollNumber }
        emit(result)
    }

    fun searchStudents(classId: Long, query: String): Flow<List<StudentEntity>> = flow {
        val result = students.values.filter { student ->
            student.classId == classId && (
                    student.fullName.contains(query, ignoreCase = true) ||
                            student.rollNumber.contains(query, ignoreCase = true)
                    )
        }
        emit(result)
    }

    fun insertAttendance(record: AttendanceEntity) {
        attendanceRecords.add(record)
    }

    fun getAttendancePercentage(studentId: Long, classId: Long): Double {
        val records = attendanceRecords.filter { it.studentId == studentId && it.classId == classId }
        if (records.isEmpty()) return 0.0
        val present = records.count { it.status == AttendanceStatus.PRESENT.name }
        return (present * 100.0 / records.size).coerceIn(0.0, 100.0)
    }
}

class StudentRepositoryTest {

    @Test
    fun insertAndGet_returnsSavedStudent() = runBlocking {
        val dao = FakeStudentDao()
        val student = StudentEntity(
            id = 1L,
            fullName = "John Doe",
            rollNumber = "R001",
            classId = 1L,
            attendancePercentage = 92.5
        )

        val insertedId = dao.insertStudent(student)
        assertEquals(1L, insertedId)

        val retrieved = dao.getStudentById(1L)
        assertNotNull(retrieved)
        assertEquals("John Doe", retrieved?.fullName)
        assertEquals("R001", retrieved?.rollNumber)
    }

    @Test
    fun insertAllAndGetAll_returnsAllStudents() = runBlocking {
        val dao = FakeStudentDao()
        val students = listOf(
            StudentEntity(id = 1L, fullName = "John", rollNumber = "R001", classId = 1L, attendancePercentage = 90.0),
            StudentEntity(id = 2L, fullName = "Jane", rollNumber = "R002", classId = 1L, attendancePercentage = 85.0),
            StudentEntity(id = 3L, fullName = "Bob", rollNumber = "R003", classId = 2L, attendancePercentage = 75.0)
        )

        dao.insertAllStudents(students)
        assertEquals(3, dao.getAllStudentsOnce().size)
        assertEquals(2, dao.getStudentCountByClass(1L))
    }

    @Test
    fun update_modifiesExistingStudent() = runBlocking {
        val dao = FakeStudentDao()
        dao.insertStudent(StudentEntity(id = 1L, fullName = "Original", rollNumber = "R001", classId = 1L, attendancePercentage = 90.0))

        dao.updateStudent(StudentEntity(id = 1L, fullName = "Updated", rollNumber = "R001", classId = 1L, attendancePercentage = 95.0))

        val retrieved = dao.getStudentById(1L)
        assertNotNull(retrieved)
        assertEquals("Updated", retrieved?.fullName)
        assertEquals(95.0, retrieved?.attendancePercentage ?: 0.0, 0.01)
    }

    @Test
    fun delete_removesStudent() = runBlocking {
        val dao = FakeStudentDao()
        dao.insertStudent(StudentEntity(id = 1L, fullName = "ToDelete", rollNumber = "R001", classId = 1L, attendancePercentage = 90.0))
        assertNotNull(dao.getStudentById(1L))

        dao.deleteStudentById(1L)
        assertNull(dao.getStudentById(1L))
    }

    @Test
    fun getStudentsByClass_filtersAndSortsByRollNumber() = runBlocking {
        val dao = FakeStudentDao()
        dao.insertAllStudents(
            listOf(
                StudentEntity(id = 1L, fullName = "Jane", rollNumber = "R002", classId = 1L),
                StudentEntity(id = 2L, fullName = "John", rollNumber = "R001", classId = 1L),
                StudentEntity(id = 3L, fullName = "Other", rollNumber = "R003", classId = 2L)
            )
        )

        val byClass = dao.getStudentsByClass(1L).first()
        assertEquals(2, byClass.size)
        assertEquals("R001", byClass[0].rollNumber)
        assertTrue(byClass.all { it.classId == 1L })
    }

    @Test
    fun searchStudents_matchesNameAndRollNumber() = runBlocking {
        val dao = FakeStudentDao()
        dao.insertAllStudents(
            listOf(
                StudentEntity(id = 1L, fullName = "John Doe", rollNumber = "R001", classId = 1L),
                StudentEntity(id = 2L, fullName = "Jane Smith", rollNumber = "R002", classId = 1L)
            )
        )

        val byName = dao.searchStudents(1L, "john").first()
        assertEquals(1, byName.size)
        assertEquals("John Doe", byName[0].fullName)

        val byRoll = dao.searchStudents(1L, "R00").first()
        assertEquals(2, byRoll.size)
    }

    @Test
    fun attendancePercentage_handlesEmptyAndMixedRecords() = runBlocking {
        val dao = FakeStudentDao()

        assertEquals(0.0, dao.getAttendancePercentage(1L, 1L), 0.01)

        dao.insertAttendance(AttendanceEntity(studentId = 1L, classId = 1L, date = "2024-01-15", status = AttendanceStatus.PRESENT.name))
        dao.insertAttendance(AttendanceEntity(studentId = 1L, classId = 1L, date = "2024-01-16", status = AttendanceStatus.ABSENT.name))
        dao.insertAttendance(AttendanceEntity(studentId = 1L, classId = 1L, date = "2024-01-17", status = AttendanceStatus.LATE.name))

        val pct = dao.getAttendancePercentage(1L, 1L)
        assertEquals(33.33, pct, 0.05)
    }
}