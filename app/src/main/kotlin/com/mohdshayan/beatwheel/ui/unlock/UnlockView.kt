package com.mohdshayan.beatwheel.ui.unlock

import com.mohdshayan.beatwheel.billing.Entitlement
import com.mohdshayan.beatwheel.billing.StoreState
import com.mohdshayan.beatwheel.billing.UnlockState

/** What the unlock screen shows. */
enum class UnlockView { LOADING, AVAILABLE, UNAVAILABLE, PENDING, PURCHASED, PRIOR }

/** What the Settings group says. */
enum class UnlockStatus { FREE, PENDING, PURCHASED, PRIOR }

/**
 * The billing core's state on the screen: an earlier purchase beats a bought unlock, which beats a pending
 * payment. While Google Play has not answered, Loading; with a price, Available. Every other answer (offline,
 * no usable Play Store, the product not offered, or a product without an offer) shows the one Unavailable copy.
 */
fun UnlockState.view(): UnlockView = when {
    legacyOwner -> UnlockView.PRIOR
    entitlement == Entitlement.UNLOCKED -> UnlockView.PURCHASED
    entitlement == Entitlement.PENDING -> UnlockView.PENDING
    store == StoreState.CHECKING -> UnlockView.LOADING
    store == StoreState.READY && price != null -> UnlockView.AVAILABLE
    else -> UnlockView.UNAVAILABLE
}

fun UnlockState.status(): UnlockStatus = when (view()) {
    UnlockView.PRIOR -> UnlockStatus.PRIOR
    UnlockView.PURCHASED -> UnlockStatus.PURCHASED
    UnlockView.PENDING -> UnlockStatus.PENDING
    else -> UnlockStatus.FREE
}
