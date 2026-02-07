package com.babytracker.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.db.entities.Baby
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.data.repository.BabyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsState(
    val babies: List<Baby> = emptyList(),
    val activeBaby: Baby? = null,
    val notificationsEnabled: Boolean = false,
    val feedingReminderHours: Float = 3f,
    val diaperReminderHours: Float = 2f,
    val useMetric: Boolean = true,
    val appOpenCount: Int = 0
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val babyRepository: BabyRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            babyRepository.getActiveBabies().collect { babies ->
                _state.update { it.copy(babies = babies) }
            }
        }
        viewModelScope.launch {
            preferences.activeBabyId.collect { id ->
                if (id != -1L) {
                    babyRepository.getBabyById(id).collect { baby ->
                        _state.update { it.copy(activeBaby = baby) }
                    }
                }
            }
        }
        viewModelScope.launch {
            preferences.notificationsEnabled.collect { enabled ->
                _state.update { it.copy(notificationsEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            preferences.feedingReminderHours.collect { hours ->
                _state.update { it.copy(feedingReminderHours = hours) }
            }
        }
        viewModelScope.launch {
            preferences.diaperReminderHours.collect { hours ->
                _state.update { it.copy(diaperReminderHours = hours) }
            }
        }
        viewModelScope.launch {
            preferences.useMetric.collect { metric ->
                _state.update { it.copy(useMetric = metric) }
            }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setNotificationsEnabled(enabled) }
    }

    fun setFeedingReminderHours(hours: Float) {
        viewModelScope.launch { preferences.setFeedingReminderHours(hours) }
    }

    fun setDiaperReminderHours(hours: Float) {
        viewModelScope.launch { preferences.setDiaperReminderHours(hours) }
    }

    fun setUseMetric(metric: Boolean) {
        viewModelScope.launch { preferences.setUseMetric(metric) }
    }

    fun switchBaby(babyId: Long) {
        viewModelScope.launch { preferences.setActiveBabyId(babyId) }
    }

    fun updateBabyName(name: String) {
        viewModelScope.launch {
            _state.value.activeBaby?.let { baby ->
                babyRepository.updateBaby(baby.copy(name = name))
            }
        }
    }
}
