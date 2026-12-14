package com.spatialcraft.spatialtimer.domain.model

/** Time comes from Android's monotonic clock; rendering never accumulates tick delays. */
class TimerEngine(
    var durationMs: Long = 0L,
    var accumulatedMs: Long = 0L,
    var startedAtMs: Long = 0L,
    var running: Boolean = false,
) {
    fun elapsed(now: Long): Long = (accumulatedMs + if (running) (now - startedAtMs).coerceAtLeast(0L) else 0L)
        .let { if (durationMs > 0L) it.coerceAtMost(durationMs) else it }
    fun remaining(now: Long): Long = (durationMs - elapsed(now)).coerceAtLeast(0L)
    fun display(now: Long): Long = if (durationMs > 0L) remaining(now) else elapsed(now)
    fun start(now: Long) {
        if (running) return
        if (durationMs > 0L && accumulatedMs >= durationMs) accumulatedMs = 0L
        startedAtMs = now
        running = true
    }
    fun pause(now: Long) {
        accumulatedMs = elapsed(now)
        running = false
    }
    fun reset() { accumulatedMs = 0L; running = false; startedAtMs = 0L }
    fun select(duration: Long) { durationMs = duration.coerceAtLeast(0L); reset() }
    fun advance(now: Long): Boolean {
        if (running && durationMs > 0L && remaining(now) == 0L) {
            accumulatedMs = durationMs
            running = false
            return true
        }
        return false
    }
}
