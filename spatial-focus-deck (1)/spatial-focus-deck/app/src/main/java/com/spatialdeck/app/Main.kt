package com.spatialdeck.app

import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultStage
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope

/**
 * PICO Spatial SDK entry point. Every spatial container used by the app is declared
 * inside mainApp; the manifest selects DefaultStage as the initial container.
 */
fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultStage {
        PicoTheme {
            DeckStage()
        }
    }
}
