package app.morphe.patches.yazio.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.yazio.shared.Constants.COMPATIBILITY_YAZIO
import app.morphe.util.returnEarly

private const val PREMIUM_TYPE_CLASS = "Lyazio/user/api/PremiumType;"

// PremiumType is the 26th constructor parameter, after the long (p25-p26).
private const val PREMIUM_TYPE_PARAMETER_REGISTER = 27

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all Yazio Pro features.",
) {
    compatibleWith(COMPATIBILITY_YAZIO)

    execute {
        // Primary subscription check → always true.
        SubscriptionCheckFingerprint.method.returnEarly(true)

        // Lenient subscription check → always true.
        SubscriptionCheckLenientFingerprint.method.returnEarly(true)

        // "is NOT premium" → force false (user IS premium).
        IsNotPremiumFingerprint.method.returnEarly(false)

        // "IS premium" → force true.
        IsPremiumFingerprintA.method.returnEarly(true)

        // "IS premium" → force true.
        IsPremiumFingerprintB.method.returnEarly(true)

        // Some settings presenters skip the helpers and test the user's
        // PremiumType field inline (calorie distribution and weekend
        // calories stay locked behind the Pro marker). Default a null
        // PremiumType to LifeTime in the user constructor so the field
        // itself is never null, whatever path reads it.
        UserConstructorFingerprint.method.addInstructions(
            0,
            """
                if-eqz p$PREMIUM_TYPE_PARAMETER_REGISTER, :premium_type_null
                goto :premium_type_done
                :premium_type_null
                sget-object p$PREMIUM_TYPE_PARAMETER_REGISTER, $PREMIUM_TYPE_CLASS->b:$PREMIUM_TYPE_CLASS
                :premium_type_done
                nop
            """.trimIndent(),
        )
    }
}
