package dev.luma.keyboard

import dev.luma.keyboard.settings.unreadRelease
import dev.luma.keyboard.settings.updateHistory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdateHistoryTest {
    @Test
    fun freshInstallAndPendingPreferencesDoNotShowNotice() {
        assertNull(unreadRelease(33, seenVersion = 0, wasUpdated = false))
        assertNull(unreadRelease(33, seenVersion = null, wasUpdated = true))
    }

    @Test
    fun legacyUpgradeAndUpgradeSkippingVersionsShowCurrentRelease() {
        assertEquals(33, unreadRelease(33, seenVersion = 0, wasUpdated = true)?.versionCode)
        assertEquals(33, unreadRelease(33, seenVersion = 30, wasUpdated = true)?.versionCode)
    }

    @Test
    fun acknowledgedVersionAndDowngradeDoNotShowNotice() {
        assertNull(unreadRelease(33, seenVersion = 33, wasUpdated = true))
        assertNull(unreadRelease(32, seenVersion = 33, wasUpdated = true))
    }

    @Test
    fun historyShowsOnlyInstalledAndOlderVersionsNewestFirst() {
        assertEquals(listOf(32, 31, 30, 29, 28, 27, 26, 25), updateHistory(32).map { it.versionCode })
    }

    @Test
    fun currentBuildHasMatchingReleaseNotes() {
        val currentRelease = updateHistory(BuildConfig.VERSION_CODE).first()
        assertEquals(BuildConfig.VERSION_CODE, currentRelease.versionCode)
        assertEquals(BuildConfig.VERSION_NAME, currentRelease.versionName)
    }
}
