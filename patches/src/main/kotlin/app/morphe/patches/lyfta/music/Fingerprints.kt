package app.morphe.patches.lyfta.music

import app.morphe.patcher.Fingerprint

/**
 * Matches the workout music button handler — picks the
 * stock YouTube Music package when Spotify is not connected, otherwise the
 * Spotify package, then fires `getLaunchIntentForPackage`.
 * (Was `BaseLogWorkoutVM.initListeners$lambda$71` in 1.575;
 * `vg0.L0` in 1.614 after the R8 rename, same logic.)
 */
object MusicIntentFingerprint : Fingerprint(
    strings = listOf(
        "com.google.android.apps.youtube.music",
        "com.spotify.music",
    ),
)
