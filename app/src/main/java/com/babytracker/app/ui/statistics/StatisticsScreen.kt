package com.babytracker.app.ui.statistics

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
import com.babytracker.app.ui.components.PremiumBadge
import com.babytracker.app.ui.components.SimpleBarChart
import com.babytracker.app.ui.components.StatCard
import com.babytracker.app.ui.theme.*

@Composable
fun StatisticsScreen(
    isPremium: Boolean,
    onNavigateToPaywall: () -> Unit,
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Statistics",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            if (!isPremium) PremiumBadge()
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Today's summary cards
        Text("Today", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                title = "Feedings",
                value = "${state.todayFeedingCount}",
                color = FeedingColor,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Sleep",
                value = "${state.todaySleepMinutes / 60}h ${state.todaySleepMinutes % 60}m",
                color = SleepColor,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Diapers",
                value = "${state.todayDiaperCount}",
                color = DiaperColor,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Weekly averages
        Text("Weekly Average", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                title = "Feedings/day",
                value = String.format("%.1f", state.avgDailyFeedings),
                color = FeedingColor,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Sleep/day",
                value = String.format("%.1f", state.avgDailySleepHours) + "h",
                color = SleepColor,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Diapers/day",
                value = String.format("%.1f", state.avgDailyDiapers),
                color = DiaperColor,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Charts (premium or limited)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Weekly Trends", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (!isPremium) {
                Spacer(modifier = Modifier.width(8.dp))
                PremiumBadge()
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (state.weeklyStats.isNotEmpty()) {
            // Feeding chart
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Feedings", style = MaterialTheme.typography.titleSmall, color = FeedingColor)
                    Spacer(modifier = Modifier.height(12.dp))
                    SimpleBarChart(
                        data = state.weeklyStats.map { it.feedingCount.toFloat() },
                        labels = state.weeklyStats.map { it.label },
                        color = FeedingColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isPremium) {
                // Sleep chart
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Sleep (hours)", style = MaterialTheme.typography.titleSmall, color = SleepColor)
                        Spacer(modifier = Modifier.height(12.dp))
                        SimpleBarChart(
                            data = state.weeklyStats.map { it.sleepMinutes.toFloat() / 60f },
                            labels = state.weeklyStats.map { it.label },
                            color = SleepColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Diaper chart
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Diapers", style = MaterialTheme.typography.titleSmall, color = DiaperColor)
                        Spacer(modifier = Modifier.height(12.dp))
                        SimpleBarChart(
                            data = state.weeklyStats.map { it.diaperCount.toFloat() },
                            labels = state.weeklyStats.map { it.label },
                            color = DiaperColor
                        )
                    }
                }
            } else {
                // Premium upsell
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
                        Text(
                            "Unlock full charts, export reports & more",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onNavigateToPaywall,
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumGold)
                        ) {
                            Text("Try Premium Free", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Export
        if (isPremium) {
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedButton(
                onClick = { /* export logic */ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.FileDownload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export Report (PDF)")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
