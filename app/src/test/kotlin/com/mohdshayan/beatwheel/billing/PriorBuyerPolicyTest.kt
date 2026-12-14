package com.mohdshayan.beatwheel.billing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Who keeps the full unlock. Beatwheel stays paid, so since 1.1.1 every install is an owner; the cutoff and 1.1.0's
 * file and update-gap branches stay pinned because the policy still contains them.
 */
class PriorBuyerPolicyTest {
    private val t0 = 1_791_000_000_000L // any install time
    private val p = 1_792_000_000_000L // a sample cutoff, to pin the cutoff branch
    private val hour = 60 * 60 * 1000L
    private val day = 24 * hour
    private val undecided = PriorBuyerRecord(decided = false, owner = false)
    private val decidedFree = PriorBuyerRecord(decided = true, owner = false)

    private fun facts(db: Boolean = false, ds: Boolean = false, first: Long = t0, last: Long = first) =
        InstallFacts(databaseExists = db, dataStoreExists = ds, firstInstallTime = first, lastUpdateTime = last)

    private fun next(record: PriorBuyerRecord, facts: InstallFacts, paidUntil: Long) =
        PriorBuyerPolicy.next(record, facts, paidUntilMs = paidUntil)

    @Test
    fun shippedCutoffIsTheEndOfTime() =
        assertEquals(Long.MAX_VALUE, PriorBuyerPolicy.PAID_UNTIL_MS)

    @Test
    fun freshInstallNowIsAnOwnerWithTheShippedCutoff() {
        val now = System.currentTimeMillis()
        // The default cutoff, as the app runs: no data files, no update gap, installed just now.
        assertEquals(PriorBuyerRecord(decided = true, owner = true), PriorBuyerPolicy.next(undecided, facts(first = now)))
    }

    @Test
    fun everyInstallIsAnOwnerWithTheShippedCutoff() {
        val now = System.currentTimeMillis()
        for (record in listOf(undecided, decidedFree)) for (db in listOf(false, true)) for (ds in listOf(false, true)) {
            for (first in listOf(t0, now, now + 400 * day)) for (gap in listOf(0L, 3 * day)) {
                assertTrue(PriorBuyerPolicy.next(record, facts(db, ds, first, first + gap)).owner)
            }
        }
    }

    @Test
    fun openedOnePointZeroThenUpdatedIsAPriorBuyer() =
        assertEquals(PriorBuyerRecord(decided = true, owner = true), next(undecided, facts(db = true, ds = true, last = t0 + 3 * day), 0L))

    @Test
    fun neverOpenedOnePointZeroThenUpdatedIsAPriorBuyer() =
        assertTrue(next(undecided, facts(last = t0 + 2 * day), 0L).owner)

    @Test
    fun eitherDataFileAloneCounts() {
        assertTrue(next(undecided, facts(db = true), 0L).owner)
        assertTrue(next(undecided, facts(ds = true), 0L).owner)
    }

    @Test
    fun freshInstallIsNotAPriorBuyer() =
        assertEquals(decidedFree, next(undecided, facts(), 0L))

    @Test
    fun updateGapBoundary() {
        assertFalse(next(undecided, facts(last = t0 + 59_999), 0L).owner)
        assertTrue(next(undecided, facts(last = t0 + 60_000), 0L).owner)
    }

    @Test
    fun decisionIsNeverRecomputed() =
        // The second start of a fresh 1.1.0 install, after its own first launch created both files.
        assertEquals(decidedFree, next(decidedFree, facts(db = true, ds = true, last = t0 + 3 * day), 0L))

    @Test
    fun latchHolds() {
        val owner = PriorBuyerRecord(decided = true, owner = true)
        for (db in listOf(false, true)) for (ds in listOf(false, true)) {
            for (first in listOf(t0, p - 1, p, p + day)) for (gap in listOf(0L, 3 * day)) for (paidUntil in listOf(0L, p)) {
                assertEquals(owner, next(owner, facts(db, ds, first, first + gap), paidUntil))
            }
        }
    }

    @Test
    fun cutoffUpgradesWindowBuyers() =
        assertTrue(next(decidedFree, facts(first = p - 1), p).owner)

    @Test
    fun cutoffBoundary() {
        assertFalse(next(decidedFree, facts(first = p), p).owner)
        assertFalse(next(decidedFree, facts(first = p + 1), p).owner)
    }

    @Test
    fun cutoffIgnoresDataFilesAndUpdateGap() =
        assertEquals(decidedFree, next(undecided, facts(db = true, ds = true, first = p + hour, last = p + 3 * day), p))

    @Test
    fun cutoffDecidesUndecidedInstalls() =
        assertTrue(next(undecided, facts(first = p - day), p).owner)
}
