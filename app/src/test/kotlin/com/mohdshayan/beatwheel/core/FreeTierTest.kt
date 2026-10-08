package com.mohdshayan.beatwheel.core

import com.mohdshayan.beatwheel.billing.Entitlement
import com.mohdshayan.beatwheel.billing.StoreState
import com.mohdshayan.beatwheel.billing.UNLOCK_PRODUCT_ID
import com.mohdshayan.beatwheel.billing.UnlockState
import com.mohdshayan.beatwheel.core.unlock.FreeTier
import com.mohdshayan.beatwheel.ui.unlock.UnlockStatus
import com.mohdshayan.beatwheel.ui.unlock.UnlockView
import com.mohdshayan.beatwheel.ui.unlock.status
import com.mohdshayan.beatwheel.ui.unlock.view
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The four gates, and how the billing core's state reads on the unlock screen and in Settings. */
class FreeTierTest {
    private val free = FreeTier.FREE_MAX_MS
    private val full = FreeTier.FULL_MAX_MS

    @Test
    fun productIdIsFullUnlock() = assertEquals("full_unlock", UNLOCK_PRODUCT_ID)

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
    fun unlockedIsAnEarlierPurchaseOrAnOwnedUnlock() {
        assertFalse(UnlockState().unlocked)
        assertFalse(UnlockState(entitlement = Entitlement.LOCKED).unlocked)
        assertFalse(UnlockState(entitlement = Entitlement.PENDING).unlocked)
        assertTrue(UnlockState(entitlement = Entitlement.UNLOCKED).unlocked)
        assertTrue(UnlockState(entitlement = Entitlement.LOCKED, legacyOwner = true).unlocked)
    }

    @Test
    fun screenStateOrder() {
        val ready = UnlockState(entitlement = Entitlement.LOCKED, store = StoreState.READY, price = "the Play price")
        assertEquals(UnlockView.PRIOR, ready.copy(entitlement = Entitlement.UNLOCKED, legacyOwner = true).view())
        assertEquals(UnlockView.PURCHASED, ready.copy(entitlement = Entitlement.UNLOCKED).view())
        assertEquals(UnlockView.PENDING, ready.copy(entitlement = Entitlement.PENDING, store = StoreState.UNAVAILABLE).view())
        assertEquals(UnlockView.UNAVAILABLE, ready.copy(store = StoreState.UNAVAILABLE).view())
        assertEquals(UnlockView.UNAVAILABLE, ready.copy(store = StoreState.NOT_OFFERED).view())
        assertEquals(UnlockView.UNAVAILABLE, ready.copy(store = StoreState.OFFLINE).view())
        assertEquals(UnlockView.UNAVAILABLE, ready.copy(price = null).view())
        assertEquals(UnlockView.LOADING, UnlockState().view())
        assertEquals(UnlockView.AVAILABLE, ready.view())
    }

    @Test
    fun settingsStatus() {
        val ready = UnlockState(entitlement = Entitlement.LOCKED, store = StoreState.READY, price = "the Play price")
        assertEquals(UnlockStatus.PRIOR, ready.copy(legacyOwner = true).status())
        assertEquals(UnlockStatus.PURCHASED, ready.copy(entitlement = Entitlement.UNLOCKED).status())
        assertEquals(UnlockStatus.PENDING, ready.copy(entitlement = Entitlement.PENDING).status())
        assertEquals(UnlockStatus.FREE, UnlockState().status())
        assertEquals(UnlockStatus.FREE, ready.status())
        assertEquals(UnlockStatus.FREE, ready.copy(store = StoreState.UNAVAILABLE).status())
    }
}
