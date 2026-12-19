package app.morphe.patches.yazio.premium

import app.morphe.patcher.Fingerprint

/**
 * Matches `sdw.i(SubscriptionStatus)` — primary premium check.
 * Returns true for GracePeriod, WillRenew, InTrialPeriod.
 * (Was `a5w.h` in 26.49.0, `vmu.j` in 26.47.2, `hjs.A` in 26.44.2 —
 * R8 renamed the class and swapped methods in 26.50.4, same logic.)
 */
object SubscriptionCheckFingerprint : Fingerprint(
    definingClass = "Lsdw;",
    name = "i",
    returnType = "Z",
    parameters = listOf("Lyazio/subscription/api/SubscriptionStatus;"),
)

/**
 * Matches `sdw.h(SubscriptionStatus)` — lenient premium check.
 * Returns true for WillExpire, GracePeriod, WillRenew, InTrialPeriod.
 * (Was `a5w.g` in 26.49.0, `vmu.g` in 26.47.2, `hjs.q` in 26.44.2 — same logic.)
 */
object SubscriptionCheckLenientFingerprint : Fingerprint(
    definingClass = "Lsdw;",
    name = "h",
    returnType = "Z",
    parameters = listOf("Lyazio/subscription/api/SubscriptionStatus;"),
)

/**
 * Matches `dmx.n(kvo)` — returns true when user is NOT premium.
 * Checks (user == null || user.z == null), where z is PremiumType.
 * (Was `pgx.v1(uqo)` in 26.49.0, `wnw.p(n5o)` in 26.47.2 — R8 renamed
 * in 26.50.4, same logic.)
 */
object IsNotPremiumFingerprint : Fingerprint(
    definingClass = "Ldmx;",
    name = "n",
    returnType = "Z",
    parameters = listOf("Lkvo;"),
)

/**
 * Matches `fmx.i(kvo)` — returns true when user IS premium.
 * Checks user.z (PremiumType) != null.
 * (Was `rgx.k(uqo)` in 26.49.0, `ynw.n(n5o)` in 26.47.2 — R8 renamed
 * in 26.50.4, same logic.)
 */
object IsPremiumFingerprintA : Fingerprint(
    definingClass = "Lfmx;",
    name = "i",
    returnType = "Z",
    parameters = listOf("Lkvo;"),
)

/**
 * Matches `fmx.j(kvo)` — returns true when user IS premium.
 * Checks (user != null ? user.z : null) != null.
 * (Was `rgx.l(uqo)` in 26.49.0, `ynw.o(n5o)` in 26.47.2 — R8 renamed
 * in 26.50.4, same logic.)
 */
object IsPremiumFingerprintB : Fingerprint(
    definingClass = "Lfmx;",
    name = "j",
    returnType = "Z",
    parameters = listOf("Lkvo;"),
)

/**
 * Matches `kvo.<init>(Sex, OverallGoal, sfd, sfd, EnergyUnit, WeightUnit,
 * HeightUnit, lje, String, boolean, LoginType, EmailConfirmationStatus,
 * h99, h0p, String, l3d, t1f, tae, String, String, t1f, FoodServingUnit,
 * EnergyDistributionPlan, GlucoseUnit, long, PremiumType, String,
 * ActivityDegree, mq5, String)` — the user model constructor.
 * Its PremiumType parameter is stored into field `z`; a null value
 * (free account) is what every premium check ultimately reads,
 * including settings presenters that test the field inline instead
 * of calling the helpers above.
 * (Was `uqo.<init>(...)` in 26.49.0 — R8 renamed the model in 26.50.4.)
 */
object UserConstructorFingerprint : Fingerprint(
    definingClass = "Lkvo;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Lyazio/user/api/Sex;",
        "Lyazio/user/api/OverallGoal;",
        "Lsfd;",
        "Lsfd;",
        "Lyazio/units/api/EnergyUnit;",
        "Lyazio/units/api/WeightUnit;",
        "Lyazio/units/api/HeightUnit;",
        "Llje;",
        "Ljava/lang/String;",
        "Z",
        "Lyazio/tracking/api/event/model/LoginType;",
        "Lyazio/user/api/EmailConfirmationStatus;",
        "Lh99;",
        "Lh0p;",
        "Ljava/lang/String;",
        "Ll3d;",
        "Lt1f;",
        "Ltae;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lt1f;",
        "Lyazio/units/api/FoodServingUnit;",
        "Lyazio/units/api/EnergyDistributionPlan;",
        "Lyazio/units/api/GlucoseUnit;",
        "J",
        "Lyazio/user/api/PremiumType;",
        "Ljava/lang/String;",
        "Lyazio/user/api/ActivityDegree;",
        "Lmq5;",
        "Ljava/lang/String;",
    ),
)
