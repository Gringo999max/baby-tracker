package com.babytracker.app.ui.paywall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babytracker.app.data.preferences.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val preferences: AppPreferences
) : ViewModel() {

    fun subscribe(plan: PlanType) {
        viewModelScope.launch {
            // In production, this would integrate with Google Play Billing
            // For now, track paywall interaction
            preferences.incrementPaywallShownCount()
            preferences.setTrialStartDate(System.currentTimeMillis())
            preferences.setIsPremium(true)
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            // In production, query Google Play Billing for existing purchases
        }
    }
}
