package com.babytracker.app.ui.feeding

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babytracker.app.data.db.entities.BreastSide
import com.babytracker.app.data.db.entities.FeedingType
import com.babytracker.app.ui.components.TimerWidget
import com.babytracker.app.ui.theme.*
import com.babytracker.app.utils.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedingScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: FeedingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feeding", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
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
            // Feeding type selector
            Text(
                text = "Type",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeedingTypeChip(
                    label = "Breast",
                    isSelected = state.feedingType == FeedingType.BREAST,
                    onClick = { viewModel.setFeedingType(FeedingType.BREAST) },
                    modifier = Modifier.weight(1f)
                )
                FeedingTypeChip(
                    label = "Bottle",
                    isSelected = state.feedingType == FeedingType.BOTTLE,
                    onClick = { viewModel.setFeedingType(FeedingType.BOTTLE) },
                    modifier = Modifier.weight(1f)
                )
                FeedingTypeChip(
                    label = "Solid",
                    isSelected = state.feedingType == FeedingType.SOLID_FOOD,
                    onClick = { viewModel.setFeedingType(FeedingType.SOLID_FOOD) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Type-specific content
            when (state.feedingType) {
                FeedingType.BREAST -> {
                    // Side selector
                    Text(
                        text = "Side",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SideChip("Left", state.side == BreastSide.LEFT, { viewModel.setSide(BreastSide.LEFT) }, Modifier.weight(1f))
                        SideChip("Right", state.side == BreastSide.RIGHT, { viewModel.setSide(BreastSide.RIGHT) }, Modifier.weight(1f))
                        SideChip("Both", state.side == BreastSide.BOTH, { viewModel.setSide(BreastSide.BOTH) }, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Timer
                    TimerWidget(
                        isRunning = state.isTimerRunning,
                        startTimeMillis = state.timerStartTime,
                        accentColor = FeedingColor,
                        onStart = { viewModel.startTimer() },
                        onStop = { viewModel.stopTimer() }
                    )

                    if (!state.isTimerRunning && state.durationMinutes == 0) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Or enter manually",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = if (state.durationMinutes > 0) state.durationMinutes.toString() else "",
                            onValueChange = { viewModel.setDurationMinutes(it.toIntOrNull() ?: 0) },
                            label = { Text("Duration (minutes)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                FeedingType.BOTTLE -> {
                    OutlinedTextField(
                        value = state.amountMl,
                        onValueChange = { viewModel.setAmountMl(it) },
                        label = { Text("Amount (ml)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Timer
                    TimerWidget(
                        isRunning = state.isTimerRunning,
                        startTimeMillis = state.timerStartTime,
                        accentColor = FeedingColor,
                        onStart = { viewModel.startTimer() },
                        onStop = { viewModel.stopTimer() }
                    )
                }

                FeedingType.SOLID_FOOD -> {
                    OutlinedTextField(
                        value = state.foodDescription,
                        onValueChange = { viewModel.setFoodDescription(it) },
                        label = { Text("What did baby eat?") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 2,
                        maxLines = 4
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Notes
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

            // Save button
            Button(
                onClick = { viewModel.saveFeeding(onSaved) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FeedingColor),
                enabled = !state.isSaving && !state.isTimerRunning
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Feeding", fontWeight = FontWeight.SemiBold)
                }
            }

            // Recent feedings
            if (state.recentFeedings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "Recent",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                state.recentFeedings.take(5).forEach { feeding ->
                    RecentFeedingItem(feeding)
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FeedingTypeChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) FeedingColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
        border = if (isSelected) BorderStroke(2.dp, FeedingColor) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) FeedingColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SideChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) FeedingColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
        border = if (isSelected) BorderStroke(1.5.dp, FeedingColor) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) FeedingColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RecentFeedingItem(feeding: com.babytracker.app.data.db.entities.FeedingRecord) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = TimeUtils.formatTime(feeding.timestamp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(70.dp)
        )
        Text(
            text = when (feeding.type) {
                FeedingType.BREAST -> "Breast (${feeding.side?.name?.lowercase() ?: ""})"
                FeedingType.BOTTLE -> "Bottle ${feeding.amountMl ?: 0}ml"
                FeedingType.SOLID_FOOD -> "Solid food"
            },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        feeding.durationMinutes?.let {
            Text(
                text = "${it}min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
