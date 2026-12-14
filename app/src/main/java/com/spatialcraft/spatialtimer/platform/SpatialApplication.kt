package com.spatialcraft.spatialtimer.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.spatialcraft.spatialtimer.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
