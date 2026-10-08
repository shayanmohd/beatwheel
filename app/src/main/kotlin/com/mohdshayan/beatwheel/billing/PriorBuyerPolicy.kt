package com.mohdshayan.beatwheel.billing

/** What the first start of a billing build can see about this install. */
data class InstallFacts(
    val databaseExists: Boolean,  // databases/beatwheel.db, read before Room opens
    val dataStoreExists: Boolean, // files/datastore/app_prefs.preferences_pb, read before DataStore opens
    val firstInstallTime: Long,
    val lastUpdateTime: Long,
)

/** The legacy_owner SharedPreferences file: whether the rule has run, and whether this install bought the paid app. */
data class PriorBuyerRecord(val decided: Boolean, val owner: Boolean)

/**
 * Who bought Beatwheel while it was a paid app (PILOT-DECISIONS D4). Pure, so every branch is a JVM test.
 * [PriorBuyerRecord.owner] is a latch: no refund, billing answer or later build clears it.
 */
object PriorBuyerPolicy {
    /** 0 in 1.1.0. Set once in 1.1.1 to the moment the US and IN store pages showed the app as free,
     *  rounded up to the next full hour UTC. Never lowered in any later build. */
    const val PAID_UNTIL_MS = 0L
    const val UPDATE_GAP_MS = 60_000L

    fun next(record: PriorBuyerRecord, facts: InstallFacts, paidUntilMs: Long = PAID_UNTIL_MS): PriorBuyerRecord = when {
        record.owner -> record
        // 1.1.1 on: the install time alone decides, on every start; the files and the update gap are never read again.
        paidUntilMs > 0L -> PriorBuyerRecord(decided = true, owner = EntitlementRules.isPaidEraInstall(facts.firstInstallTime, paidUntilMs))
        record.decided -> record
        // 1.1.0, while the app is still paid: an install that is already an update, or one 1.0.0 has written to.
        else -> PriorBuyerRecord(
            decided = true,
            owner = facts.databaseExists || facts.dataStoreExists ||
                facts.lastUpdateTime - facts.firstInstallTime >= UPDATE_GAP_MS,
        )
    }
}
