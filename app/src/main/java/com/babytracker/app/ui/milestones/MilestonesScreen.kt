package com.babytracker.app.ui.milestones

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babytracker.app.data.db.entities.MilestoneCategory
import com.babytracker.app.data.db.entities.MilestoneRecord
import com.babytracker.app.ui.components.PremiumBadge
import com.babytracker.app.ui.theme.*
import com.babytracker.app.utils.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilestonesScreen(
    isPremium: Boolean,
    onNavigateToPaywall: () -> Unit,
    viewModel: MilestonesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header
        Text(
            text = "Milestones",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        state.baby?.let { baby ->
            Text(
                text = "${baby.name} · ${TimeUtils.getAgeString(baby.dateOfBirth)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Progress card
        val totalCount = state.allMilestones.size
        val achievedCount = state.achieved.size
        val progress = if (totalCount > 0) achievedCount.toFloat() / totalCount else 0f

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MilestoneColor.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "$achievedCount / $totalCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MilestoneColor
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MilestoneColor,
                    trackColor = MilestoneColor.copy(alpha = 0.2f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Category filter
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    onClick = { viewModel.setCategory(null) },
                    label = { Text("All") },
                    selected = state.selectedCategory == null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MilestoneColor.copy(alpha = 0.15f),
                        selectedLabelColor = MilestoneColor
                    )
                )
            }
            items(MilestoneCategory.entries) { category ->
                FilterChip(
                    onClick = { viewModel.setCategory(category) },
                    label = { Text(category.name.lowercase().replaceFirstChar { it.uppercase() }.replace("_", " ")) },
                    selected = state.selectedCategory == category,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MilestoneColor.copy(alpha = 0.15f),
                        selectedLabelColor = MilestoneColor
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tabs: Upcoming / Achieved
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = { if (state.showAchieved) viewModel.toggleShowAchieved() },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                color = if (!state.showAchieved) MilestoneColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                border = if (!state.showAchieved) BorderStroke(1.5.dp, MilestoneColor) else null
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "Upcoming (${state.upcoming.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!state.showAchieved) MilestoneColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                onClick = { if (!state.showAchieved) viewModel.toggleShowAchieved() },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                color = if (state.showAchieved) MilestoneColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                border = if (state.showAchieved) BorderStroke(1.5.dp, MilestoneColor) else null
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "Achieved (${state.achieved.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (state.showAchieved) MilestoneColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Milestone list
        val filteredMilestones = if (state.showAchieved) state.achieved else state.upcoming
        val displayMilestones = if (state.selectedCategory != null) {
            filteredMilestones.filter { it.category == state.selectedCategory }
        } else {
            filteredMilestones
        }

        if (displayMilestones.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (state.showAchieved) "No achieved milestones yet" else "All caught up!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        displayMilestones.forEach { milestone ->
            MilestoneItem(
                milestone = milestone,
                babyAgeMonths = state.babyAgeMonths,
                isPremium = isPremium,
                onToggle = {
                    if (milestone.isAchieved) viewModel.unmarkAchieved(milestone)
                    else viewModel.markAchieved(milestone)
                },
                onPremiumRequired = onNavigateToPaywall
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MilestoneItem(
    milestone: MilestoneRecord,
    babyAgeMonths: Int,
    isPremium: Boolean,
    onToggle: () -> Unit,
    onPremiumRequired: () -> Unit
) {
    val isOverdue = !milestone.isAchieved && milestone.expectedAgeMonths < babyAgeMonths
    val isCurrent = !milestone.isAchieved &&
            milestone.expectedAgeMonths >= babyAgeMonths &&
            milestone.expectedAgeMonths <= babyAgeMonths + 2

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                milestone.isAchieved -> MilestoneColor.copy(alpha = 0.08f)
                isOverdue -> HealthColor.copy(alpha = 0.05f)
                isCurrent -> MilestoneColor.copy(alpha = 0.05f)
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox
            Checkbox(
                checked = milestone.isAchieved,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = MilestoneColor)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = milestone.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    if (isCurrent) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MilestoneColor.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "Now",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MilestoneColor
                            )
                        }
                    }
                    if (isOverdue) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = HealthColor.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "Overdue",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = HealthColor
                            )
                        }
                    }
                }
                milestone.description?.let { desc ->
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Expected: ${milestone.expectedAgeMonths} months",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                milestone.achievedDate?.let { date ->
                    Text(
                        text = "Achieved: ${TimeUtils.formatDate(date)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MilestoneColor
                    )
                }
            }

            // Photo button (premium)
            if (milestone.isAchieved) {
                IconButton(onClick = {
                    if (isPremium) { /* open photo picker */ }
                    else onPremiumRequired()
                }) {
                    Icon(
                        Icons.Filled.CameraAlt,
                        contentDescription = "Add photo",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
