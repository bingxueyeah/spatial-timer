package com.spatialcraft.spatialtimer.ui.timer

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.spatialcraft.spatialtimer.domain.model.TimerEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class TimerViewModel(private val prefs: SharedPreferences) : ViewModel() {
    private val engine: TimerEngine
    private val mutableState = MutableStateFlow(TimerUiState())
    val state = mutableState.asStateFlow()
    private var ticker: Job? = null
    private var tone: ToneGenerator? = null

    init {
        val now = SystemClock.elapsedRealtime()
        val sameBoot = kotlin.math.abs(System.currentTimeMillis() - now - prefs.getLong("boot", 0)) < 5000
        engine = TimerEngine(prefs.getLong("duration", 0), prefs.getLong("elapsed", 0),
            prefs.getLong("started", now), sameBoot && prefs.getBoolean("running", false))
        publish(now)
        startTicker()
    }

    fun onEvent(event: Event) {
        val now = SystemClock.elapsedRealtime()
        when (event) {
            Event.StartPause -> if (engine.running) engine.pause(now) else engine.start(now)
            Event.Reset -> engine.reset()
            is Event.SelectMode -> if (!engine.running) engine.select(event.durationMs)
        }
        publish(now)
        save()
        startTicker()
    }

    private fun startTicker() {
        ticker?.cancel()
        if (!engine.running) return
        ticker = viewModelScope.launch {
            while (engine.running) {
                val now = SystemClock.elapsedRealtime()
                if (engine.advance(now)) {
                    save()
                    runCatching {
                        if (tone == null) tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65)
                        tone?.startTone(ToneGenerator.TONE_PROP_ACK, 400)
                    }
                }
                publish(now)
                delay(100)
            }
        }
    }

    private fun publish(now: Long) {
        val value = engine.display(now)
        val seconds = value / 1000
        val complete = engine.durationMs > 0 && engine.accumulatedMs >= engine.durationMs
        val status = when {
            engine.running -> "Running"
            complete -> "Time is up"
            engine.accumulatedMs > 0 -> "Paused"
            else -> "Ready"
        }
        mutableState.value = TimerUiState(
            digital = String.format(Locale.US, "%02d:%02d.%d", seconds / 60, seconds % 60, value % 1000 / 100),
            status = status, running = engine.running, complete = complete,
            durationMs = engine.durationMs, elapsedMs = engine.elapsed(now),
        )
    }

    private fun save() {
        prefs.edit().putLong("duration", engine.durationMs).putLong("elapsed", engine.accumulatedMs)
            .putLong("started", engine.startedAtMs).putBoolean("running", engine.running)
            .putLong("boot", System.currentTimeMillis() - SystemClock.elapsedRealtime()).apply()
    }

    override fun onCleared() { ticker?.cancel(); tone?.release() }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(TimerViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return TimerViewModel(context.getSharedPreferences("timer", Context.MODE_PRIVATE)) as T
            }
        }
    }
}
