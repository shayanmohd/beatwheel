package com.mohdshayan.beatwheel.billing

/** Release builds never force the unlock: the answer is always Google Play's or an earlier purchase. */
object EntitlementOverride {
    fun forced(): Boolean? = null
}
