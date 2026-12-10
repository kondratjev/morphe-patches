package app.morphe.patches.soundcloud.devicelimit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.soundcloud.shared.Constants.COMPATIBILITY_SOUNDCLOUD

@Suppress("unused")
val ignoreDeviceLimitPatch = bytecodePatch(
    name = "Ignore device limit",
    description = "Skips the device registration handshake at sign-in and ignores the " +
        "past-limit state, so signing in on a new device is not refused and an " +
        "existing session is not revoked on configuration refresh. This install " +
        "stays unregistered in SoundCloud's device list.",
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)

    execute {
        // Both refusal paths read the state only through these predicates:
        // registration refuses the sign-in, refresh logs the device out.
        listOf(
            IsUnauthorizedFingerprint,
            IsRecoverableBlockFingerprint,
            IsUnrecoverableBlockFingerprint,
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        }

        // The registration request itself can be refused for a device past
        // the limit. Skip it: sign-in proceeds unregistered, and the
        // startup configuration fetch (failures are only reported)
        // takes over as on a fresh session.
        RegisterDeviceFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/soundcloud/java/optional/Optional;->a()Lcom/soundcloud/java/optional/Optional;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
    }
}
