package com.babytracker.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.db.entities.*
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.data.repository.BabyRepository
import com.babytracker.app.data.repository.TrackingRepository
import com.babytracker.app.utils.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val baby: Baby? = null,
    val greeting: String = TimeUtils.getGreeting(),
    val ageString: String = "",
    val lastFeeding: FeedingRecord? = null,
    val lastSleep: SleepRecord? = null,
    val lastDiaper: DiaperRecord? = null,
    val todayFeedingCount: Int = 0,
    val todaySleepMinutes: Long = 0,
    val todayDiaperCount: Int = 0,
    val todayFeedings: List<FeedingRecord> = emptyList(),
    val todaySleeps: List<SleepRecord> = emptyList(),
    val todayDiapers: List<DiaperRecord> = emptyList(),
    val activeSleepTimer: SleepRecord? = null,
    val activeFeedingTimer: FeedingRecord? = null,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val babyRepository: BabyRepository,
    private val trackingRepository: TrackingRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            preferences.activeBabyId.flatMapLatest { babyId ->
                if (babyId == -1L) {
                    flowOf(null)
                } else {
                    babyRepository.getBabyById(babyId)
                }
            }.collect { baby ->
                _state.update {
                    it.copy(
                        baby = baby,
                        ageString = baby?.let { b -> TimeUtils.getAgeString(b.dateOfBirth) } ?: "",
                        isLoading = false
                    )
                }
                baby?.let { loadTrackingData(it.id) }
            }
        }
    }

    private fun loadTrackingData(babyId: Long) {
        val startOfDay = TimeUtils.getStartOfDay()
        val endOfDay = TimeUtils.getEndOfDay()

        viewModelScope.launch {
            trackingRepository.getLastFeeding(babyId).collect { feeding ->
                _state.update { it.copy(lastFeeding = feeding) }
            }
        }

        viewModelScope.launch {
            trackingRepository.getLastSleep(babyId).collect { sleep ->
                _state.update { it.copy(lastSleep = sleep) }
            }
        }

        viewModelScope.launch {
            trackingRepository.getLastDiaper(babyId).collect { diaper ->
                _state.update { it.copy(lastDiaper = diaper) }
            }
        }

        viewModelScope.launch {
            trackingRepository.getFeedingCountForDay(babyId, startOfDay, endOfDay).collect { count ->
                _state.update { it.copy(todayFeedingCount = count) }
            }
        }

        viewModelScope.launch {
            trackingRepository.getTotalSleepForDay(babyId, startOfDay, endOfDay).collect { millis ->
                _state.update { it.copy(todaySleepMinutes = (millis ?: 0L) / 60000) }
            }
        }

        viewModelScope.launch {
            trackingRepository.getDiaperCountForDay(babyId, startOfDay, endOfDay).collect { count ->
                _state.update { it.copy(todayDiaperCount = count) }
            }
        }

        viewModelScope.launch {
            trackingRepository.getFeedingsForDay(babyId, startOfDay, endOfDay).collect { feedings ->
                _state.update { it.copy(todayFeedings = feedings) }
            }
        }

        viewModelScope.launch {
            trackingRepository.getSleepsForDay(babyId, startOfDay, endOfDay).collect { sleeps ->
                _state.update { it.copy(todaySleeps = sleeps) }
            }
        }

        viewModelScope.launch {
            trackingRepository.getDiapersForDay(babyId, startOfDay, endOfDay).collect { diapers ->
                _state.update { it.copy(todayDiapers = diapers) }
            }
        }

        // Check for active timers
        viewModelScope.launch {
            val activeSleep = trackingRepository.getInProgressSleep(babyId)
            _state.update { it.copy(activeSleepTimer = activeSleep) }
        }

        viewModelScope.launch {
            val activeFeeding = trackingRepository.getRunningFeedingTimer(babyId)
            _state.update { it.copy(activeFeedingTimer = activeFeeding) }
        }
    }

    fun refresh() {
        _state.update { it.copy(greeting = TimeUtils.getGreeting()) }
        loadData()
    }
}
