package com.babytracker.app.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.db.entities.FeedingRecord
import com.babytracker.app.data.db.entities.SleepRecord
import com.babytracker.app.data.db.entities.DiaperRecord
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.data.repository.TrackingRepository
import com.babytracker.app.utils.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

enum class StatsPeriod { DAILY, WEEKLY, MONTHLY }

data class DayStat(
    val label: String,
    val feedingCount: Int,
    val sleepMinutes: Long,
    val diaperCount: Int
)

data class StatisticsState(
    val period: StatsPeriod = StatsPeriod.WEEKLY,
    val todayFeedingCount: Int = 0,
    val todaySleepMinutes: Long = 0,
    val todayDiaperCount: Int = 0,
    val weeklyStats: List<DayStat> = emptyList(),
    val avgDailyFeedings: Float = 0f,
    val avgDailySleepHours: Float = 0f,
    val avgDailyDiapers: Float = 0f,
    val isLoading: Boolean = true
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val trackingRepository: TrackingRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(StatisticsState())
    val state: StateFlow<StatisticsState> = _state.asStateFlow()

    private var activeBabyId: Long = -1L

    init {
        viewModelScope.launch {
            preferences.activeBabyId.collect { id ->
                activeBabyId = id
                if (id != -1L) loadStats(id)
            }
        }
    }

    fun setPeriod(period: StatsPeriod) {
        _state.update { it.copy(period = period) }
        if (activeBabyId != -1L) loadStats(activeBabyId)
    }

    private fun loadStats(babyId: Long) {
        val startOfDay = TimeUtils.getStartOfDay()
        val endOfDay = TimeUtils.getEndOfDay()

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

        // Weekly stats
        viewModelScope.launch {
            val dayStats = mutableListOf<DayStat>()
            val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

            for (i in 6 downTo 0) {
                val dayStart = startOfDay - TimeUnit.DAYS.toMillis(i.toLong())
                val dayEnd = dayStart + TimeUnit.DAYS.toMillis(1)

                val feedings = trackingRepository.getFeedingsInRange(babyId, dayStart, dayEnd)
                val sleeps = trackingRepository.getSleepsInRange(babyId, dayStart, dayEnd)
                val diapers = trackingRepository.getDiapersInRange(babyId, dayStart, dayEnd)

                val sleepMinutes = sleeps.sumOf { s ->
                    val end = s.endTime ?: System.currentTimeMillis()
                    (end - s.startTime) / 60000
                }

                val dayOfWeek = java.util.Calendar.getInstance().apply {
                    timeInMillis = dayStart
                }.get(java.util.Calendar.DAY_OF_WEEK)
                val label = dayNames.getOrElse((dayOfWeek + 5) % 7) { "?" }

                dayStats.add(DayStat(label, feedings.size, sleepMinutes, diapers.size))
            }

            val totalDays = dayStats.size.coerceAtLeast(1)
            _state.update {
                it.copy(
                    weeklyStats = dayStats,
                    avgDailyFeedings = dayStats.sumOf { d -> d.feedingCount }.toFloat() / totalDays,
                    avgDailySleepHours = dayStats.sumOf { d -> d.sleepMinutes }.toFloat() / totalDays / 60f,
                    avgDailyDiapers = dayStats.sumOf { d -> d.diaperCount }.toFloat() / totalDays,
                    isLoading = false
                )
            }
        }
    }
}
