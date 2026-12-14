# Spatial Timer

PICO Spatial SDK 6.3.4, Kotlin/Compose, a single 900 × 560 × 280 dp volumetric window. Package `com.spatialcraft.spatialtimer`; launcher `.platform.LaunchActivity`.

All 2D UI uses SpatialUI under `PicoTheme`; never use Material or Material3. `ui/timer/TimerScreen.kt` observes lifecycle-aware state; `TimerViewModel.kt` owns timing and local preferences. `ui/timer/components/TimerPanel.kt` owns the native controls. `domain/model/TimerEngine.kt` contains pure timing rules. `ClockScene.kt` owns 3D model loading, dynamic hands, coordinate conversion and destruction. The real Editor-authored clock is prepacked in `app/src/main/assets/clock_body.bundle` with its scene sidecar. Runtime loading key `Scenes/Hi` comes from its checked pack root. Do not regenerate Editor assets during Gradle builds. Keep bundles stored in the APK.

Read `docs/performance/app-budget.md` before changing scene load, during review and after recovery; update it when requirements or concurrent resources change. The clock and panel share one owner; hands show elapsed time even when digits show countdown remaining time.

Design: `design/design-doc.md`, runnable `design/preview.html`, generated `design/preview-regions.json`. Original launcher layers are `design/assets/app-icon/icon_bg.png` then `icon_fg2.png`, integrated with `pico-cli project icon create`. English is primary for US VibeLab.

Use JDK 17 for Gradle builds (PICO CLI may use its separately configured JDK). Build with `./gradlew assembleDebug testDebugUnitTest`; release with root `./gradlew assembleRelease`. APK install/launch and screenshot/video work follow the general PICO skills. The task owns AVD `SpatialTimerUS`; stop it on delivery. Runtime evidence is required; compilation alone is insufficient. Publish through root `vibelab.yaml`; keep local `.vibelab/`, root `assets/`, `.scratch/`, SDK paths and credentials out of Git.
