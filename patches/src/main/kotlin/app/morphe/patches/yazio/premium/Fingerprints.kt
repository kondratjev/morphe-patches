package app.morphe.patches.yazio.premium

import app.morphe.patcher.Fingerprint

/**
 * Matches `a5w.h(SubscriptionStatus)` — primary premium check.
 * Returns true for GracePeriod, WillRenew, InTrialPeriod.
 * (Was `vmu.j` in 26.47.2, `hjs.A` in 26.44.2 — R8 renamed
 * the class and method in 26.49.0, same logic.)
 */
object SubscriptionCheckFingerprint : Fingerprint(
    definingClass = "La5w;",
    name = "h",
    returnType = "Z",
    parameters = listOf("Lyazio/subscription/api/SubscriptionStatus;"),
)

/**
 * Matches `a5w.g(SubscriptionStatus)` — lenient premium check.
 * Returns true for WillExpire, GracePeriod, WillRenew, InTrialPeriod.
 * (Was `vmu.g` in 26.47.2, `hjs.q` in 26.44.2 — same logic.)
 */
object SubscriptionCheckLenientFingerprint : Fingerprint(
    definingClass = "La5w;",
    name = "g",
    returnType = "Z",
    parameters = listOf("Lyazio/subscription/api/SubscriptionStatus;"),
)

/**
 * Matches `pgx.v1(uqo)` — returns true when user is NOT premium.
 * Checks (user == null || user.z == null), where z is PremiumType.
 * (Was `wnw.p(n5o)` in 26.47.2; R8 renamed in 26.49.0, same logic.)
 */
object IsNotPremiumFingerprint : Fingerprint(
    definingClass = "Lpgx;",
    name = "v1",
    returnType = "Z",
    parameters = listOf("Luqo;"),
)

/**
 * Matches `rgx.k(uqo)` — returns true when user IS premium.
 * Checks user.z (PremiumType) != null.
 * (Was `ynw.n(n5o)` in 26.47.2; R8 renamed in 26.49.0, same logic.)
 */
object IsPremiumFingerprintA : Fingerprint(
    definingClass = "Lrgx;",
    name = "k",
    returnType = "Z",
    parameters = listOf("Luqo;"),
)

/**
 * Matches `rgx.l(uqo)` — returns true when user IS premium.
 * Checks (user != null ? user.z : null) != null.
 * (Was `ynw.o(n5o)` in 26.47.2; R8 renamed in 26.49.0, same logic.)
 */
object IsPremiumFingerprintB : Fingerprint(
    definingClass = "Lrgx;",
    name = "l",
    returnType = "Z",
    parameters = listOf("Luqo;"),
)

/**
 * Matches `uqo.<init>(Sex, OverallGoal, lfd, lfd, EnergyUnit, WeightUnit,
 * HeightUnit, aje, String, boolean, LoginType, EmailConfirmationStatus,
 * l89, awo, String, f3d, e0f, lae, String, String, e0f, FoodServingUnit,
 * EnergyDistributionPlan, GlucoseUnit, long, PremiumType, String,
 * ActivityDegree, br5, String)` — the user model constructor.
 * Its PremiumType parameter is stored into field `z`; a null value
 * (free account) is what every premium check ultimately reads,
 * including settings presenters that test the field inline instead
 * of calling the helpers above.
 */
object UserConstructorFingerprint : Fingerprint(
    definingClass = "Luqo;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Lyazio/user/api/Sex;",
        "Lyazio/user/api/OverallGoal;",
        "Llfd;",
        "Llfd;",
        "Lyazio/units/api/EnergyUnit;",
        "Lyazio/units/api/WeightUnit;",
        "Lyazio/units/api/HeightUnit;",
        "Laje;",
        "Ljava/lang/String;",
        "Z",
        "Lyazio/tracking/api/event/model/LoginType;",
        "Lyazio/user/api/EmailConfirmationStatus;",
        "Ll89;",
        "Lawo;",
        "Ljava/lang/String;",
        "Lf3d;",
        "Le0f;",
        "Llae;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Le0f;",
        "Lyazio/units/api/FoodServingUnit;",
        "Lyazio/units/api/EnergyDistributionPlan;",
        "Lyazio/units/api/GlucoseUnit;",
        "J",
        "Lyazio/user/api/PremiumType;",
        "Ljava/lang/String;",
        "Lyazio/user/api/ActivityDegree;",
        "Lbr5;",
        "Ljava/lang/String;",
    ),
)
