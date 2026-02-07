package com.babytracker.app.ui.settings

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.babytracker.app.ui.theme.*
import com.babytracker.app.utils.TimeUtils

@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    isPremium: Boolean,
    onToggleDarkMode: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Baby profile card
        state.activeBaby?.let { baby ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Pink400.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Pink100),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.ChildCare,
                            contentDescription = null,
                            tint = Pink400,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = baby.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = TimeUtils.getAgeString(baby.dateOfBirth) + " · Born ${TimeUtils.formatDate(baby.dateOfBirth)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Baby switcher (if multiple)
        if (state.babies.size > 1) {
            Spacer(modifier = Modifier.height(8.dp))
            state.babies.filter { it.id != state.activeBaby?.id }.forEach { baby ->
                TextButton(onClick = { viewModel.switchBaby(baby.id) }) {
                    Text("Switch to ${baby.name}")
                }
            }
        }

        // Premium card (if not premium)
        if (!isPremium) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                onClick = onNavigateToPaywall,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PremiumGoldLight)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Upgrade to Premium", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Unlock all features", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Notifications section
        SettingsSection("Notifications")

        SettingsToggle(
            title = "Notifications",
            subtitle = "Enable push notifications",
            icon = Icons.Filled.Notifications,
            isChecked = state.notificationsEnabled,
            onToggle = { viewModel.setNotificationsEnabled(it) }
        )

        if (state.notificationsEnabled) {
            SettingsSlider(
                title = "Feeding reminder",
                value = state.feedingReminderHours,
                valueLabel = "Every ${state.feedingReminderHours}h",
                range = 1f..6f,
                steps = 9,
                onValueChange = { viewModel.setFeedingReminderHours(it) }
            )
            SettingsSlider(
                title = "Diaper reminder",
                value = state.diaperReminderHours,
                valueLabel = "Every ${state.diaperReminderHours}h",
                range = 1f..4f,
                steps = 5,
                onValueChange = { viewModel.setDiaperReminderHours(it) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Appearance section
        SettingsSection("Appearance")

        SettingsToggle(
            title = "Dark Mode",
            subtitle = "Switch to dark theme",
            icon = Icons.Filled.DarkMode,
            isChecked = isDarkMode,
            onToggle = { onToggleDarkMode() }
        )

        SettingsToggle(
            title = "Metric Units",
            subtitle = "Use kg/cm instead of lb/in",
            icon = Icons.Filled.Straighten,
            isChecked = state.useMetric,
            onToggle = { viewModel.setUseMetric(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // About section
        SettingsSection("About")

        SettingsItem(
            title = "Send Feedback",
            icon = Icons.Filled.Feedback,
            onClick = { /* open email */ }
        )

        SettingsItem(
            title = "Rate Us",
            subtitle = "Love the app? Let us know!",
            icon = Icons.Filled.Star,
            onClick = { /* open Play Store */ }
        )

        SettingsItem(
            title = "Privacy Policy",
            icon = Icons.Filled.PrivacyTip,
            onClick = { /* open link */ }
        )

        SettingsItem(
            title = "Terms of Service",
            icon = Icons.Filled.Description,
            onClick = { /* open link */ }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Baby Tracker v1.0.0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SettingsSection(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = Pink400,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun SettingsToggle(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    isChecked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(
            checked = isChecked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedTrackColor = Pink400)
        )
    }
}

@Composable
private fun SettingsSlider(
    title: String,
    value: Float,
    valueLabel: String,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 40.dp, top = 4.dp, bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(valueLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = Pink400)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = Pink400,
                activeTrackColor = Pink400
            )
        )
    }
}

@Composable
private fun SettingsItem(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
