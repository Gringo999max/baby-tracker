package com.babytracker.app.ui.health

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babytracker.app.data.db.entities.AllergySeverity
import com.babytracker.app.data.db.entities.HealthType
import com.babytracker.app.ui.theme.*
import com.babytracker.app.utils.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthScreen(
    onBack: () -> Unit,
    viewModel: HealthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // Type tabs
            ScrollableTabRow(
                selectedTabIndex = HealthType.entries.indexOf(state.healthType),
                edgePadding = 0.dp,
                containerColor = Color.Transparent
            ) {
                HealthType.entries.forEach { type ->
                    Tab(
                        selected = state.healthType == type,
                        onClick = { viewModel.setHealthType(type) },
                        text = {
                            Text(
                                type.name.lowercase().replaceFirstChar { it.uppercase() }.replace("_", " "),
                                fontWeight = if (state.healthType == type) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Type-specific fields
            when (state.healthType) {
                HealthType.TEMPERATURE -> {
                    OutlinedTextField(
                        value = state.temperature,
                        onValueChange = { viewModel.setTemperature(it) },
                        label = { Text("Temperature (\u00B0C)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Thermostat, contentDescription = null, modifier = Modifier.size(20.dp)) }
                    )
                }

                HealthType.MEDICINE -> {
                    OutlinedTextField(
                        value = state.medicineName,
                        onValueChange = { viewModel.setMedicineName(it) },
                        label = { Text("Medicine name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.medicineDose,
                        onValueChange = { viewModel.setMedicineDose(it) },
                        label = { Text("Dose") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                HealthType.VACCINE -> {
                    OutlinedTextField(
                        value = state.vaccineName,
                        onValueChange = { viewModel.setVaccineName(it) },
                        label = { Text("Vaccine name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                HealthType.DOCTOR_VISIT -> {
                    OutlinedTextField(
                        value = state.doctorName,
                        onValueChange = { viewModel.setDoctorName(it) },
                        label = { Text("Doctor name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.diagnosis,
                        onValueChange = { viewModel.setDiagnosis(it) },
                        label = { Text("Diagnosis / Notes") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 2
                    )
                }

                HealthType.ALLERGY -> {
                    OutlinedTextField(
                        value = state.allergyName,
                        onValueChange = { viewModel.setAllergyName(it) },
                        label = { Text("Allergy (food, substance)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Severity", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AllergySeverity.entries.forEach { sev ->
                            val isSelected = state.severity == sev
                            Surface(
                                onClick = { viewModel.setSeverity(sev) },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) HealthColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (isSelected) BorderStroke(2.dp, HealthColor) else null
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = sev.name.lowercase().replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) HealthColor else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = state.notes,
                onValueChange = { viewModel.setNotes(it) },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.saveRecord(onBack) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HealthColor),
                enabled = !state.isSaving
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Record", fontWeight = FontWeight.SemiBold)
                }
            }

            // Recent records
            if (state.recentRecords.isNotEmpty()) {
                Spacer(modifier = Modifier.height(32.dp))
                Text("Recent", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                state.recentRecords.take(10).forEach { record ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (record.type) {
                                    HealthType.TEMPERATURE -> Icons.Filled.Thermostat
                                    HealthType.MEDICINE -> Icons.Filled.Medication
                                    HealthType.VACCINE -> Icons.Filled.Vaccines
                                    HealthType.DOCTOR_VISIT -> Icons.Filled.LocalHospital
                                    HealthType.ALLERGY -> Icons.Filled.Warning
                                },
                                contentDescription = null,
                                tint = HealthColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (record.type) {
                                        HealthType.TEMPERATURE -> "${record.temperature}\u00B0C"
                                        HealthType.MEDICINE -> "${record.medicineName} ${record.medicineDose ?: ""}"
                                        HealthType.VACCINE -> record.vaccineName ?: "Vaccine"
                                        HealthType.DOCTOR_VISIT -> "Dr. ${record.doctorName ?: ""}"
                                        HealthType.ALLERGY -> record.allergyName ?: "Allergy"
                                    },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = TimeUtils.formatDateTime(record.timestamp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
