package com.babytracker.app.ui.growth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.db.entities.GrowthRecord
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.data.repository.TrackingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GrowthState(
    val weightKg: String = "",
    val heightCm: String = "",
    val headCm: String = "",
    val notes: String = "",
    val isSaving: Boolean = false,
    val history: List<GrowthRecord> = emptyList(),
    val latestRecord: GrowthRecord? = null
)

@HiltViewModel
class GrowthViewModel @Inject constructor(
    private val trackingRepository: TrackingRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(GrowthState())
    val state: StateFlow<GrowthState> = _state.asStateFlow()

    private var activeBabyId: Long = -1L

    init {
        viewModelScope.launch {
            preferences.activeBabyId.collect { id ->
                activeBabyId = id
                if (id != -1L) {
                    loadGrowthData(id)
                }
            }
        }
    }

    private fun loadGrowthData(babyId: Long) {
        viewModelScope.launch {
            trackingRepository.getGrowthHistory(babyId).collect { records ->
                _state.update {
                    it.copy(
                        history = records,
                        latestRecord = records.lastOrNull()
                    )
                }
            }
        }
    }

    fun setWeightKg(weight: String) { _state.update { it.copy(weightKg = weight) } }
    fun setHeightCm(height: String) { _state.update { it.copy(heightCm = height) } }
    fun setHeadCm(head: String) { _state.update { it.copy(headCm = head) } }
    fun setNotes(notes: String) { _state.update { it.copy(notes = notes) } }

    fun saveGrowth(onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            if (activeBabyId == -1L) return@launch
            _state.update { it.copy(isSaving = true) }

            val s = _state.value
            trackingRepository.addGrowth(
                GrowthRecord(
                    babyId = activeBabyId,
                    weightKg = s.weightKg.toFloatOrNull(),
                    heightCm = s.heightCm.toFloatOrNull(),
                    headCircumferenceCm = s.headCm.toFloatOrNull(),
                    notes = s.notes.ifBlank { null }
                )
            )

            _state.update { GrowthState() }
            _state.update { it.copy(isSaving = false) }
            loadGrowthData(activeBabyId)
            onSaved()
        }
    }
}
