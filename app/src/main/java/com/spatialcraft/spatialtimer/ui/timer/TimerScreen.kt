package com.spatialcraft.spatialtimer.ui.timer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.spatialcraft.spatialtimer.ui.timer.components.TimerContent

@Composable
fun TimerScreen() {
    val context = LocalContext.current
    val model: TimerViewModel = viewModel(factory = TimerViewModel.factory(context.applicationContext))
    val state by model.state.collectAsStateWithLifecycle()
    TimerContent(state, model::onEvent)
}
