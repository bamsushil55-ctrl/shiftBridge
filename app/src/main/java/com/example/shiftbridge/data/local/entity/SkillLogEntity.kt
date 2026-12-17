package com.example.shiftbridge.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "skill_logs")
data class SkillLogEntity(
    @PrimaryKey(autoGenerate = true)
    val skillId: Int = 0,
    val skillName: String,
    val entryDate: String, // Format: YYYY-MM-DD
    val note: String? = null,
    val relatedShiftId: Int? = null
)