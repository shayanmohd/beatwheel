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
    fun everyInstallIsAnOwnerWhileThePaidAppStaysPaid() {
        // Owner decision 2026-12-15: Beatwheel stays paid, so no install may ever meet a free tier or a price.
        assertEquals(Long.MAX_VALUE, PriorBuyerPolicy.PAID_UNTIL_MS)
    }

    @Test
    fun noBillingIsBundledAndNoPurchaseScreenExists() {
        // Beatwheel is paid: no Play Billing, no unlock screen, no purchase text in the settings.
        assertFalse(read("build.gradle.kts").contains("billingclient"))
        assertFalse(File("src/main/kotlin/com/mohdshayan/beatwheel/ui/unlock").exists())
        val settings = read("src/main/kotlin/com/mohdshayan/beatwheel/ui/settings/SettingsScreen.kt")
        for (text in listOf("Restore purchase", "See the full unlock", "Full unlock")) assertFalse(text, text in settings)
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
    fun unlockStateReadsTheOwnerLatch() {
        val locator = read("src/main/kotlin/com/mohdshayan/beatwheel/di/ServiceLocator.kt")
        assertTrue(Regex("""isOwner = \{[^}]*LegacyOwner\.isOwner\(context\)""").containsMatchIn(locator))
    }
}
