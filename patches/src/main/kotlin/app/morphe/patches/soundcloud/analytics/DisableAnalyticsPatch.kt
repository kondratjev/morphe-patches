package app.morphe.patches.soundcloud.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.soundcloud.shared.Constants.COMPATIBILITY_SOUNDCLOUD
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

// Job-queue shutdown control message (0xDEADBEEF): TrackingHandler
// quits its Looper on it. Swallowing it leaks the worker thread.
private const val SHUTDOWN_WHAT = -559038737

@Suppress("unused")
val disableAnalyticsPatch = bytecodePatch(
    name = "Disable analytics",
    description = "Disables SoundCloud's analytics.",
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)

    execute {
        val method = TrackingDispatchFingerprint.method
        if (method.implementation!!.registerCount < 4) {
            throw PatchException("SoundCloud tracking dispatcher has no free registers")
        }
        // Swallow every event except the shutdown control message,
        // which falls through to the original body and quits the Looper.
        method.addInstructionsWithLabels(
            0,
            """
                iget v0, p1, Landroid/os/Message;->what:I
                const v1, $SHUTDOWN_WHAT
                if-eq v0, v1, :morphe_shutdown
                return-void
            """.trimIndent(),
            ExternalLabel("morphe_shutdown", method.getInstruction<Instruction>(0)),
        )
    }
}
