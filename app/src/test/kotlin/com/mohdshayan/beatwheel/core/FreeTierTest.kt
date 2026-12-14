package com.mohdshayan.beatwheel.core

import com.mohdshayan.beatwheel.billing.UnlockState
import com.mohdshayan.beatwheel.core.unlock.FreeTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The four gates, which stay dormant: every install is an owner, so each one passes. */
class FreeTierTest {
    private val free = FreeTier.FREE_MAX_MS
    private val full = FreeTier.FULL_MAX_MS

    @Test
    fun meterGate() {
        assertTrue(FreeTier.meterPublishes(0.0, full = false))
        assertTrue(FreeTier.meterPublishes(0.0, full = true))
        assertFalse(FreeTier.meterPublishes(220.0, full = false))
        assertTrue(FreeTier.meterPublishes(220.0, full = true))
    }

    @Test
    fun capsStartAtFiveOrSixtyMinutes() {
        assertEquals(300_000L, FreeTier.capOnStart(false))
        assertEquals(3_600_000L, FreeTier.capOnStart(true))
    }

    @Test
    fun capGrowsWhenUnlockedMidSession() = assertEquals(full, FreeTier.nextCap(free, true))

    @Test
    fun capNeverShrinks() {
        assertEquals(full, FreeTier.nextCap(full, false))
        assertEquals(free, FreeTier.nextCap(free, false))
    }

    @Test
    fun droneAndRecordingAreExclusiveOnlyWhenFree() {
        assertFalse(FreeTier.canStartRecording(full = false, dronePlaying = true))
        assertTrue(FreeTier.canStartRecording(full = false, dronePlaying = false))
        assertTrue(FreeTier.canStartRecording(full = true, dronePlaying = true))
        assertFalse(FreeTier.canStartDrone(full = false, recording = true))
        assertTrue(FreeTier.canStartDrone(full = false, recording = false))
        assertTrue(FreeTier.canStartDrone(full = true, recording = true))
    }

    @Test
    fun copyAndNewTemperamentGates() {
        assertFalse(FreeTier.canCopyProfile(false))
        assertTrue(FreeTier.canCopyProfile(true))
        assertFalse(FreeTier.canCreateTemperament(fullNow = false, editorOpenedWhileFull = false))
        assertTrue(FreeTier.canCreateTemperament(fullNow = false, editorOpenedWhileFull = true))
        assertTrue(FreeTier.canCreateTemperament(fullNow = true, editorOpenedWhileFull = false))
    }

    @Test
    fun unlockedIsTheOwnerLatch() {
        assertFalse(UnlockState().unlocked)
        assertTrue(UnlockState(legacyOwner = true).unlocked)
    }
}
