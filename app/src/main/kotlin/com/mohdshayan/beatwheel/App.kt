package com.mohdshayan.beatwheel

import android.app.Application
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
    }
}
