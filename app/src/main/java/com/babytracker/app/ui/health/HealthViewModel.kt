package com.babytracker.app.ui.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.db.entities.AllergySeverity
import com.babytracker.app.data.db.entities.HealthRecord
import com.babytracker.app.data.db.entities.HealthType
import com.babytracker.app.data.preferences.AppPreferences
import com.babytracker.app.data.repository.TrackingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HealthState(
    val healthType: HealthType = HealthType.TEMPERATURE,
    val temperature: String = "",
    val medicineName: String = "",
    val medicineDose: String = "",
    val vaccineName: String = "",
    val doctorName: String = "",
    val diagnosis: String = "",
    val allergyName: String = "",
    val severity: AllergySeverity = AllergySeverity.MILD,
    val notes: String = "",
    val isSaving: Boolean = false,
    val recentRecords: List<HealthRecord> = emptyList()
)

@HiltViewModel
class HealthViewModel @Inject constructor(
    private val trackingRepository: TrackingRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(HealthState())
    val state: StateFlow<HealthState> = _state.asStateFlow()

    private var activeBabyId: Long = -1L

    init {
        viewModelScope.launch {
            preferences.activeBabyId.collect { id ->
                activeBabyId = id
                if (id != -1L) loadRecords(id)
            }
        }
    }

    private fun loadRecords(babyId: Long) {
        viewModelScope.launch {
            trackingRepository.getHealthForBaby(babyId).collect { records ->
                _state.update { it.copy(recentRecords = records.take(20)) }
            }
        }
    }

    fun setHealthType(type: HealthType) { _state.update { it.copy(healthType = type) } }
    fun setTemperature(temp: String) { _state.update { it.copy(temperature = temp) } }
    fun setMedicineName(name: String) { _state.update { it.copy(medicineName = name) } }
    fun setMedicineDose(dose: String) { _state.update { it.copy(medicineDose = dose) } }
    fun setVaccineName(name: String) { _state.update { it.copy(vaccineName = name) } }
    fun setDoctorName(name: String) { _state.update { it.copy(doctorName = name) } }
    fun setDiagnosis(diag: String) { _state.update { it.copy(diagnosis = diag) } }
    fun setAllergyName(name: String) { _state.update { it.copy(allergyName = name) } }
    fun setSeverity(sev: AllergySeverity) { _state.update { it.copy(severity = sev) } }
    fun setNotes(notes: String) { _state.update { it.copy(notes = notes) } }

    fun saveRecord(onSaved: () -> Unit) {
        viewModelScope.launch {
            if (activeBabyId == -1L) return@launch
            _state.update { it.copy(isSaving = true) }

            val s = _state.value
            trackingRepository.addHealth(
                HealthRecord(
                    babyId = activeBabyId,
                    type = s.healthType,
                    temperature = s.temperature.toFloatOrNull(),
                    medicineName = s.medicineName.ifBlank { null },
                    medicineDose = s.medicineDose.ifBlank { null },
                    vaccineName = s.vaccineName.ifBlank { null },
                    doctorName = s.doctorName.ifBlank { null },
                    diagnosis = s.diagnosis.ifBlank { null },
                    allergyName = s.allergyName.ifBlank { null },
                    severity = if (s.healthType == HealthType.ALLERGY) s.severity else null,
                    notes = s.notes.ifBlank { null }
                )
            )

            _state.update { it.copy(isSaving = false) }
            onSaved()
        }
    }
}
