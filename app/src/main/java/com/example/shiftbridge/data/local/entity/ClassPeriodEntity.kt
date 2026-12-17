package com.example.shiftbridge.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "class_periods")
data class ClassPeriodEntity(
    @PrimaryKey(autoGenerate = true)
    val classId: Int = 0,
    val className: String,
    val classDate: String, // Format: YYYY-MM-DD
    val startTime: String, // Format: HH:mm
    val endTime: String    // Format: HH:mm
)