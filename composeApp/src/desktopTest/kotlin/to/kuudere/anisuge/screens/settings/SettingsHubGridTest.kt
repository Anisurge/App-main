package com.r3ap3redit.anisurgex.screens.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SettingsHubGridTest {
    @Test
    fun phoneSettingsUseATwoColumnDirectory() {
        assertEquals(2, settingsHubColumns(390f))
        assertEquals(3, settingsHubColumns(720f))
        assertEquals(4, settingsHubColumns(1280f))
    }

    @Test
    fun wideDirectoryPlacesGroupsInTwoColumns() {
        assertEquals(1, settingsHubGroupColumns(720f))
        assertEquals(2, settingsHubGroupColumns(1280f))
    }

    @Test
    fun directoryCoversEverySettingsDestinationOnce() {
        val tabs = SETTINGS_HUB_GROUPS.flatMap { it.tabs }
        assertEquals(tabs.size, tabs.toSet().size)
        assertTrue(SettingsTab.Profile in tabs)
        assertTrue(SettingsTab.Extensions in tabs)
        assertTrue(SettingsTab.Connect in tabs)
        assertTrue(SettingsTab.Preferences in tabs)
        assertTrue(SettingsTab.Discord in tabs)
        assertTrue(SettingsTab.Backup in tabs)
    }
}
