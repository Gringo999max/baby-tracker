package com.babytracker.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "baby_tracker_prefs")

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_ACTIVE_BABY_ID = longPreferencesKey("active_baby_id")
        private val KEY_IS_PREMIUM = booleanPreferencesKey("is_premium")
        private val KEY_PREMIUM_EXPIRY = longPreferencesKey("premium_expiry")
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        private val KEY_USE_METRIC = booleanPreferencesKey("use_metric")
        private val KEY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val KEY_FEEDING_REMINDER_HOURS = floatPreferencesKey("feeding_reminder_hours")
        private val KEY_DIAPER_REMINDER_HOURS = floatPreferencesKey("diaper_reminder_hours")
        private val KEY_APP_OPEN_COUNT = intPreferencesKey("app_open_count")
        private val KEY_LAST_REVIEW_PROMPT = longPreferencesKey("last_review_prompt")
        private val KEY_PAYWALL_SHOWN_COUNT = intPreferencesKey("paywall_shown_count")
        private val KEY_TRIAL_START_DATE = longPreferencesKey("trial_start_date")
    }

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    val activeBabyId: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[KEY_ACTIVE_BABY_ID] ?: -1L
    }

    val isPremium: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_PREMIUM] ?: false
    }

    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_DARK_MODE] ?: false
    }

    val useMetric: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_USE_METRIC] ?: true
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_NOTIFICATIONS_ENABLED] ?: false
    }

    val feedingReminderHours: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[KEY_FEEDING_REMINDER_HOURS] ?: 3f
    }

    val diaperReminderHours: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[KEY_DIAPER_REMINDER_HOURS] ?: 2f
    }

    val appOpenCount: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_APP_OPEN_COUNT] ?: 0
    }

    val paywallShownCount: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_PAYWALL_SHOWN_COUNT] ?: 0
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[KEY_ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setActiveBabyId(id: Long) {
        context.dataStore.edit { it[KEY_ACTIVE_BABY_ID] = id }
    }

    suspend fun setIsPremium(premium: Boolean) {
        context.dataStore.edit { it[KEY_IS_PREMIUM] = premium }
    }

    suspend fun setPremiumExpiry(expiry: Long) {
        context.dataStore.edit { it[KEY_PREMIUM_EXPIRY] = expiry }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }

    suspend fun setUseMetric(metric: Boolean) {
        context.dataStore.edit { it[KEY_USE_METRIC] = metric }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setFeedingReminderHours(hours: Float) {
        context.dataStore.edit { it[KEY_FEEDING_REMINDER_HOURS] = hours }
    }

    suspend fun setDiaperReminderHours(hours: Float) {
        context.dataStore.edit { it[KEY_DIAPER_REMINDER_HOURS] = hours }
    }

    suspend fun incrementAppOpenCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_APP_OPEN_COUNT] ?: 0
            prefs[KEY_APP_OPEN_COUNT] = current + 1
        }
    }

    suspend fun incrementPaywallShownCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_PAYWALL_SHOWN_COUNT] ?: 0
            prefs[KEY_PAYWALL_SHOWN_COUNT] = current + 1
        }
    }

    suspend fun setTrialStartDate(date: Long) {
        context.dataStore.edit { it[KEY_TRIAL_START_DATE] = date }
    }

    suspend fun setLastReviewPrompt(timestamp: Long) {
        context.dataStore.edit { it[KEY_LAST_REVIEW_PROMPT] = timestamp }
    }
}
