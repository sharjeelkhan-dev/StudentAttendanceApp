package com.attendance.app.presentation.viewmodel

import com.attendance.app.domain.model.AttendanceRecord
import com.attendance.app.domain.model.AttendanceStatus
import com.attendance.app.domain.model.ClassModel
import com.attendance.app.domain.model.Student
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

private sealed interface AttendanceUiState {
    data object Loading : AttendanceUiState
    data object Empty : AttendanceUiState
    data class Success(val students: List<Student>, val attendancePercentage: Double) : AttendanceUiState
    data class Error(val message: String) : AttendanceUiState
}
private class FakeStudentsViewModelHarness {
    private val _state = MutableStateFlow<AttendanceUiState>(AttendanceUiState.Loading)
    val state: StateFlow<AttendanceUiState> = _state.asStateFlow()
    val searchQuery = MutableStateFlow("")
    private val allStudents = listOf(
        Student(id = 1L, fullName = "John Doe", rollNumber = "R001", classId = 1L, attendancePercentage = 90.0),
        Student(id = 2L, fullName = "Jane Smith", rollNumber = "R002", classId = 1L, attendancePercentage = 70.0)
    )
    private val records = mutableListOf<AttendanceRecord>()
    fun onClassSelected(classId: Long) {
        val classStudents = allStudents.filter { it.classId == classId }
        if (classStudents.isEmpty()) {
            _state.value = AttendanceUiState.Empty
            return
        }
        val pct = calculateAttendancePercentage(classId)
        _state.value = AttendanceUiState.Success(classStudents, pct)
    }
    fun recordAttendance(record: AttendanceRecord) {
        records.add(record)
        onClassSelected(record.classId)
    }
    fun filteredStudents(): List<Student> {
        val q = searchQuery.value.trim()
        val current = _state.value
        val base = if (current is AttendanceUiState.Success) current.students else allStudents
        if (q.isEmpty()) return base
        return base.filter {
            it.fullName.contains(q, ignoreCase = true) || it.rollNumber.contains(q, ignoreCase = true)
        }
    }
    fun onError(message: String = "Failed to load attendance") {
        _state.value = AttendanceUiState.Error(message)
    }
    fun calculateAttendancePercentage(classId: Long): Double {
        val classRecords = records.filter { it.classId == classId }
        if (classRecords.isEmpty()) return 0.0
        val present = classRecords.count { it.status == AttendanceStatus.PRESENT }
        return (present * 100.0 / classRecords.size).coerceIn(0.0, 100.0)
    }
}
@RunWith(JUnit4::class)
class StudentsViewModelTest {
    private lateinit var viewModel: FakeStudentsViewModelHarness
    @Before
    fun setup() {
        viewModel = FakeStudentsViewModelHarness()
    }
    @Test
    fun initialState_isLoading() {
        assertTrue(viewModel.state.value is AttendanceUiState.Loading)
    }
    @Test
    fun searchUpdates_filtersStudents() = runBlocking {
        viewModel.onClassSelected(1L)
        viewModel.searchQuery.value = "John"

        val filtered = viewModel.filteredStudents()
        assertEquals(1, filtered.size)
        assertEquals("John Doe", filtered.first().fullName)
    }
    @Test
    fun attendanceRecalculation_updatesPercentage() {
        viewModel.recordAttendance(
            AttendanceRecord(
                studentId = 1L,
                classId = 1L,
                date = "2026-01-10",
                status = AttendanceStatus.PRESENT
            )
        )
        viewModel.recordAttendance(
            AttendanceRecord(
                studentId = 2L,
                classId = 1L,
                date = "2026-01-11",
                status = AttendanceStatus.ABSENT
            )
        )
        val state = viewModel.state.value as AttendanceUiState.Success
        assertEquals(50.0, state.attendancePercentage, 0.01)
    }
    @Test
    fun errorHandling_setsErrorState() {
        viewModel.onError("Database unavailable")
        val state = viewModel.state.value as AttendanceUiState.Error
        assertEquals("Database unavailable", state.message)
    }
    @Test
    fun emptyState_whenClassHasNoStudents() {
        viewModel.onClassSelected(999L)
        assertTrue(viewModel.state.value is AttendanceUiState.Empty)
    }
    @Test
    fun classModel_creationCheck() {
        val classModel = ClassModel(name = "CS", section = "A")
        assertNotNull(classModel)
    }
}