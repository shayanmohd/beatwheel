package com.mohdshayan.beatwheel.core

import com.mohdshayan.beatwheel.billing.PriorBuyerPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Claims the listing, the privacy policy and the Data safety answer rest on, read from the sources.
 * Gradle runs unit tests from app/, so the paths are relative to it.
 */
class ShippingClaimsTest {
    private val entitlementExclude = """<exclude domain="file" path="datastore/entitlement.preferences_pb" />"""

    private fun read(path: String) = File(path).readText()

    private fun excludes(xml: String) = Regex("<exclude[^>]*/>").findAll(xml).map { it.value }.toList()

    @Test
    fun manifestRemovesBothNetworkPermissions() {
        val manifest = read("src/main/AndroidManifest.xml")
        assertTrue(manifest.contains("""android:name="android.permission.INTERNET" tools:node="remove""""))
        assertTrue(manifest.contains("""android:name="android.permission.ACCESS_NETWORK_STATE" tools:node="remove""""))
        val kept = Regex("<uses-permission[^>]*>").findAll(manifest).map { it.value }
            .filter { "INTERNET" in it || "ACCESS_NETWORK_STATE" in it }
            .filterNot { """tools:node="remove"""" in it }
            .toList()
        assertEquals(emptyList<String>(), kept)
    }

    @Test
    fun earlierBuyersTravelWithTheDatabaseAndTheUnlockNever() {
        val rules = read("src/main/res/xml/data_extraction_rules.xml")
        val cloud = excludes(rules.substringAfter("<cloud-backup>").substringBefore("</cloud-backup>"))
        for (domain in listOf("root", "file", "database", "sharedpref", "external")) {
            assertTrue(domain, """<exclude domain="$domain" path="." />""" in cloud)
        }
        assertTrue(entitlementExclude in cloud)
        // shared_prefs/legacy_owner.xml moves with beatwheel.db; only the unlock's own file stays behind.
        val transfer = excludes(rules.substringAfter("<device-transfer>").substringBefore("</device-transfer>"))
        assertEquals(listOf(entitlementExclude), transfer)
        val old = excludes(read("src/main/res/xml/backup_rules.xml"))
        for (domain in listOf("root", "file", "database", "sharedpref", "external")) {
            assertTrue(domain, """<exclude domain="$domain" path="." />""" in old)
        }
        assertTrue(entitlementExclude in old)
    }

    @Test
    fun noPriceIsHardCoded() {
        // Google Play shows the price; the app only ever shows Play's formattedPrice. Fonts and images are skipped.
        val hits = listOf(File("src/main/kotlin"), File("src/main/res"))
            .flatMap { root -> root.walk().filter { it.isFile && it.extension in setOf("kt", "xml") }.toList() }
            .filter { f -> f.readText().let { t -> listOf("3.99", "USD", "INR", "₹").any { it in t } } }
            .map { it.path }
        assertTrue(File("src/main/kotlin").isDirectory)
        assertEquals(emptyList<String>(), hits)
    }

    @Test
    fun paidUntilIsUnsetOrPlausible() {
        val paidUntil = PriorBuyerPolicy.PAID_UNTIL_MS
        // 0 in 1.1.0; from 1.1.1 on, a moment between 2026-10-02 and 2027-01-01 UTC.
        assertTrue(paidUntil == 0L || paidUntil in 1_790_899_200_000L until 1_798_761_600_000L)
    }

    @Test
    fun earlierBuyersAreDecidedFirstInAppOnCreate() {
        // Plan risk 6: anything that opens Room or DataStore before this check makes every fresh install an earlier buyer.
        val body = read("src/main/kotlin/com/mohdshayan/beatwheel/App.kt").substringAfter("override fun onCreate() {")
        val statements = body.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("//") }
        assertEquals(listOf("super.onCreate()", "LegacyOwner.settle(this)"), statements.take(2))
    }

    @Test
    fun earlierBuyerCheckLooksForTheFilesOnePointZeroWrites() {
        // 1.0.0 (cc912ad) writes databases/beatwheel.db and files/datastore/app_prefs.preferences_pb on its first launch.
        val legacy = read("src/main/kotlin/com/mohdshayan/beatwheel/billing/LegacyOwner.kt")
        assertTrue(legacy.contains("""getDatabasePath("beatwheel.db")"""))
        assertTrue(legacy.contains("""File(context.filesDir, "datastore/app_prefs.preferences_pb")"""))
        val database = read("src/main/kotlin/com/mohdshayan/beatwheel/data/db/AppDatabase.kt")
        assertTrue(Regex("""Room\.databaseBuilder\([^)]*"beatwheel\.db"""").containsMatchIn(database))
        val prefs = read("src/main/kotlin/com/mohdshayan/beatwheel/data/prefs/AppPrefs.kt")
        assertTrue(prefs.contains("""preferencesDataStore(name = "app_prefs")"""))
    }

    @Test
    fun unlockStateSeesEarlierBuyers() {
        // Without this seam every earlier buyer would be relocked.
        val locator = read("src/main/kotlin/com/mohdshayan/beatwheel/di/ServiceLocator.kt")
        assertTrue(Regex("""legacyOwner = \{[^}]*LegacyOwner\.isOwner\(context\)""").containsMatchIn(locator))
    }

    @Test
    fun releaseBuildsNeverForceTheUnlock() {
        val release = read("src/release/kotlin/com/mohdshayan/beatwheel/billing/EntitlementOverride.kt")
        assertTrue(release.contains("fun forced(): Boolean? = null"))
        assertFalse(release.contains("SystemProperties"))
        assertFalse(release.contains("debug.beatwheel.full"))
    }
}
