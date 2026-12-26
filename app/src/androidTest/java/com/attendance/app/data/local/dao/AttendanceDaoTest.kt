package com.attendance.app.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.attendance.app.data.local.AppDatabase
import com.attendance.app.data.local.entity.ClassEntity
import com.attendance.app.data.local.entity.StudentEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AttendanceDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var studentDao: StudentDao
    private lateinit var classDao: ClassDao
    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        studentDao = db.studentDao()
        classDao = db.classDao()
    }
    @After
    fun closeDb() {
        db.close()
    }
    @Test
    fun insertAndReadStudent() = runTest {
        val insertedClassId = classDao.insertClass(
            ClassEntity(
                id = 0L,
                name = "CS-101"
            )
        )
        val student = StudentEntity(
            id = 0L,
            fullName = "Test Student",
            rollNumber = "S001",
            classId = insertedClassId
        )
        val insertedStudentId = studentDao.insertStudent(student)
        val retrieved = studentDao.getStudentById(insertedStudentId)
        assertNotNull(retrieved)
        assertEquals("Test Student", retrieved?.fullName)
        assertEquals("S001", retrieved?.rollNumber)
        assertEquals(insertedClassId, retrieved?.classId)
    }
}