package com.spatialcraft.spatialtimer.ui.timer

data class TimerUiState(
    val digital: String = "00:00.0",
    val status: String = "Ready",
    val running: Boolean = false,
    val complete: Boolean = false,
    val durationMs: Long = 0,
    val elapsedMs: Long = 0,
)

sealed interface Event {
    data object StartPause : Event
    data object Reset : Event
    data class SelectMode(val durationMs: Long) : Event
}
