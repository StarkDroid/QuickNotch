# Native bridges for the overlay

QuickNotch keeps its UI, state and layout in Compose. The parts that are hard
to make feel native are all at the Windows/macOS shell boundary: per-pixel
transparency, hit-testing, backdrop blur and frame pacing. The plan is to grow
a thin native bridge under those boundaries, not to rewrite the app.

## Baseline (Windows, 5 Dec 2026)

Measured with `-Dquicknotch.diagnostics=true` (or a `diagnostics` file in the
config dir), on the 165 Hz development display:

- Renderer: `DIRECT3D`.
- Idle overlay: `passthrough: 0 moves, 0 blur region updates` per 15 s window.
  The Windows click-through poll runs at 30 ms but writes the window style only
  when the pointer crosses the island edge.
- Expand + collapse: p50 `6.1 ms`, p95 `6.9 ms`, max `12.7 ms` in steady state.
  The helper moves its window and updates its blur region on the spring's
  layout frames (43 region updates for one collapse).
- The default blur is a native helper window. The capture thread is idle
  while it is active.
- The captured strip remains the fallback when the helper is unavailable.
- Idle process cost after the 2.2.0 merge: ~3.4% of one core with a solid
  surface; the native helper adds ~0.8%. The captured strip ran a 30 fps
  BitBlt + Gaussian while blur was on.

Startup adds a one-off p95 of ~25-28 ms and a ~450 ms first frame; that is
composition/JIT, not the steady-state animation path.

## Phase 0 — this branch

- Opt-in frame diagnostics (p50/p95/max, hitch count, actual renderer).
- Passthrough counters so idle region work is visible.
- Windows click-through is a cursor gate over `WS_EX_TRANSPARENT` on the
  layered window: clicks pass to any app underneath while the pointer is off
  the island. The earlier `WM_NCHITTEST`/`HTTRANSPARENT` route was removed —
  Windows only forwards that result to windows in the owning thread, so the
  overlay's margin swallowed clicks meant for other processes.
- Windows backdrop blur is a dedicated helper popup inserted directly under the
  overlay. It is a plain non-layered window, so a native accent can paint on it,
  and its rounded window region also clips that accent. The Compose window
  stays unshaped, so its content and progress ring are never clipped. The
  overlay paints only the scrim and content above the helper.
- The overlay carries `WS_EX_TOOLWINDOW` (no taskbar/Alt+Tab entry) and
  `WS_EX_NOACTIVATE`, re-checked on the click-through poll because AWT clears
  the bit after the frame is shown. The bit does not stop a click from
  activating the overlay — AWT answers `WM_MOUSEACTIVATE` with `MA_ACTIVATE`,
  and the notch keeps keyboard input for its text fields; blocking that was
  tried and dropped.
- The Settings footer shows the renderer Skiko actually selected instead of a
  hard-coded label.

## Phase 1 — clipping the backdrop

Tested on Windows 11 26H2 (build 26300) with a high-contrast backdrop:

- `DwmEnableBlurBehindWindow` returns success but paints nothing on this
  build: a 1 px line behind the helper stayed razor sharp, with or without a
  window region. The Phase 0 DWM helper never actually blurred.
- `SetWindowCompositionAttribute` acrylic does blur the windows behind the
  helper. On a non-layered window the accent is clipped by `SetWindowRgn`, so
  the helper's rounded region is also the blur's silhouette. An earlier note
  claimed the region could not clip acrylic; that held for a layered window
  and is wrong for this helper.
- `DWMWA_SYSTEMBACKDROP_TYPE` (Mica/acrylic) is rectangular too, and on this
  build it sampled the wallpaper rather than the windows behind the overlay.
- The helper now runs acrylic with a 1/255-alpha tint, so the Compose scrim
  controls the surface colour. Idle cost is indistinguishable from a solid
  surface in the same session (both ~8.5% of one core on the dev box, whose
  probe PowerShells dominate that number); the helper itself adds no
  measurable idle CPU.
- Remaining work: verify the helper on Windows 10 and older Windows 11 builds,
  and decide whether the legacy-glass look needs a DirectComposition/Win2D
  backdrop for true acrylic noise. Keep the captured strip as the fallback.
- Verify the hit-test bridge on the oldest supported Windows builds.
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
- The idle overlay must not subscribe to the frame clock. The click-through
  poll may read the cursor and ex-style, but it must write only when the
  crossing state or a missing style bit actually changes.
- Diagnostics stay opt-in and go through `quicknotch.log`.

## Measuring a change

Create an empty `diagnostics` file in `%APPDATA%\QuickNotch` (Windows) or
`~/Library/Application Support/QuickNotch` (macOS), or set
`QUICKNOTCH_DIAGNOSTICS=1`. Expand and collapse the notch, then read
`quicknotch.log`.

Budget for the animation path at 120 Hz: p95 frame time below 8 ms, no hitch
over 25 ms after startup, and zero region/poller work while the island is idle.
