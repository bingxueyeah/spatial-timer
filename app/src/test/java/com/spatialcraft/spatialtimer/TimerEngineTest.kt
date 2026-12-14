package com.spatialcraft.spatialtimer

import com.spatialcraft.spatialtimer.domain.model.TimerEngine
import org.junit.Assert.*
import org.junit.Test

class TimerEngineTest {
    @Test fun pauseAndResumeExcludePausedTimeAndRepeatedStart() {
        val timer = TimerEngine()
        timer.start(1000)
        timer.start(2000)
        timer.pause(3500)
        assertEquals(2500L, timer.display(9000))
        timer.start(10000)
        assertEquals(4000L, timer.display(11500))
        timer.reset()
        assertEquals(0L, timer.display(20000))
        assertFalse(timer.running)
    }
    @Test fun countdownCompletesOnceAndCanRestart() {
        val timer = TimerEngine(durationMs = 60000)
        timer.start(1000)
        assertEquals(500L, timer.remaining(60500))
        assertTrue(timer.advance(63000))
        assertFalse(timer.advance(64000))
        assertEquals(0L, timer.display(64000))
        timer.start(70000)
        assertEquals(60000L, timer.display(70000))
        timer.select(300000)
        assertEquals(300000L, timer.display(100000))
        assertFalse(timer.running)
    }
}
