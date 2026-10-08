package com.mohdshayan.beatwheel.ui.unlock

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.mohdshayan.beatwheel.billing.Entitlement
import com.mohdshayan.beatwheel.billing.PurchaseOutcome
import com.mohdshayan.beatwheel.billing.UnlockState
import com.mohdshayan.beatwheel.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UnlockViewModel : ViewModel() {
    private val unlock = ServiceLocator.unlock

    val state: StateFlow<UnlockState> = unlock.state

    /** "The purchase did not finish" under the buy button, until the next tap. A cancelled sheet says nothing. */
    private val _failed = MutableStateFlow(false)
    val failed: StateFlow<Boolean> = _failed.asStateFlow()

    /** True while Try again waits for Google Play. The repository never goes back to CHECKING, and the same answer twice changes nothing on screen. */
    private val _checking = MutableStateFlow(false)
    val checking: StateFlow<Boolean> = _checking.asStateFlow()

    init {
        unlock.refresh()
        viewModelScope.launch {
            unlock.outcomes.collect { _failed.value = it == PurchaseOutcome.FAILED }
        }
    }

    fun buy(activity: Activity) {
        _failed.value = false
        // ITEM_ALREADY_OWNED: the repository asks Google Play again and reports the outcome itself.
        val code = unlock.launchPurchase(activity)
        if (code != BillingResponseCode.OK && code != BillingResponseCode.ITEM_ALREADY_OWNED) _failed.value = true
    }

    fun retry() {
        _failed.value = false
        viewModelScope.launch {
            _checking.value = true
            unlock.syncNow()
            _checking.value = false
        }
    }

    fun restore() {
        _failed.value = false
        viewModelScope.launch { restorePurchase() }
    }
}

/** Restore purchase, on the unlock screen and in Settings: asks Google Play again and says what it found in one snackbar. */
suspend fun restorePurchase() {
    val unlock = ServiceLocator.unlock
    val answered = unlock.syncNow()
    val state = unlock.state.value
    ServiceLocator.messages.show(
        when {
            state.unlocked -> "Full unlock restored"
            !answered -> "Google Play is not available right now"
            state.entitlement == Entitlement.PENDING -> "Your payment is pending in Google Play. The full unlock turns on when it is confirmed."
            else -> "No full unlock on this Google account"
        },
    )
}
