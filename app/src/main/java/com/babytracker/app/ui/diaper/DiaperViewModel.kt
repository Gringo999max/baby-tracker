package com.babytracker.app.ui.diaper

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.db.entities.DiaperColor
import com.babytracker.app.data.db.entities.DiaperRecord
import com.babytracker.app.data.db.entities.DiaperType
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.data.repository.TrackingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DiaperState(
    val type: DiaperType = DiaperType.WET,
    val color: DiaperColor? = null,
    val hasRash: Boolean = false,
    val notes: String = "",
    val isSaving: Boolean = false,
    val recentDiapers: List<DiaperRecord> = emptyList()
)

@HiltViewModel
class DiaperViewModel @Inject constructor(
    private val trackingRepository: TrackingRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(DiaperState())
    val state: StateFlow<DiaperState> = _state.asStateFlow()

    private var activeBabyId: Long = -1L

    init {
        viewModelScope.launch {
            preferences.activeBabyId.collect { id ->
                activeBabyId = id
                if (id != -1L) loadRecentDiapers(id)
            }
        }
    }

    private fun loadRecentDiapers(babyId: Long) {
        viewModelScope.launch {
            trackingRepository.getDiapersForBaby(babyId).collect { diapers ->
                _state.update { it.copy(recentDiapers = diapers.take(20)) }
            }
        }
    }

    fun setType(type: DiaperType) { _state.update { it.copy(type = type) } }
    fun setColor(color: DiaperColor?) { _state.update { it.copy(color = color) } }
    fun setHasRash(hasRash: Boolean) { _state.update { it.copy(hasRash = hasRash) } }
    fun setNotes(notes: String) { _state.update { it.copy(notes = notes) } }

    fun saveDiaper(onSaved: () -> Unit) {
        viewModelScope.launch {
            if (activeBabyId == -1L) return@launch
            _state.update { it.copy(isSaving = true) }

            val s = _state.value
            trackingRepository.addDiaper(
                DiaperRecord(
                    babyId = activeBabyId,
                    type = s.type,
                    color = s.color,
                    hasRash = s.hasRash,
                    notes = s.notes.ifBlank { null }
                )
            )

            _state.update { it.copy(isSaving = false) }
            onSaved()
        }
    }
}
