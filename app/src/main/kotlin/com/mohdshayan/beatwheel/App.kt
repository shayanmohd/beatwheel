package com.mohdshayan.beatwheel

import android.app.Application
import com.mohdshayan.beatwheel.billing.Entitlement
import com.mohdshayan.beatwheel.billing.LegacyOwner
import com.mohdshayan.beatwheel.di.ServiceLocator
import kotlinx.coroutines.launch

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // Keep first: it looks for 1.0.0's database and DataStore file before this build creates its own.
        LegacyOwner.settle(this)
        ServiceLocator.init(this)
        // Built here, on the main thread, so no gate (the audio thread among them) builds it first elsewhere.
        ServiceLocator.unlock
        ServiceLocator.appScope.launch {
            ServiceLocator.profiles.ensureSeeded()
            ServiceLocator.tuner
            ServiceLocator.recorder
        }
        // The one notice when Google Play turns a bought unlock off (a refund or another account). The
        // repository relocks only in that case; an earlier purchase is never relocked.
        ServiceLocator.unlockScope.launch {
            var was = Entitlement.UNKNOWN
            ServiceLocator.unlock.state.collect { s ->
                if (was == Entitlement.UNLOCKED && s.entitlement == Entitlement.LOCKED && !s.legacyOwner) {
                    ServiceLocator.messages.show("The full unlock is no longer on this Google account. Everything you made is still here.")
                }
                was = s.entitlement
            }
        }
    }
}
