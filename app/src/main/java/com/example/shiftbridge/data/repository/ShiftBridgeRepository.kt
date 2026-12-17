package com.example.shiftbridge.data.repository

import androidx.lifecycle.LiveData
import com.example.shiftbridge.data.local.ShiftBridgeDatabase
import com.example.shiftbridge.data.local.entity.ClassPeriodEntity
import com.example.shiftbridge.data.local.entity.ShiftEntity
import com.example.shiftbridge.data.local.entity.SkillLogEntity
import com.example.shiftbridge.data.local.entity.SwapRequestEntity

class ShiftBridgeRepository(private val db: ShiftBridgeDatabase) {

    // Shifts
    val allShifts: LiveData<List<ShiftEntity>> = db.shiftDao().getAllShifts()

    suspend fun getShiftById(shiftId: Int): ShiftEntity? {
        return db.shiftDao().getShiftById(shiftId)
    }

    suspend fun getShiftsForDate(date: String): List<ShiftEntity> {
        return db.shiftDao().getShiftsForDate(date)
    }

    suspend fun insertShift(shift: ShiftEntity): Long {
        return db.shiftDao().insertShift(shift)
    }

    suspend fun updateShift(shift: ShiftEntity) {
        db.shiftDao().updateShift(shift)
    }

    suspend fun deleteShift(shift: ShiftEntity) {
        db.shiftDao().deleteShift(shift)
    }

    suspend fun deleteShiftById(shiftId: Int) {
        db.shiftDao().deleteShiftById(shiftId)
    }

    // Class Periods
    val allClassPeriods: LiveData<List<ClassPeriodEntity>> = db.classPeriodDao().getAllClassPeriods()

    suspend fun getClassPeriodsForDate(date: String): List<ClassPeriodEntity> {
        return db.classPeriodDao().getClassPeriodsForDate(date)
    }

    suspend fun insertClassPeriod(classPeriod: ClassPeriodEntity): Long {
        return db.classPeriodDao().insertClassPeriod(classPeriod)
    }

    suspend fun updateClassPeriod(classPeriod: ClassPeriodEntity) {
        db.classPeriodDao().updateClassPeriod(classPeriod)
    }

    suspend fun deleteClassPeriod(classPeriod: ClassPeriodEntity) {
        db.classPeriodDao().deleteClassPeriod(classPeriod)
    }

    suspend fun deleteClassPeriodById(classId: Int) {
        db.classPeriodDao().deleteClassPeriodById(classId)
    }

    // Skills
    val allSkills: LiveData<List<SkillLogEntity>> = db.skillLogDao().getAllSkills()

    suspend fun insertSkill(skill: SkillLogEntity): Long {
        return db.skillLogDao().insertSkill(skill)
    }

    suspend fun updateSkill(skill: SkillLogEntity) {
        db.skillLogDao().updateSkill(skill)
    }

    suspend fun deleteSkill(skill: SkillLogEntity) {
        db.skillLogDao().deleteSkill(skill)
    }

    suspend fun deleteSkillById(skillId: Int) {
        db.skillLogDao().deleteSkillById(skillId)
    }

    // Swap Requests
    val allSwapRequests: LiveData<List<SwapRequestEntity>> = db.swapRequestDao().getAllSwapRequests()

    suspend fun insertSwapRequest(request: SwapRequestEntity): Long {
        return db.swapRequestDao().insertSwapRequest(request)
    }

    suspend fun updateSwapRequest(request: SwapRequestEntity) {
        db.swapRequestDao().updateSwapRequest(request)
    }

    suspend fun deleteSwapRequest(request: SwapRequestEntity) {
        db.swapRequestDao().deleteSwapRequest(request)
    }

    suspend fun deleteSwapRequestById(requestId: Int) {
        db.swapRequestDao().deleteSwapRequestById(requestId)
    }
}