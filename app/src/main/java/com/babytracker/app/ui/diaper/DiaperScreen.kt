package com.babytracker.app.ui.diaper

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babytracker.app.data.db.entities.DiaperColor
import com.babytracker.app.data.db.entities.DiaperType
import com.babytracker.app.ui.theme.*
import com.babytracker.app.utils.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaperScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: DiaperViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Diaper", fontWeight = FontWeight.Bold) },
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
            // Type selector
            Text("Type", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DiaperType.entries.forEach { type ->
                    Surface(
                        onClick = { viewModel.setType(type) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (state.type == type) DiaperColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (state.type == type) BorderStroke(2.dp, DiaperColor) else null
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = type.name.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (state.type == type) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (state.type == type) DiaperColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Color (for dirty/mixed)
            if (state.type == DiaperType.DIRTY || state.type == DiaperType.MIXED) {
                Text("Color", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val colors = listOf(
                        DiaperColor.YELLOW to Color(0xFFFFD54F),
                        DiaperColor.GREEN to Color(0xFF66BB6A),
                        DiaperColor.BROWN to Color(0xFF8D6E63),
                        DiaperColor.BLACK to Color(0xFF424242)
                    )
                    colors.forEach { (diaperColor, displayColor) ->
                        Surface(
                            onClick = { viewModel.setColor(diaperColor) },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = displayColor.copy(alpha = 0.2f),
                            border = if (state.color == diaperColor) BorderStroke(2.dp, displayColor) else null
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = diaperColor.name.lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = displayColor
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Rash toggle
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = HealthColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Diaper Rash?", style = MaterialTheme.typography.titleMedium)
                    }
                    Switch(
                        checked = state.hasRash,
                        onCheckedChange = { viewModel.setHasRash(it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = HealthColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = state.notes,
                onValueChange = { viewModel.setNotes(it) },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.saveDiaper(onSaved) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DiaperColor),
                enabled = !state.isSaving
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Diaper", fontWeight = FontWeight.SemiBold)
                }
            }

            // Recent
            if (state.recentDiapers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(32.dp))
                Text("Recent", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                state.recentDiapers.take(5).forEach { d ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = TimeUtils.formatTime(d.timestamp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(70.dp)
                        )
                        Text(
                            text = d.type.name.lowercase().replaceFirstChar { it.uppercase() } +
                                    if (d.hasRash) " (rash)" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
