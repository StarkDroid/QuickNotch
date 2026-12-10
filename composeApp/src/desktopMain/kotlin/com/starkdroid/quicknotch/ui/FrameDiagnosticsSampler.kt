package com.starkdroid.quicknotch.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import com.starkdroid.quicknotch.datasource.FrameDiagnostics
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private const val TailNanos = 900_000_000L
private const val ReportEveryNanos = 5_000_000_000L
private const val PassthroughEveryMs = 15_000L

/**
 * Samples the frame clock while the island is expanded, plus a short tail so
 * the collapse spring is included. The loop only exists when diagnostics are
 * explicitly enabled, so the normal idle overlay never subscribes to the
 * frame clock.
 */
@Composable
internal fun FrameDiagnosticsSampler(active: Boolean) {
    if (!FrameDiagnostics.enabled) return
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(PassthroughEveryMs)
            FrameDiagnostics.logPassthrough()
        }
    }
    var hasBeenActive by remember { mutableStateOf(false) }
    LaunchedEffect(active) {
        if (active) hasBeenActive = true
        if (!hasBeenActive) return@LaunchedEffect
        FrameDiagnostics.beginBurst()
        try {
            val tailUntil = System.nanoTime() + TailNanos
            var nextReport = System.nanoTime() + ReportEveryNanos
            while (isActive && (active || System.nanoTime() < tailUntil)) {
                withFrameNanos { FrameDiagnostics.record(it) }
                val now = System.nanoTime()
                if (now >= nextReport) {
                    FrameDiagnostics.logNow(if (active) "expanded" else "settling")
                    nextReport = now + ReportEveryNanos
                }
            }
        } finally {
            FrameDiagnostics.logNow(if (active) "expanded" else "settling")
        }
    }
}
