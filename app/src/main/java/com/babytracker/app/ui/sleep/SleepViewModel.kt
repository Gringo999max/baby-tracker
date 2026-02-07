package com.babytracker.app.ui.sleep

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.db.entities.SleepQuality
import com.babytracker.app.data.db.entities.SleepRecord
import com.babytracker.app.data.db.entities.SleepType
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.data.repository.TrackingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SleepState(
    val sleepType: SleepType = SleepType.NAP,
    val isTimerRunning: Boolean = false,
    val timerStartTime: Long = 0L,
    val quality: SleepQuality = SleepQuality.GOOD,
    val notes: String = "",
    val isSaving: Boolean = false,
    val recentSleeps: List<SleepRecord> = emptyList(),
    val activeRecord: SleepRecord? = null
)

@HiltViewModel
class SleepViewModel @Inject constructor(
    private val trackingRepository: TrackingRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(SleepState())
    val state: StateFlow<SleepState> = _state.asStateFlow()

    private var activeBabyId: Long = -1L

    init {
        viewModelScope.launch {
            preferences.activeBabyId.collect { id ->
                activeBabyId = id
                if (id != -1L) {
                    loadRecentSleeps(id)
                    checkActiveSleep(id)
                }
            }
        }
    }

    private fun loadRecentSleeps(babyId: Long) {
        viewModelScope.launch {
            trackingRepository.getSleepsForBaby(babyId).collect { sleeps ->
                _state.update { it.copy(recentSleeps = sleeps.take(20)) }
            }
        }
    }

    private suspend fun checkActiveSleep(babyId: Long) {
        val active = trackingRepository.getInProgressSleep(babyId)
        if (active != null) {
            _state.update {
                it.copy(
                    isTimerRunning = true,
                    timerStartTime = active.startTime,
                    sleepType = active.type,
                    activeRecord = active
                )
            }
        }
    }

    fun setSleepType(type: SleepType) {
        _state.update { it.copy(sleepType = type) }
    }

    fun setQuality(quality: SleepQuality) {
        _state.update { it.copy(quality = quality) }
    }

    fun setNotes(notes: String) {
        _state.update { it.copy(notes = notes) }
    }

    fun startSleep() {
        val now = System.currentTimeMillis()
        _state.update { it.copy(isTimerRunning = true, timerStartTime = now) }

        viewModelScope.launch {
            if (activeBabyId != -1L) {
                val id = trackingRepository.addSleep(
                    SleepRecord(
                        babyId = activeBabyId,
                        type = _state.value.sleepType,
                        startTime = now,
                        isInProgress = true
                    )
                )
                val record = SleepRecord(
                    id = id,
                    babyId = activeBabyId,
                    type = _state.value.sleepType,
                    startTime = now,
                    isInProgress = true
                )
                _state.update { it.copy(activeRecord = record) }
            }
        }
    }

    fun stopSleep() {
        _state.update { it.copy(isTimerRunning = false) }
    }

    fun saveSleep(onSaved: () -> Unit) {
        viewModelScope.launch {
            if (activeBabyId == -1L) return@launch
            _state.update { it.copy(isSaving = true) }

            val currentState = _state.value
            val now = System.currentTimeMillis()

            if (currentState.activeRecord != null) {
                trackingRepository.updateSleep(
                    currentState.activeRecord.copy(
                        endTime = now,
                        quality = currentState.quality,
                        notes = currentState.notes.ifBlank { null },
                        isInProgress = false
                    )
                )
            } else {
                val startTime = if (currentState.timerStartTime > 0) currentState.timerStartTime else now - 3600000
                trackingRepository.addSleep(
                    SleepRecord(
                        babyId = activeBabyId,
                        type = currentState.sleepType,
                        startTime = startTime,
                        endTime = now,
                        quality = currentState.quality,
                        notes = currentState.notes.ifBlank { null },
                        isInProgress = false
                    )
                )
            }

            _state.update { it.copy(isSaving = false) }
            onSaved()
        }
    }
}
