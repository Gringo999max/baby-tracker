package com.babytracker.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.db.entities.Baby
import com.babytracker.app.data.db.entities.Gender
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.data.repository.BabyRepository
import com.babytracker.app.data.repository.TrackingRepository
import com.babytracker.app.utils.MilestoneDefaults
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingState(
    val currentPage: Int = 0,
    val babyName: String = "",
    val babyDob: Long? = null,
    val babyGender: Gender = Gender.UNSPECIFIED,
    val babyPhotoUri: String? = null,
    val notificationsEnabled: Boolean = false,
    val isCompleting: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val babyRepository: BabyRepository,
    private val trackingRepository: TrackingRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    fun setPage(page: Int) {
        _state.update { it.copy(currentPage = page) }
    }

    fun setBabyName(name: String) {
        _state.update { it.copy(babyName = name) }
    }

    fun setBabyDob(dob: Long) {
        _state.update { it.copy(babyDob = dob) }
    }

    fun setBabyGender(gender: Gender) {
        _state.update { it.copy(babyGender = gender) }
    }

    fun setBabyPhotoUri(uri: String?) {
        _state.update { it.copy(babyPhotoUri = uri) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _state.update { it.copy(notificationsEnabled = enabled) }
    }

    fun completeOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isCompleting = true) }

            val currentState = _state.value
            val baby = Baby(
                name = currentState.babyName.ifBlank { "Baby" },
                dateOfBirth = currentState.babyDob ?: System.currentTimeMillis(),
                gender = currentState.babyGender,
                photoUri = currentState.babyPhotoUri
            )

            val babyId = babyRepository.addBaby(baby)
            preferences.setActiveBabyId(babyId)
            preferences.setOnboardingCompleted(true)
            preferences.setNotificationsEnabled(currentState.notificationsEnabled)

            // Seed default milestones
            val milestones = MilestoneDefaults.getDefaultMilestones(babyId)
            trackingRepository.addMilestones(milestones)

            _state.update { it.copy(isCompleting = false) }
            onComplete()
        }
    }
}
