package app.morphe.patches.lyfta.premium

import app.morphe.patcher.Fingerprint

/**
 * Matches `Utils.getSubscriptionType()` — returns the current subscription tier.
 * Present in Lyfta 1.575 (old UI). Forcing "premium" unlocks premium features.
 */
object GetSubscriptionTypeFingerprint : Fingerprint(
    definingClass = "Lcom/lyfta/util/helpers/Utils;",
    name = "getSubscriptionType"
)

/**
 * Matches `Utils.isPremiumUser()` — central premium gate up to 1.600.
 * Returns true when the local access state equals "premium".
 * (R8 inlined the gate in 1.612 — there the tier force below covers
 * every inline `== "premium"` reader instead.)
 */
object IsPremiumUserFingerprint : Fingerprint(
    definingClass = "Lcom/lyfta/util/helpers/Utils;",
    name = "isPremiumUser",
    returnType = "Z",
    parameters = listOf(),
)

/**
 * Matches `uzc.s0()` in Lyfta 1.621 — returns the "SUBSCRIPTION"
 * session value (`r46.g(o3b.Companion, "SUBSCRIPTION", null)`).
 * Forcing "premium" covers every reader comparing the tier string
 * against `zg2.SUBSCRIPTION_PREMIUM` ("premium" — premium button
 * label, profile sync, inline gates; R8 inlined the old `isPremiumUser`
 * gate in 1.612).
 * (Was `zob.r0` in 1.612; `ysb.r0` in 1.614; `uzc.s0` in 1.621, same logic.)
 */
object LocalAccessStateFingerprint : Fingerprint(
    definingClass = "Luzc;",
    name = "s0",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)
