package app.morphe.patches.fatsecret.premium

import app.morphe.patcher.Fingerprint

/**
 * Matches `w0.h()` — primary isPremium check (synchronized).
 * Returns field `f22899c` (boolean isPremium) from the singleton.
 */
object IsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/fatsecret/android/cores/core_common_utils/abstract_entity/w0;",
    name = "h",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Matches `w0.g()` — returns true when premium status has been loaded.
 */
object IsPremiumLoadedFingerprint : Fingerprint(
    definingClass = "Lcom/fatsecret/android/cores/core_common_utils/abstract_entity/w0;",
    name = "g",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Matches `w0.e()` — returns true when subscription is invalid.
 */
object IsInvalidSubscriptionFingerprint : Fingerprint(
    definingClass = "Lcom/fatsecret/android/cores/core_common_utils/abstract_entity/w0;",
    name = "e",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Matches `InvalidSubscriptionDialog$a.a(i0, to/a)` — shows the
 * "could not verify purchase" dialog. Single show entry reused by
 * the premium features.
 * (Callback arg class: `jn/a` in 11.8.2.1, `ln/a` in 11.10.0.3,
 * `yn/a` in 11.11.0.1, `to/a` in 11.11.1.2 — R8 renamed it again,
 * same show-dialog body.)
 */
object InvalidSubscriptionDialogFingerprint : Fingerprint(
    definingClass = "Lcom/fatsecret/android/dialogs/InvalidSubscriptionDialog\$a;",
    name = "a",
    returnType = "V",
    parameters = listOf("Landroidx/fragment/app/i0;", "Lto/a;"),
)

/**
 * Matches `w0.m(boolean, boolean)` — emits PremiumStatus to StateFlow.
 * Creates new PremiumStatus(isStatusLoaded, isPremium) and sets it
 * on the MutableStateFlow. Forcing both params to true ensures
 * the reactive stream always emits "premium active".
 */
object PremiumStatusEmitterFingerprint : Fingerprint(
    definingClass = "Lcom/fatsecret/android/cores/core_common_utils/abstract_entity/w0;",
    name = "m",
    returnType = "V",
    parameters = listOf("Z", "Z"),
)
