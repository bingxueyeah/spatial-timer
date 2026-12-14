package com.spatialcraft.spatialtimer

import com.spatialcraft.spatialtimer.ui.timer.TimerScreen
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        DefaultWindowContainer {
            PicoTheme {
                TimerScreen()
            }
        }
    }
