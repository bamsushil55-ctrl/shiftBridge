package com.example.shiftbridge.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.shiftbridge.data.local.entity.ClassPeriodEntity

@Dao
interface ClassPeriodDao {
    @Query("SELECT * FROM class_periods ORDER BY classDate ASC, startTime ASC")
    fun getAllClassPeriods(): LiveData<List<ClassPeriodEntity>>

    @Query("SELECT * FROM class_periods WHERE classDate = :classDate")
    suspend fun getClassPeriodsForDate(classDate: String): List<ClassPeriodEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassPeriod(classPeriod: ClassPeriodEntity): Long

    @Update
    suspend fun updateClassPeriod(classPeriod: ClassPeriodEntity)

    @Delete
    suspend fun deleteClassPeriod(classPeriod: ClassPeriodEntity)

    @Query("DELETE FROM class_periods WHERE classId = :classId")
    suspend fun deleteClassPeriodById(classId: Int)
}