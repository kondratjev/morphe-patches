package app.morphe.patches.soundcloud.analytics

import app.morphe.patcher.Fingerprint

/**
 * Matches `TrackingHandler.a(Message)` — dispatches analytics
 * events to their handlers and handles the worker shutdown
 * control message (`what == -559038737`).
 * (Was `handleMessage(Message)` in 2026.09.09, which only
 * delegated here; the dispatch moved into `a` itself.)
 */
object TrackingDispatchFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/analytics/base/TrackingHandler;",
    name = "a",
    returnType = "V",
    parameters = listOf("Landroid/os/Message;"),
)
