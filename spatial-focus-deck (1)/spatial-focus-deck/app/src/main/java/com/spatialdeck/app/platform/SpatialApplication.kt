package com.spatialdeck.app.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.launch
import com.spatialdeck.app.mainApp

/**
 * Registers the spatial app entry point before SpatialLaunchActivity starts.
 * The PICO OS 6 runtime reads the Stage metadata from the manifest and opens it.
 */
class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(SpatialAppScope::mainApp)
    }
}
