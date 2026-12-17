package com.michaelflisar.toolbox.app

import com.michaelflisar.toolbox.app.features.navigation.ToolbarConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class MainAppScaffoldDefaultsTest {

    @Test
    fun standardToolbarSubtitleChangeUsesLatestConfigWithoutChangingContentState() {
        val previousConfig = ToolbarConfig.Standard(
            title = "Routines",
            subtitle = "0",
        )
        val latestConfig = ToolbarConfig.Standard(
            title = "Routines",
            subtitle = "2",
        )

        assertEquals(
            MainAppScaffoldDefaults.toolbarContentState(previousConfig),
            MainAppScaffoldDefaults.toolbarContentState(latestConfig),
        )
        assertSame(
            latestConfig,
            MainAppScaffoldDefaults.standardToolbarConfig(
                currentConfig = latestConfig,
                lastStandardConfig = previousConfig,
            ),
        )
    }
}
