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
  The Windows click-through poll runs at 30 ms but writes the window style only
  when the pointer crosses the island edge.
- Expand + collapse: p50 `6.1 ms`, p95 `6.4 ms`, max `6.7 ms` in steady state.
- The default blur is the captured strip: ~30 fps while enabled, idle otherwise.
- A DWM blur-behind prototype is available behind `-Dquicknotch.dwmBlur=true`.
  It needs the window itself shaped and still looks like legacy glass, not
  Terminal's acrylic.
- Idle process cost with the captured strip idle: ~0.5% of one core on this
  machine.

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
- Windows backdrop blur stays on the captured strip. The DWM blur-behind
  experiment is gated behind `-Dquicknotch.dwmBlur=true`; it shapes the window
  to make DWM blur visible, which is why it is not the default.
- The Settings footer shows the renderer Skiko actually selected instead of a
  hard-coded label.

## Phase 1 — a compositor backdrop, not DWM blur

- DWM blur-behind is legacy: it only blurs behind a shaped window and does not
  match Windows Terminal's acrylic. `SetWindowCompositionAttribute` acrylic is
  worse for this app because it decorates the whole rectangular window and
  ignores the region.
- The real target is a compositor backdrop (DirectComposition or
  Windows.UI.Composition) that can clip an acrylic/backdrop effect to the
  rounded island while keeping the window unshaped and click-through clean.
- Keep the captured strip as the fallback until that backdrop is proven.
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
  poll may read the cursor, but it must write window state only on a crossing.
- Diagnostics stay opt-in and go through `quicknotch.log`.

## Measuring a change

Create an empty `diagnostics` file in `%APPDATA%\QuickNotch` (Windows) or
`~/Library/Application Support/QuickNotch` (macOS), or set
`QUICKNOTCH_DIAGNOSTICS=1`. Expand and collapse the notch, then read
`quicknotch.log`.

Budget for the animation path at 120 Hz: p95 frame time below 8 ms, no hitch
over 25 ms after startup, and zero region/poller work while the island is idle.
