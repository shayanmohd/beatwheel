package com.mohdshayan.beatwheel.billing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What every feature gate reads: whether this install owns the paid app, which unlocks everything. */
data class UnlockState(val legacyOwner: Boolean = false) {
    val unlocked: Boolean get() = legacyOwner
}

/**
 * Beatwheel is sold as a paid app, so there is nothing to buy inside it: no billing library, no purchase flow,
 * no price. The gates keep reading [state]; it is known synchronously at construction from the owner latch
 * that App.onCreate settles first, and every install is an owner (PriorBuyerPolicy.PAID_UNTIL_MS).
 */
class UnlockRepository(isOwner: () -> Boolean) {
    private val _state = MutableStateFlow(UnlockState(legacyOwner = isOwner()))
    val state: StateFlow<UnlockState> = _state.asStateFlow()
}
