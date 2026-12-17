package com.example.shiftbridge.util

import com.example.shiftbridge.data.local.entity.ClassPeriodEntity
import com.example.shiftbridge.data.local.entity.ShiftEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {

    private val dbDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
    private val dbTimeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val displayTimeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    fun getTodayDateString(): String {
        return dbDateFormat.format(Date())
    }

    fun getTodayDisplayHeader(): String {
        return SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date())
    }

    fun formatDisplayDate(dateStr: String): String {
        return try {
            val date = dbDateFormat.parse(dateStr)
            if (date != null) displayDateFormat.format(date) else dateStr
        } catch (e: Exception) {
            dateStr
        }
    }

    fun formatDisplayTime(timeStr: String): String {
        return try {
            val time = dbTimeFormat.parse(timeStr)
            if (time != null) displayTimeFormat.format(time) else timeStr
        } catch (e: Exception) {
            timeStr
        }
    }

    fun parseTimeToMinutes(timeStr: String): Int {
        return try {
            val parts = timeStr.split(":")
            if (parts.size == 2) {
                val hours = parts[0].toInt()
                val minutes = parts[1].toInt()
                hours * 60 + minutes
            } else 0
        } catch (e: Exception) {
            0
        }
    }

    fun calculateDurationHours(startTime: String, endTime: String): Double {
        val startMins = parseTimeToMinutes(startTime)
        val endMins = parseTimeToMinutes(endTime)
        if (endMins <= startMins) return 0.0
        val diffMins = endMins - startMins
        return diffMins / 60.0
    }

    fun formatDurationText(startTime: String, endTime: String): String {
        val startMins = parseTimeToMinutes(startTime)
        val endMins = parseTimeToMinutes(endTime)
        if (endMins <= startMins) return "0 mins"
        val diffMins = endMins - startMins
        val hours = diffMins / 60
        val mins = diffMins % 60
        return when {
            hours > 0 && mins > 0 -> "$hours hrs $mins mins"
            hours > 0 -> "$hours hrs"
            else -> "$mins mins"
        }
    }

    /**
     * Detects overlap between a work shift and a list of class periods.
     * Overlap formula: (workStart < classEnd) && (workEnd > classStart)
     */
    fun findConflictingClass(
        shiftDate: String,
        startTime: String,
        endTime: String,
        classPeriods: List<ClassPeriodEntity>
    ): ClassPeriodEntity? {
        val workStart = parseTimeToMinutes(startTime)
        val workEnd = parseTimeToMinutes(endTime)

        if (workEnd <= workStart) return null

        for (cp in classPeriods) {
            if (cp.classDate == shiftDate) {
                val classStart = parseTimeToMinutes(cp.startTime)
                val classEnd = parseTimeToMinutes(cp.endTime)

                if (workStart < classEnd && workEnd > classStart) {
                    return cp
                }
            }
        }
        return null
    }

    /**
     * Calculates weekly working hours summary.
     * Returns Pair(totalPlannedHours, totalCompletedHours).
     */
    fun calculateWeeklyHours(shifts: List<ShiftEntity>): Pair<Double, Double> {
        var plannedTotal = 0.0
        var completedTotal = 0.0

        val week = Calendar.getInstance()
        week.set(Calendar.DAY_OF_WEEK, week.firstDayOfWeek)
        val weekStart = dbDateFormat.format(week.time)
        week.add(Calendar.DAY_OF_WEEK, 6)
        val weekEnd = dbDateFormat.format(week.time)

        for (shift in shifts) {
            if (shift.shiftDate !in weekStart..weekEnd) continue

            val duration = calculateDurationHours(shift.startTime, shift.endTime)
            when (shift.status.uppercase()) {
                "PLANNED" -> plannedTotal += duration
                "COMPLETED" -> completedTotal += duration
            }
        }

        return Pair(plannedTotal, completedTotal)
    }
}
