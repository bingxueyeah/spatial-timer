package com.spatialcraft.spatialtimer.content

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.pico.spatial.core.ecs.AccessibilityComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.ViewCoordinateSpace
import com.pico.spatial.core.ecs.resource.AssetBundle
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.setAccessibilityActions
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private class ClockOwner {
    var root: Entity? = null
    var second: Entity? = null
    var minute: Entity? = null
    var loading: Job? = null
    var bundle: AssetBundle? = null
    val release = mutableListOf<() -> Unit>()
    fun close() {
        loading?.cancel()
        root?.destroy(true)
        root = null
        bundle?.close()
        bundle = null
        release.asReversed().forEach { it() }
        release.clear()
    }
}

@Composable
fun ClockScene(elapsedMs: Long, state: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val owner = remember { ClockOwner() }
    var size by remember { mutableStateOf(IntSize.Zero) }
    var error by remember { mutableStateOf<String?>(null) }
    DisposableEffect(owner) { onDispose { owner.close() } }
    Box(modifier.onSizeChanged { size = it }) {
        SpatialView(
            modifier = Modifier.fillMaxSize(),
            initial = { content, _ ->
                val clock = Entity()
                clock.setName("TimerClock")
                clock.components.set(AccessibilityComponent(label = "3D timer clock", value = state).apply {
                    isAccessibilityElement = true
                })
                owner.root = clock
                content.addEntity(clock)
                content.setAccessibilityActions(clock, "timer.clock") {}
                fun hand(name: String, width: Float, length: Float, z: Float, color: Color4): Entity {
                    val mesh = MeshResource.createBox(Vector3(width, length, 0.006f), width / 3f)
                    val material = UnlitMaterial.create().apply { setBaseColor(color) }
                    owner.release.add { material.close() }
                    owner.release.add { mesh.close() }
                    val pivot = Entity().apply { setName(name) }
                    val model = ModelEntity(mesh, material).apply {
                        components[TransformComponent::class.java]!!.setPosition(Vector3(0f, length / 2f - 0.012f, z))
                    }
                    pivot.addChild(model)
                    clock.addChild(pivot)
                    return pivot
                }
                owner.minute = hand("MinuteHand", 0.011f, 0.084f, 0.043f, Color4(0.14f,0.25f,0.37f,1f))
                owner.second = hand("SecondHand", 0.006f, 0.132f, 0.052f, Color4(0.94f,0.46f,0.40f,1f))
                val hubMesh = MeshResource.createSphere(0.012f)
                val hubMaterial = UnlitMaterial.create().apply { setBaseColor(Color4(0.21f,0.37f,0.52f,1f)) }
                owner.release.add { hubMaterial.close() }
                owner.release.add { hubMesh.close() }
                clock.addChild(ModelEntity(hubMesh, hubMaterial).apply {
                    components[TransformComponent::class.java]!!.setPosition(Vector3(0f,0f,0.058f))
                })
                owner.loading = scope.launch {
                    var model: Entity? = null
                    try {
                        val bundle = AssetBundle.load("asset://clock_body.bundle")
                        owner.bundle = bundle
                        val loaded = Entity.loadSuspend("Scenes/Hi", bundle)
                        model = loaded
                        clock.addChild(loaded)
                        model = null
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        error = "Clock could not load"
                        android.util.Log.e("SpatialTimer", "Clock model load failed", failure)
                    } finally { model?.destroy(true) }
                }
            },
            update = { content, _ ->
                owner.root?.let { clock ->
                    if (size.width > 0 && size.height > 0) {
                        val center = content.convertPosition(Vector3(size.width / 2f, size.height / 2f, 0f),
                            ViewCoordinateSpace.Local, content.localSpatialCoordinateSpace)
                        val edge = content.convertPosition(Vector3(size.width / 2f + size.width * 0.44f, size.height / 2f, 0f),
                            ViewCoordinateSpace.Local, content.localSpatialCoordinateSpace)
                        val scale = kotlin.math.abs(edge.x - center.x) / 0.16f
                        clock.components[TransformComponent::class.java]!!.apply {
                            setPosition(center)
                            setScaleVector(Vector3(scale))
                        }
                    }
                    clock.components[AccessibilityComponent::class.java]?.value = state
                }
                owner.second?.components?.get(TransformComponent::class.java)?.setEulerAngles(
                    EulerAngles(0f,0f,-(elapsedMs % 60000) / 60000f * 360f))
                owner.minute?.components?.get(TransformComponent::class.java)?.setEulerAngles(
                    EulerAngles(0f,0f,-(elapsedMs % 3600000) / 3600000f * 360f))
            },
        )
        error?.let { Text(it) }
    }
}
