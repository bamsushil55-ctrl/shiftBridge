package com.example.shiftbridge.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.shiftbridge.data.local.entity.SkillLogEntity

@Dao
interface SkillLogDao {
    @Query("SELECT * FROM skill_logs ORDER BY entryDate DESC")
    fun getAllSkills(): LiveData<List<SkillLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkill(skill: SkillLogEntity): Long

    @Update
    suspend fun updateSkill(skill: SkillLogEntity)

    @Delete
    suspend fun deleteSkill(skill: SkillLogEntity)

    @Query("DELETE FROM skill_logs WHERE skillId = :skillId")
    suspend fun deleteSkillById(skillId: Int)
}