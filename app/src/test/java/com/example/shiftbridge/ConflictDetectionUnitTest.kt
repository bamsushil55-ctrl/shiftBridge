package com.example.shiftbridge

import com.example.shiftbridge.data.local.entity.ClassPeriodEntity
import com.example.shiftbridge.data.local.entity.ShiftEntity
import com.example.shiftbridge.util.DateTimeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ConflictDetectionUnitTest {

    @Test
    fun testOverlapConflictDetected() {
        // Class: 10:00 - 12:00
        val classPeriod = ClassPeriodEntity(
            classId = 1,
            className = "CS101",
            classDate = "2025-10-24",
            startTime = "10:00",
            endTime = "12:00"
        )
        val classes = listOf(classPeriod)

        // Shift 1: 11:00 - 17:00 (Overlaps 11:00-12:00)
        val conflict = DateTimeUtils.findConflictingClass(
            shiftDate = "2025-10-24",
            startTime = "11:00",
            endTime = "17:00",
            classPeriods = classes
        )

        assertNotNull("Conflict should be detected!", conflict)
        assertEquals("CS101", conflict?.className)
    }

    @Test
    fun testNoOverlapConflict() {
        // Class: 10:00 - 12:00
        val classPeriod = ClassPeriodEntity(
            classId = 1,
            className = "CS101",
            classDate = "2025-10-24",
            startTime = "10:00",
            endTime = "12:00"
        )
        val classes = listOf(classPeriod)

        // Shift 2: 13:00 - 18:00 (After class ends)
        val conflict = DateTimeUtils.findConflictingClass(
            shiftDate = "2025-10-24",
            startTime = "13:00",
            endTime = "18:00",
            classPeriods = classes
        )

        assertNull("No conflict should be detected!", conflict)
    }

    @Test
    fun testDifferentDateNoConflict() {
        val classPeriod = ClassPeriodEntity(
            classId = 1,
            className = "Math 101",
            classDate = "2025-10-24",
            startTime = "10:00",
            endTime = "12:00"
        )
        val classes = listOf(classPeriod)

        // Shift on different date: 2025-10-25
        val conflict = DateTimeUtils.findConflictingClass(
            shiftDate = "2025-10-25",
            startTime = "10:00",
            endTime = "12:00",
            classPeriods = classes
        )

        assertNull("Different dates must not trigger conflict!", conflict)
    }

    @Test
    fun testShiftDurationCalculation() {
        val hours = DateTimeUtils.calculateDurationHours("09:00", "17:30")
        assertEquals(8.5, hours, 0.01)

        val text = DateTimeUtils.formatDurationText("09:00", "17:30")
        assertEquals("8 hrs 30 mins", text)
    }

    @Test
    fun testWeeklyHoursCalculation() {
        val currentDate = DateTimeUtils.getTodayDateString()
        val historicalDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(
            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -14) }.time
        )
        val shift1 = ShiftEntity(1, "Cafe", currentDate, "09:00", "17:00", "PLANNED") // 8.0 hrs
        val shift2 = ShiftEntity(2, "Library", currentDate, "10:00", "14:00", "COMPLETED") // 4.0 hrs
        val shift3 = ShiftEntity(3, "Bistro", currentDate, "12:00", "18:00", "PLANNED") // 6.0 hrs
        val historicalShift = ShiftEntity(4, "Archive", historicalDate, "09:00", "11:00", "PLANNED")

        val (planned, completed) = DateTimeUtils.calculateWeeklyHours(
            listOf(shift1, shift2, shift3, historicalShift)
        )
        assertEquals(14.0, planned, 0.01)
        assertEquals(4.0, completed, 0.01)
    }
}