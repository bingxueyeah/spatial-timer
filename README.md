# Spatial Timer

A simple PICO Spatial application with a real 3D clock and a native 2D control panel. Start, pause, resume and reset a stopwatch, or choose a 1, 5 or 10 minute countdown. The clock hands show elapsed time; countdown digits show time remaining. A short tone plays once at completion.

English is the primary language for the US VibeLab listing. The application works offline and stores timer state locally. Running timers use a monotonic clock, including time spent outside the visible panel. A device reboot restores the saved timer paused.

## Build

Use JDK 17, Android SDK 35 and the included Gradle 8.13 wrapper. Set `JAVA_HOME` and `ANDROID_HOME` for your environment, and provide your usual local Android SDK configuration outside version control. All Maven dependencies resolve from public repositories. No Node, Spatial Editor, custom signing key or private Maven credential is required to build.

```sh
./gradlew assembleDebug testDebugUnitTest
./gradlew assembleRelease
```

The debug APK is `app/build/outputs/apk/debug/app-debug.apk`. The unsigned release APK is `app/build/outputs/apk/release/app-release-unsigned.apk`; VibeLab owns release signing. Package: `com.spatialcraft.spatialtimer`. Launch activity: `.platform.LaunchActivity`.

## Design and assets

The application uses Spatial SDK 6.3.4, SpatialUI and PicoTheme in a 900 × 560 × 280 dp volumetric window. The Editor-authored clock body is already packaged in `app/src/main/assets/clock_body.bundle` with a scene sidecar; the runtime load key is `Scenes/Hi`. Kotlin owns the two animated hands and lifecycle. Runtime assets are committed, so the cloud does not need Editor installation or asset generation.

`design/preview.html` is an interactive design reference; `design/design-doc.md` records layout and behavior. Web Preview does not replace the native 3D application. Original launcher artwork and integrated SDF resources are included. Read `docs/performance/app-budget.md` before changing scene complexity.

The VibeLab configuration is `vibelab.yaml`. Publishing images and video are local upload inputs under `assets/` and stay out of source control. `.vibelab/`, local SDK state, generated plugin resources and build outputs also remain local.
