package com.mohdshayan.beatwheel.billing

/** What the first start can see about this install. */
data class InstallFacts(
    val databaseExists: Boolean,  // databases/beatwheel.db, read before Room opens
    val dataStoreExists: Boolean, // files/datastore/app_prefs.preferences_pb, read before DataStore opens
    val firstInstallTime: Long,
    val lastUpdateTime: Long,
)

/** The legacy_owner SharedPreferences file: whether the rule has run, and whether this install bought the paid app. */
data class PriorBuyerRecord(val decided: Boolean, val owner: Boolean)

/**
 * Who owns Beatwheel, which is sold as a paid app: since 1.1.1 every install (PILOT-DECISIONS D4, owner decision 2026-12-15). Pure, so every branch is a JVM test.
 * [PriorBuyerRecord.owner] is a latch: no later build clears it.
 */
object PriorBuyerPolicy {
    /** Beatwheel stays a paid app (owner decision 2026-12-15), so every install is a paid-era install: any
     *  install time before the end of time counts, and a fresh install is an owner at its first start, offline.
     *  Never lowered in any later build; 1.1.0 shipped 0, which made a paying installer meet a free tier. */
    const val PAID_UNTIL_MS = Long.MAX_VALUE
    const val UPDATE_GAP_MS = 60_000L

    fun next(record: PriorBuyerRecord, facts: InstallFacts, paidUntilMs: Long = PAID_UNTIL_MS): PriorBuyerRecord = when {
        record.owner -> record
        // 1.1.1 on: the install time alone decides, on every start; the files and the update gap are never read again.
        paidUntilMs > 0L -> PriorBuyerRecord(decided = true, owner = isPaidEraInstall(facts.firstInstallTime, paidUntilMs))
        record.decided -> record
        // 1.1.0, while the app is still paid: an install that is already an update, or one 1.0.0 has written to.
        else -> PriorBuyerRecord(
            decided = true,
            owner = facts.databaseExists || facts.dataStoreExists ||
                facts.lastUpdateTime - facts.firstInstallTime >= UPDATE_GAP_MS,
        )
    }

    /** An install older than the cutoff was a paid install. */
    fun isPaidEraInstall(firstInstallTimeMs: Long, cutoffMs: Long): Boolean = firstInstallTimeMs in 1 until cutoffMs
}
