package com.babytracker.app.ui.growth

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babytracker.app.ui.components.PremiumBadge
import com.babytracker.app.ui.components.SimpleBarChart
import com.babytracker.app.ui.components.StatCard
import com.babytracker.app.ui.theme.*
import com.babytracker.app.utils.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrowthScreen(
    onBack: () -> Unit,
    isPremium: Boolean,
    onNavigateToPaywall: () -> Unit,
    viewModel: GrowthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Growth", fontWeight = FontWeight.Bold) },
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
            // Latest measurements
            if (state.latestRecord != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.latestRecord?.weightKg?.let { w ->
                        StatCard(
                            title = "Weight",
                            value = "${w}kg",
                            color = GrowthColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    state.latestRecord?.heightCm?.let { h ->
                        StatCard(
                            title = "Height",
                            value = "${h}cm",
                            color = GrowthColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    state.latestRecord?.headCircumferenceCm?.let { hc ->
                        StatCard(
                            title = "Head",
                            value = "${hc}cm",
                            color = GrowthColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // New measurement form
            Text("New Measurement", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.weightKg,
                onValueChange = { viewModel.setWeightKg(it) },
                label = { Text("Weight (kg)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.FitnessCenter, contentDescription = null, modifier = Modifier.size(20.dp)) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.heightCm,
                onValueChange = { viewModel.setHeightCm(it) },
                label = { Text("Height (cm)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Height, contentDescription = null, modifier = Modifier.size(20.dp)) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.headCm,
                onValueChange = { viewModel.setHeadCm(it) },
                label = { Text("Head circumference (cm)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Face, contentDescription = null, modifier = Modifier.size(20.dp)) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.notes,
                onValueChange = { viewModel.setNotes(it) },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.saveGrowth() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GrowthColor),
                enabled = !state.isSaving && (state.weightKg.isNotBlank() || state.heightCm.isNotBlank() || state.headCm.isNotBlank())
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Measurement", fontWeight = FontWeight.SemiBold)
                }
            }

            // Growth chart (premium feature)
            if (state.history.size >= 2) {
                Spacer(modifier = Modifier.height(32.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Growth Chart", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (!isPremium) {
                        Spacer(modifier = Modifier.width(8.dp))
                        PremiumBadge()
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isPremium) {
                    val weightData = state.history.mapNotNull { it.weightKg }
                    if (weightData.isNotEmpty()) {
                        Text("Weight (kg)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        SimpleBarChart(
                            data = weightData,
                            labels = state.history.mapNotNull { r -> r.weightKg?.let { TimeUtils.formatDate(r.date) } },
                            color = GrowthColor
                        )
                    }
                } else {
                    Card(
                        onClick = onNavigateToPaywall,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PremiumGoldLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = PremiumGold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Unlock growth charts with Premium", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // History
            if (state.history.isNotEmpty()) {
                Spacer(modifier = Modifier.height(32.dp))
                Text("History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                state.history.reversed().forEach { record ->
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
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = TimeUtils.formatDate(record.date),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                record.weightKg?.let { Text("${it}kg", style = MaterialTheme.typography.bodyMedium) }
                                record.heightCm?.let { Text("${it}cm", style = MaterialTheme.typography.bodyMedium) }
                                record.headCircumferenceCm?.let { Text("${it}cm", style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
