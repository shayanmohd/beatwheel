package com.mohdshayan.beatwheel.billing

/**
 * Debug builds can force the free tier or the full unlock for store screenshots and UI checks:
 *   adb shell setprop debug.beatwheel.full 0     (free)
 *   adb shell setprop debug.beatwheel.full 1     (full unlock)
 * and clear it with an empty value for the real answer. It is read once, when the process starts, so
 * force-stop the app after changing it. It acts through the repository's earlier-purchase seam, so a forced
 * unlock shows as the earlier-buyer state. Debug builds carry the .debug package suffix, so Google Play
 * never sells them the real product, and the release version of this file always returns null.
 */
object EntitlementOverride {
    fun forced(): Boolean? = when (systemProperty("debug.beatwheel.full").trim()) {
        "1" -> true
        "0" -> false
        else -> null
    }

    private fun systemProperty(key: String): String = try {
        Class.forName("android.os.SystemProperties")
            .getMethod("get", String::class.java)
            .invoke(null, key) as String
    } catch (e: Exception) {
        ""
    }
}
