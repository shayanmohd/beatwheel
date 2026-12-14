package com.mohdshayan.beatwheel.billing

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File

/**
 * Beatwheel is a paid app, and Play Billing cannot see who bought the app itself. Since 1.1.1 every install
 * counts as an owner (PriorBuyerPolicy.PAID_UNTIL_MS is the end of time), so everything is unlocked at the
 * first start, offline. The answer lives in shared_prefs/legacy_owner.xml, which travels with beatwheel.db:
 * never to cloud backup, always with device transfer. The answer is never cleared. Keep this check in every
 * later build.
 */
object LegacyOwner {
    private const val FILE = "legacy_owner"
    private const val DECIDED = "decided"
    private const val OWNER = "owner"

    /**
     * Called as the first statement of App.onCreate after super.onCreate(), before anything opens Room or
     * DataStore. In 1.1.0 it looked for the database and the DataStore file that 1.0.0 writes on its first
     * launch; from 1.1.1 only the install time is read, and it always says owner.
     */
    // commit(), not apply(): the answer must be on disk before Room or DataStore can create those files.
    @SuppressLint("ApplySharedPref")
    fun settle(context: Context) {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val record = PriorBuyerRecord(prefs.getBoolean(DECIDED, false), prefs.getBoolean(OWNER, false))
        if (record.owner) return
        val readFiles = PriorBuyerPolicy.PAID_UNTIL_MS == 0L && !record.decided
        val info = packageInfo(context)
        val facts = InstallFacts(
            databaseExists = readFiles && context.getDatabasePath("beatwheel.db").exists(),
            dataStoreExists = readFiles && File(context.filesDir, "datastore/app_prefs.preferences_pb").exists(),
            firstInstallTime = info.firstInstallTime,
            lastUpdateTime = info.lastUpdateTime,
        )
        val next = PriorBuyerPolicy.next(record, facts)
        if (next != record) prefs.edit().putBoolean(DECIDED, next.decided).putBoolean(OWNER, next.owner).commit()
    }

    /** The repository's legacyOwner seam: true once this install is known to be an earlier purchase. */
    fun isOwner(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(OWNER, false)

    private fun packageInfo(context: Context) = if (Build.VERSION.SDK_INT >= 33) {
        context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0)
    }
}
