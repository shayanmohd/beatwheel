package com.mohdshayan.beatwheel.core.unlock

/**
 * What the free tier allows. Every gate passes in whether the full unlock is on
 * (ServiceLocator.unlock.state.value.unlocked), so each rule here is a JVM test. Nothing in the free tier
 * ever moves behind the unlock later; features may only move from the unlock to free.
 */
object FreeTier {
    const val FREE_MAX_MS = 5 * 60 * 1000L
    const val FULL_MAX_MS = 60 * 60 * 1000L

    /** The meter publishes when no drone sounds, or with the unlock. */
    fun meterPublishes(droneHz: Double, full: Boolean): Boolean = droneHz <= 0.0 || full

    fun capOnStart(full: Boolean): Long = if (full) FULL_MAX_MS else FREE_MAX_MS

    /** A running recording's cap grows when the unlock turns on and never shrinks. */
    fun nextCap(currentCap: Long, full: Boolean): Long = if (full) FULL_MAX_MS else currentCap

    fun canStartRecording(full: Boolean, dronePlaying: Boolean): Boolean = full || !dronePlaying
    fun canStartDrone(full: Boolean, recording: Boolean): Boolean = full || !recording
    fun canCopyProfile(full: Boolean): Boolean = full
    fun canCreateTemperament(fullNow: Boolean, editorOpenedWhileFull: Boolean): Boolean = fullNow || editorOpenedWhileFull
}
