package com.spatialcraft.spatialtimer.ui.timer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.*
import com.spatialcraft.spatialtimer.content.ClockScene
import com.spatialcraft.spatialtimer.ui.timer.TimerUiState
import com.spatialcraft.spatialtimer.ui.timer.Event

private val Panel = Color(0xFF182E4A) // design-style: fixed-figma-color design/preview.html#controls-panel
private val Secondary = Color(0xFF29415E) // design-style: fixed-figma-color design/preview.html#controls-panel
private val Mint = Color(0xFF80E5CA) // design-style: fixed-figma-color design/preview.html#controls-panel

@Composable
fun TimerContent(state: TimerUiState, onEvent: (Event) -> Unit) {
    Row(
        Modifier.fillMaxSize().padding(42.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(44.dp),
    ) {
        ClockScene(state.elapsedMs, "${state.status}, ${state.digital}", Modifier.size(360.dp))
        Column(
            Modifier.width(380.dp).clip(RoundedCornerShape(32.dp)).background(Panel).padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("Spatial Timer", color = Color.White, fontSize = 28.sp, style = PicoTheme.typography.titleMedium)
            Spacer(Modifier.height(18.dp))
            Text(state.digital, color = Color(0xFFF3F7FB), fontSize = 54.sp, fontFamily = FontFamily.Monospace, // design-style: fixed-figma-color design/preview.html#controls-panel
                modifier = Modifier.semantics { contentDescription = "Timer time"; stateDescription = state.digital })
            Text(state.status, color = Mint, style = PicoTheme.typography.bodyMedium,
                modifier = Modifier.semantics { stateDescription = state.status })
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModeButton("Stopwatch", 0, state.durationMs, !state.running) { onEvent(Event.SelectMode(0)) }
                ModeButton("1 min", 60000, state.durationMs, !state.running) { onEvent(Event.SelectMode(60000)) }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModeButton("5 min", 300000, state.durationMs, !state.running) { onEvent(Event.SelectMode(300000)) }
                ModeButton("10 min", 600000, state.durationMs, !state.running) { onEvent(Event.SelectMode(600000)) }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onEvent(Event.StartPause) },
                    size = ButtonDefaults.Regular,
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Panel),
                ) { Text(if (state.running) "Pause" else if (state.complete) "Restart" else "Start") }
                Button(onClick = { onEvent(Event.Reset) }, size = ButtonDefaults.Regular,
                    colors = ButtonDefaults.buttonColors(containerColor = Secondary, contentColor = Color.White)) { Text("Reset") }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ModeButton(label: String, duration: Long, selectedDuration: Long, enabled: Boolean, onClick: () -> Unit) {
    val selectedMode = selectedDuration == duration
    Button(onClick = onClick, enabled = enabled, size = ButtonDefaults.Regular,
        modifier = Modifier.semantics { selected = selectedMode },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selectedMode) Color(0xFF3B6086) else Secondary, contentColor = Color.White, // design-style: fixed-figma-color design/preview.html#controls-panel
        )) { Text(label) }
}
