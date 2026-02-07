package com.babytracker.app.ui.milestones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.db.entities.Baby
import com.babytracker.app.data.db.entities.MilestoneCategory
import com.babytracker.app.data.db.entities.MilestoneRecord
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.data.repository.BabyRepository
import com.babytracker.app.data.repository.TrackingRepository
import com.babytracker.app.utils.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MilestonesState(
    val baby: Baby? = null,
    val achieved: List<MilestoneRecord> = emptyList(),
    val upcoming: List<MilestoneRecord> = emptyList(),
    val allMilestones: List<MilestoneRecord> = emptyList(),
    val selectedCategory: MilestoneCategory? = null,
    val showAchieved: Boolean = false,
    val babyAgeMonths: Int = 0
)

@HiltViewModel
class MilestonesViewModel @Inject constructor(
    private val trackingRepository: TrackingRepository,
    private val babyRepository: BabyRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(MilestonesState())
    val state: StateFlow<MilestonesState> = _state.asStateFlow()

    private var activeBabyId: Long = -1L

    init {
        viewModelScope.launch {
            preferences.activeBabyId.collect { id ->
                activeBabyId = id
                if (id != -1L) {
                    loadBaby(id)
                    loadMilestones(id)
                }
            }
        }
    }

    private fun loadBaby(babyId: Long) {
        viewModelScope.launch {
            babyRepository.getBabyById(babyId).collect { baby ->
                _state.update {
                    it.copy(
                        baby = baby,
                        babyAgeMonths = baby?.let { b -> TimeUtils.getAgeInMonths(b.dateOfBirth) } ?: 0
                    )
                }
            }
        }
    }

    private fun loadMilestones(babyId: Long) {
        viewModelScope.launch {
            trackingRepository.getAchievedMilestones(babyId).collect { achieved ->
                _state.update { it.copy(achieved = achieved) }
            }
        }
        viewModelScope.launch {
            trackingRepository.getUpcomingMilestones(babyId).collect { upcoming ->
                _state.update { it.copy(upcoming = upcoming) }
            }
        }
        viewModelScope.launch {
            trackingRepository.getMilestonesForBaby(babyId).collect { all ->
                _state.update { it.copy(allMilestones = all) }
            }
        }
    }

    fun toggleShowAchieved() {
        _state.update { it.copy(showAchieved = !it.showAchieved) }
    }

    fun setCategory(category: MilestoneCategory?) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun markAchieved(milestone: MilestoneRecord) {
        viewModelScope.launch {
            trackingRepository.updateMilestone(
                milestone.copy(
                    isAchieved = true,
                    achievedDate = System.currentTimeMillis()
                )
            )
        }
    }

    fun unmarkAchieved(milestone: MilestoneRecord) {
        viewModelScope.launch {
            trackingRepository.updateMilestone(
                milestone.copy(
                    isAchieved = false,
                    achievedDate = null
                )
            )
        }
    }
}
