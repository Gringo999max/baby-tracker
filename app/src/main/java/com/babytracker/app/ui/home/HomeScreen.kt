package com.babytracker.app.ui.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babytracker.app.data.db.entities.FeedingType
import com.babytracker.app.ui.components.*
import com.babytracker.app.ui.theme.*
import com.babytracker.app.utils.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    isPremium: Boolean,
    onNavigateToFeeding: () -> Unit,
    onNavigateToSleep: () -> Unit,
    onNavigateToDiaper: () -> Unit,
    onNavigateToGrowth: () -> Unit,
    onNavigateToHealth: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = state.greeting,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                if (state.baby != null) {
                    Text(
                        text = "${state.baby!!.name} · ${state.ageString}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Baby avatar
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Pink100),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ChildCare,
                    contentDescription = null,
                    tint = Pink400,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Active timers
        state.activeSleepTimer?.let { sleep ->
            MiniTimer(
                isRunning = true,
                startTimeMillis = sleep.startTime,
                accentColor = SleepColor
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        state.activeFeedingTimer?.let { feeding ->
            MiniTimer(
                isRunning = true,
                startTimeMillis = feeding.timestamp,
                accentColor = FeedingColor
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Quick actions
        SectionHeader(title = "Quick Track")
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickActionButton(
                label = "Feeding",
                icon = Icons.Filled.Restaurant,
                color = FeedingColor,
                backgroundColor = FeedingColorLight,
                onClick = onNavigateToFeeding
            )
            QuickActionButton(
                label = "Sleep",
                icon = Icons.Filled.Bedtime,
                color = SleepColor,
                backgroundColor = SleepColorLight,
                onClick = onNavigateToSleep
            )
            QuickActionButton(
                label = "Diaper",
                icon = Icons.Filled.BabyChangingStation,
                color = DiaperColor,
                backgroundColor = DiaperColorLight,
                onClick = onNavigateToDiaper
            )
            QuickActionButton(
                label = "Growth",
                icon = Icons.Filled.TrendingUp,
                color = GrowthColor,
                backgroundColor = GrowthColorLight,
                onClick = onNavigateToGrowth
            )
            QuickActionButton(
                label = "Health",
                icon = Icons.Filled.Favorite,
                color = HealthColor,
                backgroundColor = HealthColorLight,
                onClick = onNavigateToHealth
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Daily summary
        SectionHeader(title = "Today's Summary")
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                DailySummaryItem(
                    label = "Feedings",
                    value = "${state.todayFeedingCount}",
                    color = FeedingColor
                )
                Spacer(modifier = Modifier.height(12.dp))
                DailySummaryItem(
                    label = "Sleep",
                    value = "${state.todaySleepMinutes / 60}h ${state.todaySleepMinutes % 60}m",
                    color = SleepColor
                )
                Spacer(modifier = Modifier.height(12.dp))
                DailySummaryItem(
                    label = "Diapers",
                    value = "${state.todayDiaperCount}",
                    color = DiaperColor
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Last activities
        SectionHeader(title = "Last Activities")
        Spacer(modifier = Modifier.height(12.dp))

        state.lastFeeding?.let { feeding ->
            TrackerCard(
                title = "Feeding",
                subtitle = when (feeding.type) {
                    FeedingType.BREAST -> "Breast · ${feeding.side?.name?.lowercase() ?: ""}"
                    FeedingType.BOTTLE -> "Bottle · ${feeding.amountMl ?: 0}ml"
                    FeedingType.SOLID_FOOD -> "Solid food"
                },
                icon = Icons.Filled.Restaurant,
                iconColor = FeedingColor,
                iconBackgroundColor = FeedingColorLight,
                timeAgo = TimeUtils.timeAgo(feeding.timestamp),
                onClick = onNavigateToFeeding
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        state.lastSleep?.let { sleep ->
            TrackerCard(
                title = if (sleep.isInProgress) "Sleeping now" else "Sleep",
                subtitle = if (sleep.isInProgress) {
                    "Started ${TimeUtils.formatTime(sleep.startTime)}"
                } else {
                    "${sleep.type.name.lowercase()} · ${
                        sleep.endTime?.let { end ->
                            TimeUtils.formatDuration(end - sleep.startTime)
                        } ?: ""
                    }"
                },
                icon = Icons.Filled.Bedtime,
                iconColor = SleepColor,
                iconBackgroundColor = SleepColorLight,
                timeAgo = TimeUtils.timeAgo(sleep.startTime),
                onClick = onNavigateToSleep
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        state.lastDiaper?.let { diaper ->
            TrackerCard(
                title = "Diaper",
                subtitle = diaper.type.name.lowercase().replaceFirstChar { it.uppercase() } +
                        if (diaper.hasRash) " · Rash" else "",
                icon = Icons.Filled.BabyChangingStation,
                iconColor = DiaperColor,
                iconBackgroundColor = DiaperColorLight,
                timeAgo = TimeUtils.timeAgo(diaper.timestamp),
                onClick = onNavigateToDiaper
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Premium upsell banner (if not premium)
        if (!isPremium) {
            Spacer(modifier = Modifier.height(16.dp))
            PremiumUpsellBanner(onClick = onNavigateToPaywall)
        }

        // Today's timeline
        if (state.todayFeedings.isNotEmpty() || state.todaySleeps.isNotEmpty() || state.todayDiapers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(28.dp))
            SectionHeader(title = "Timeline")
            Spacer(modifier = Modifier.height(12.dp))

            val allEvents = buildList {
                state.todayFeedings.forEach { add(TimelineEvent("Feeding", it.timestamp, FeedingColor)) }
                state.todaySleeps.forEach { add(TimelineEvent("Sleep", it.startTime, SleepColor)) }
                state.todayDiapers.forEach { add(TimelineEvent("Diaper", it.timestamp, DiaperColor)) }
            }.sortedByDescending { it.timestamp }

            allEvents.take(10).forEach { event ->
                TimelineItem(
                    title = event.title,
                    time = TimeUtils.formatTime(event.timestamp),
                    color = event.color
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private data class TimelineEvent(val title: String, val timestamp: Long, val color: androidx.compose.ui.graphics.Color)

@Composable
private fun TimelineItem(
    title: String,
    time: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = time,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PremiumUpsellBanner(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PremiumGoldLight)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.WorkspacePremium,
                contentDescription = null,
                tint = PremiumGold,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Unlock Premium",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Get detailed insights, charts & more",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
