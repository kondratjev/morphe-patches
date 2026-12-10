package app.morphe.patches.soundcloud.devicelimit

import app.morphe.patcher.Fingerprint

// DeviceManagement

/** Matches `DeviceManagement.isUnauthorized()` — device is past the sign-in limit. */
object IsUnauthorizedFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/foundation/domain/configuration/DeviceManagement;",
    name = "isUnauthorized",
    returnType = "Z",
    parameters = emptyList(),
)

/** Matches `DeviceManagement.isRecoverableBlock()` — past-limit block that can still sign in elsewhere. */
object IsRecoverableBlockFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/foundation/domain/configuration/DeviceManagement;",
    name = "isRecoverableBlock",
    returnType = "Z",
    parameters = emptyList(),
)

/** Matches `DeviceManagement.isUnrecoverableBlock()` — past-limit hard block. */
object IsUnrecoverableBlockFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/foundation/domain/configuration/DeviceManagement;",
    name = "isUnrecoverableBlock",
    returnType = "Z",
    parameters = emptyList(),
)

// Registration

/** Matches `DefaultSignInOperations.b(boolean, Token)` — registers this device via the configuration fetch at sign-in. */
object RegisterDeviceFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/onboarding/auth/DefaultSignInOperations;",
    name = "b",
    returnType = "Lcom/soundcloud/java/optional/Optional;",
    parameters = listOf(
        "Z",
        "Lcom/soundcloud/android/api/oauth/Token;",
    ),
)
