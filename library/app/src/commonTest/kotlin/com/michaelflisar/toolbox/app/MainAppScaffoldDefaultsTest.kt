package com.michaelflisar.toolbox.app

import com.michaelflisar.toolbox.app.features.navigation.ToolbarConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame

class MainAppScaffoldDefaultsTest {

    @Test
    fun standardToolbarSubtitleChangeUpdatesConfigWithoutChangingContentKey() {
        val previousConfig = ToolbarConfig.Standard(
            title = "Routines",
            subtitle = "0",
        )
        val latestConfig = ToolbarConfig.Standard(
            title = "Routines",
            subtitle = "2",
        )
        val previousState = MainAppScaffoldDefaults.toolbarContentState(previousConfig)
        val latestState = MainAppScaffoldDefaults.toolbarContentState(latestConfig)

        assertNotEquals(previousState, latestState)
        assertEquals(
            MainAppScaffoldDefaults.toolbarContentKey(previousState),
            MainAppScaffoldDefaults.toolbarContentKey(latestState),
        )
        assertSame(
            latestConfig,
            (latestState as MainAppScaffoldDefaults.ToolbarContentState.Standard).config,
        )
    }
}
