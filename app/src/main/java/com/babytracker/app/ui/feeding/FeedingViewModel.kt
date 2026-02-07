package com.babytracker.app.ui.feeding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.db.entities.BreastSide
import com.babytracker.app.data.db.entities.FeedingRecord
import com.babytracker.app.data.db.entities.FeedingType
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.data.repository.TrackingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FeedingState(
    val feedingType: FeedingType = FeedingType.BREAST,
    val side: BreastSide = BreastSide.LEFT,
    val isTimerRunning: Boolean = false,
    val timerStartTime: Long = 0L,
    val durationMinutes: Int = 0,
    val amountMl: String = "",
    val foodDescription: String = "",
    val notes: String = "",
    val isSaving: Boolean = false,
    val recentFeedings: List<FeedingRecord> = emptyList()
)

@HiltViewModel
class FeedingViewModel @Inject constructor(
    private val trackingRepository: TrackingRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(FeedingState())
    val state: StateFlow<FeedingState> = _state.asStateFlow()

    private var activeBabyId: Long = -1L

    init {
        viewModelScope.launch {
            preferences.activeBabyId.collect { id ->
                activeBabyId = id
                if (id != -1L) {
                    loadRecentFeedings(id)
                    checkRunningTimer(id)
                }
            }
        }
    }

    private fun loadRecentFeedings(babyId: Long) {
        viewModelScope.launch {
            trackingRepository.getFeedingsForBaby(babyId).collect { feedings ->
                _state.update { it.copy(recentFeedings = feedings.take(20)) }
            }
        }
    }

    private suspend fun checkRunningTimer(babyId: Long) {
        val running = trackingRepository.getRunningFeedingTimer(babyId)
        if (running != null) {
            _state.update {
                it.copy(
                    isTimerRunning = true,
                    timerStartTime = running.timestamp,
                    feedingType = running.type,
                    side = running.side ?: BreastSide.LEFT
                )
            }
        }
    }

    fun setFeedingType(type: FeedingType) {
        _state.update { it.copy(feedingType = type) }
    }

    fun setSide(side: BreastSide) {
        _state.update { it.copy(side = side) }
    }

    fun setAmountMl(amount: String) {
        _state.update { it.copy(amountMl = amount) }
    }

    fun setFoodDescription(desc: String) {
        _state.update { it.copy(foodDescription = desc) }
    }

    fun setNotes(notes: String) {
        _state.update { it.copy(notes = notes) }
    }

    fun setDurationMinutes(minutes: Int) {
        _state.update { it.copy(durationMinutes = minutes) }
    }

    fun startTimer() {
        val now = System.currentTimeMillis()
        _state.update { it.copy(isTimerRunning = true, timerStartTime = now) }

        viewModelScope.launch {
            if (activeBabyId != -1L) {
                trackingRepository.addFeeding(
                    FeedingRecord(
                        babyId = activeBabyId,
                        type = _state.value.feedingType,
                        side = if (_state.value.feedingType == FeedingType.BREAST) _state.value.side else null,
                        timestamp = now,
                        isTimerRunning = true
                    )
                )
            }
        }
    }

    fun stopTimer() {
        val elapsed = System.currentTimeMillis() - _state.value.timerStartTime
        val minutes = (elapsed / 60000).toInt().coerceAtLeast(1)
        _state.update {
            it.copy(
                isTimerRunning = false,
                durationMinutes = minutes
            )
        }
    }

    fun saveFeeding(onSaved: () -> Unit) {
        viewModelScope.launch {
            if (activeBabyId == -1L) return@launch
            _state.update { it.copy(isSaving = true) }

            val currentState = _state.value
            val record = FeedingRecord(
                babyId = activeBabyId,
                type = currentState.feedingType,
                side = if (currentState.feedingType == FeedingType.BREAST) currentState.side else null,
                durationMinutes = if (currentState.feedingType != FeedingType.SOLID_FOOD) currentState.durationMinutes else null,
                amountMl = currentState.amountMl.toIntOrNull(),
                foodDescription = currentState.foodDescription.ifBlank { null },
                notes = currentState.notes.ifBlank { null },
                timestamp = if (currentState.timerStartTime > 0) currentState.timerStartTime else System.currentTimeMillis(),
                endTimestamp = System.currentTimeMillis(),
                isTimerRunning = false
            )

            trackingRepository.addFeeding(record)
            _state.update { it.copy(isSaving = false) }
            onSaved()
        }
    }
}
