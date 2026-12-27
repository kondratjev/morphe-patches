package app.morphe.patches.hallouminati.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_HALLOUMINATI = Compatibility(
        name = "Hallouminati",
        packageName = "app.hallouminati",
        appIconColor = 0x3B6CE0,
        targets = listOf(
            AppTarget("1.0.4")
        )
    )
}
