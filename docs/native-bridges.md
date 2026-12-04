# Native bridges for the overlay

QuickNotch keeps its UI, state and layout in Compose. The parts that are hard
to make feel native are all at the Windows/macOS shell boundary: per-pixel
transparency, hit-testing, backdrop blur and frame pacing. The plan is to grow
a thin native bridge under those boundaries, not to rewrite the app.

## Baseline (Windows, 4 Dec 2026)

Measured with `-Dquicknotch.diagnostics=true` (or a `diagnostics` file in the
config dir), on the 165 Hz development display:

- Renderer: `DIRECT3D`.
- Idle overlay: `passthrough: 0 applies/0 moves` per 15 s window. The old
  30 ms cursor poll was removed on Windows.
- Expand + collapse: p50 `6.1 ms`, p95 `6.4 ms`, max `9.9 ms`, 4 frames over
  25 ms out of 240.
- The same gesture still drives ~57 `SetWindowRgn` updates, one per layout
  frame of the spring.

Startup adds a one-off p95 of ~28 ms and a ~400 ms first frame; that is
composition/JIT, not the steady-state animation path.

## Phase 0 — this branch

- Opt-in frame diagnostics (p50/p95/max, hitch count, actual renderer).
- Passthrough counters so idle region work is visible.
- Windows passthrough no longer polls at 33 Hz: the window region is applied
  from `update(rect)` only, and the cursor-gated loop stays macOS-only.
- The Settings footer shows the renderer Skiko actually selected instead of a
  hard-coded label.

## Phase 1 — remove the remaining region churn and CPU blur

- Handle `WM_NCHITTEST` in a window-proc subclass and return `HTTRANSPARENT`
  outside the island. The window can stay rectangular; the region no longer
  changes on every spring frame.
- Replace the BitBlt + inpaint + Gaussian path in `WindowsBackdropBlur` with a
  compositor blur (`SetWindowCompositionAttribute` acrylic or a
  DirectComposition effect) behind a capability check. Keep the capture path
  as the fallback for systems where the compositor refuses.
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
  cursor on platforms that clip the window themselves.
- Diagnostics stay opt-in and go through `quicknotch.log`.

## Measuring a change

Create an empty `diagnostics` file in `%APPDATA%\QuickNotch` (Windows) or
`~/Library/Application Support/QuickNotch` (macOS), or set
`QUICKNOTCH_DIAGNOSTICS=1`. Expand and collapse the notch, then read
`quicknotch.log`.

Budget for the animation path at 120 Hz: p95 frame time below 8 ms, no hitch
over 25 ms after startup, and zero region/poller work while the island is idle.
