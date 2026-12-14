# Spatial Timer — design and implementation handoff

Revision 4. A simple, pressable spatial timer with a real 3D clock and native 2D controls.

The core task is to start timing, glance at elapsed/remaining time, pause, and reset. A single volumetric window keeps the clock and controls together. No navigation or secondary windows are needed. US release uses English. Stopwatch is the initial mode; 1, 5 and 10 minute countdown presets reset the timer and are disabled while running.

The 900 × 560 × 280 dp volume places a 360 × 360 dp clock at the left and a 380 dp wide content-sized (approximately 420 dp high) control panel at the right. The clock has a thick blue housing, pale dial, twelve raised hour marks, a dark minute hand and a coral second hand. The moving hands are runtime-owned geometry. There is no environment, downloaded model, physics or custom lighting. The controls remain legible beside the clock. The panel is deep blue with white text and a mint primary button; the shared round shapes and blue palette connect the two parts.

The [runnable Preview](preview.html) and [generated region index](preview-regions.json) cover the clock, digital readout, mode selection, primary Start/Pause action and Reset. The SVG clock in Web Preview is an appearance and layout reference; native delivery uses real meshes with depth. Web Preview does not prove native 3D rendering.

Controls: `start` starts or resumes; its label becomes Pause while running and Restart after a completed countdown. `reset` stops and restores zero/selected duration. `stopwatch`, `one`, `five`, `ten` select a mode while stopped. The selected mode has a distinct fill. The status says Ready, Running, Paused or Time is up. Monotonic elapsed time determines the display and hand angle; delayed frames do not drift. Countdown completion stops at zero and emits one brief tone. Saved timer state restores after process restart on the same device boot; a device reboot restores it paused. No account, network or personal data is needed.

Native SpatialUI Button and Text under PicoTheme own the 2D controls. Regular button size is used throughout. The 3D clock exposes a semantic label and current timer value. The window follows standard volumetric movement/resize behavior. Actual runtime screenshots and independent design review are required before calling the design verified.

Launcher artwork is complete: icon_bg.png followed by icon_fg2.png; icon_preview.png shows their composition. The same artwork is converted to the publishing JPG.

Window bounds: default 900 × 560 × 280 dp, fixed content minimum 900 × 560 dp, uniform user resizing and world scale fixed. Content keeps its designed dp size while the system scales the volume; no adaptive navigation layout. Clock diameter 0.32 meters and housing depth 0.055 meters before fitting to its 360 dp view. View-to-entity conversion supplies the physical fit. The controls and clock share one window owner. Clock hands explicitly indicate elapsed time, while countdown digits show remaining time.

Actual model source: `design/clock-model/ClockModel.spatialproject`; prepacked `app/src/main/assets/clock_body.bundle` plus `clock_body.scenes.json` with runtime key `Scenes/Hi`. Appearance/depth evidence will be linked from runtime captures. UI custom named palette: Panel #182E4A, Secondary #29415E, Mint #80E5CA; sRGB values are converted by the SDK for display. Launcher authored in P3, based on R16 viewer and rounded case/inset face cues: `design/assets/app-icon/icon_bg.png` then `icon_fg2.png`; `icon_preview.png` is their inspected composition.

Revision 3 removes the tagline and bottom instruction to keep the timer task concise and leave ample vertical space for native controls. Source and runtime accessibility audits passed. Real runtime pictures confirm the clock silhouette and raised hand separation; see the runtime image links below.

Runtime appearance evidence: [Ready](../.vibelab/asset-preparation/large-final-ready.png), [Running](../.vibelab/asset-preparation/large-final-running.png), [Paused](../.vibelab/asset-preparation/large-final-paused.png), [Countdown](../.vibelab/asset-preparation/large-final-countdown.png). These are local real app captures; final publishing copies live under ignored assets/. The latest Web Preview explicitly gives its 28px title a 36px line height and its 54px readout a 64px line height; the native readout was already complete.

Latest icon review fixes: R16 background axis now slopes towards the lower right, 24 degrees from vertical. The milky opaque face uses P3 dark/main/light anchors with a local upper inset shadow and bright lower edge. Source layers and Android resources have identical decoded pixels; resource encoding is separately inspected. Source color decisions and checked P3 artwork remain in the local icon work report.

Independent design review: ready / pass for Revision 4. The reviewer inspected the four revised Web states, four native front states, [native side view](../.vibelab/asset-preparation/large-final-side.png), original icon layers and current P3 validation. The numeric crop, background gradient direction, milky inset and depth evidence findings are resolved. Video stills support runtime-content correspondence; they are separate from temporal viewing.
