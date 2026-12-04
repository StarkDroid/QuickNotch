# Native bridges for the overlay

QuickNotch keeps its UI, state and layout in Compose. The parts that are hard
to make feel native are all at the Windows/macOS shell boundary: per-pixel
transparency, hit-testing, backdrop blur and frame pacing. The plan is to grow
a thin native bridge under those boundaries, not to rewrite the app.

## Baseline (Windows, 4 Dec 2026)

Measured with `-Dquicknotch.diagnostics=true` (or a `diagnostics` file in the
config dir), on the 165 Hz development display:

- Renderer: `DIRECT3D`.
- Idle overlay: `passthrough: 0 moves, 0 blur region updates` per 15 s window.
  The old 30 ms cursor poll was removed on Windows.
- Expand + collapse: p50 `6.1 ms`, p95 `6.4 ms`, max `6.7 ms` in steady state.
- The same gesture drives ~36-38 window + DWM blur region updates, one per
  layout frame of the spring. The CPU screen-capture path is idle whenever DWM
  accepts the region.
- Idle process cost with blur active: ~0.5% of one core on this machine.

Startup adds a one-off p95 of ~25-28 ms and a ~450 ms first frame; that is
composition/JIT, not the steady-state animation path.

## Phase 0 — this branch

- Opt-in frame diagnostics (p50/p95/max, hitch count, actual renderer).
- Passthrough counters so idle region work is visible.
- Windows `WM_NCHITTEST` hit-testing: the window stays rectangular and the
  transparent margins report `HTTRANSPARENT`, so the hit-test path no longer
  calls `SetWindowRgn` on every spring frame. The old region path remains as a
  fallback if the window-proc hook cannot be installed.
- Windows backdrop blur now uses `DwmEnableBlurBehindWindow` with a rounded
  blur region, padded by 3 dp for the progress ring. DWM only visibly blurs
  behind a shaped window, so the same region is applied to the window itself;
  the `WM_NCHITTEST` hook covers blur-off mode where no window region is used.
  The BitBlt + inpaint + Gaussian capture remains the fallback when DWM refuses
  the region.
- The Settings footer shows the renderer Skiko actually selected instead of a
  hard-coded label.

## Phase 1 — coalesce the blur region and verify older Windows

- The DWM window + blur region still updates per animation frame. Measure a
  coalesced update (for example, 30-60 Hz) against the current one; keep the
  current path if the hit is invisible.
- Verify `DwmEnableBlurBehindWindow` on the oldest supported Windows builds and
  keep the capture fallback green where the region is ignored.
- If DWM blur proves too legacy, move the same rounded region to a
  DirectComposition backdrop effect. Avoid `SetWindowCompositionAttribute`
  acrylic: it decorates the whole rectangular window and ignores the region.
- macOS stays on the helper panel until the same effects are available through
  `NSVisualEffectView` / Metal.

## Phase 2 — glass and 120 Hz

- Feed a live backdrop texture into a Skia runtime shader for refraction,
  displacement and edge highlights. Keep the shader island-sized; never blur
  or shade the full window.
- One motion clock with spring handoff, interruption and reduced-motion
  support.
- Raise the decorative-animation budget above 60 fps only when the display and
  power state can afford it; springs already run at display rate.

## Invariants

- Compose owns state, layout, text and accessibility.
- Every native call fails soft: a missing HWND, bridge or capability reverts to
  the painted surface, never a crash.
- No new required runtime dependency; JNA and the existing bridges are enough
  for phase 1.
- The idle overlay must not subscribe to the frame clock and must not poll the
  cursor on Windows, where `WM_NCHITTEST` answers hit-testing.
- Diagnostics stay opt-in and go through `quicknotch.log`.

## Measuring a change

Create an empty `diagnostics` file in `%APPDATA%\QuickNotch` (Windows) or
`~/Library/Application Support/QuickNotch` (macOS), or set
`QUICKNOTCH_DIAGNOSTICS=1`. Expand and collapse the notch, then read
`quicknotch.log`.

Budget for the animation path at 120 Hz: p95 frame time below 8 ms, no hitch
over 25 ms after startup, and zero region/poller work while the island is idle.
