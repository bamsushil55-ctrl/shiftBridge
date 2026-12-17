package com.example.shiftbridge.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.shiftbridge.data.local.ShiftBridgeDatabase
import com.example.shiftbridge.data.local.entity.ClassPeriodEntity
import com.example.shiftbridge.data.local.entity.ShiftEntity
import com.example.shiftbridge.data.local.entity.SkillLogEntity
import com.example.shiftbridge.data.local.entity.SwapRequestEntity
import com.example.shiftbridge.data.repository.ShiftBridgeRepository
import com.example.shiftbridge.util.DateTimeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ShiftBridgeRepository
    val allShifts: LiveData<List<ShiftEntity>>
    val allClassPeriods: LiveData<List<ClassPeriodEntity>>
    val allSkills: LiveData<List<SkillLogEntity>>
    val allSwapRequests: LiveData<List<SwapRequestEntity>>

    init {
        val db = ShiftBridgeDatabase.getInstance(application)
        repository = ShiftBridgeRepository(db)
        allShifts = repository.allShifts
        allClassPeriods = repository.allClassPeriods
        allSkills = repository.allSkills
        allSwapRequests = repository.allSwapRequests
    }

    // Shift Operations
    fun insertShift(shift: ShiftEntity, onComplete: ((Long) -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = repository.insertShift(shift)
            withContext(Dispatchers.Main) {
                onComplete?.invoke(id)
            }
        }
    }

    fun updateShift(shift: ShiftEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateShift(shift)
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    fun deleteShift(shift: ShiftEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteShift(shift)
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    suspend fun getShiftById(shiftId: Int): ShiftEntity? {
        return withContext(Dispatchers.IO) {
            repository.getShiftById(shiftId)
        }
    }

    // Class Period Operations
    fun insertClassPeriod(classPeriod: ClassPeriodEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertClassPeriod(classPeriod)
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    fun deleteClassPeriod(classPeriod: ClassPeriodEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteClassPeriod(classPeriod)
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    // Skill Operations
    fun insertSkill(skill: SkillLogEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertSkill(skill)
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    fun updateSkill(skill: SkillLogEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateSkill(skill)
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    fun deleteSkill(skill: SkillLogEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSkill(skill)
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    // Swap Request Operations
    fun insertSwapRequest(request: SwapRequestEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertSwapRequest(request)
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    fun updateSwapRequest(request: SwapRequestEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateSwapRequest(request)
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    fun deleteSwapRequest(request: SwapRequestEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSwapRequest(request)
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    // Conflict Check
    suspend fun checkConflict(shiftDate: String, startTime: String, endTime: String): ClassPeriodEntity? {
        return withContext(Dispatchers.IO) {
            val classesOnDate = repository.getClassPeriodsForDate(shiftDate)
            DateTimeUtils.findConflictingClass(shiftDate, startTime, endTime, classesOnDate)
        }
    }
}