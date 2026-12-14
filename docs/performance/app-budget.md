# Spatial Timer resource budget

Provisional design allocation for Spatial SDK 6.3.4, Shared Space volumetric window. Read this before changing scene load or recovering the session. No headset performance measurement has been performed.

One co-visible clock: three circular surfaces, twelve repeated tick marks, two hands and a central hub; one native 2D panel. Reuse tick mesh and materials. Keep geometry below 10,000 triangles as an app-local planning target, not a platform limit. No physics, real-time lights, particles, transparent mesh layers or external textures. UI and hand updates are limited to 10 Hz while running; idle updates are avoided. Time is calculated from a monotonic clock independently of rendering.

Mesh/material resources and the root hierarchy belong to the clock composition. Destroy descendants before closing resources on disposal. No repeated model loading or old/new asset overlap is required. Launcher resources are static 1024 px layers; build-derived SDFs are not loaded by the clock.

Validate actual meshes, visibility and repeated start/pause/reset on the PICO emulator. Report emulator evidence separately from sustained headset FPS, thermal and comfort measurements. If new lighting, textures or models are added, revise this allocation and validate the combined visible load.

Verification update: unit timing tests and native start/pause/reset/preset checks passed; the real 1 minute countdown was resumed from 45.6 seconds, reached zero, stopped and exposed Restart. Native A11Y runtime audit found zero errors. Five native 2560 × 1440 screenshots and a continuous 52.828544 second H264/AAC operation video were decoded and reviewed at key moments. The optional FPS check skipped; emulator evidence does not establish headset sustained FPS or comfort.
