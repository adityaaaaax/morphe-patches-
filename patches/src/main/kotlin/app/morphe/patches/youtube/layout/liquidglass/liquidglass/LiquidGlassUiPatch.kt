/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 */

package app.morphe.patches.youtube.layout.liquidglass

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.misc.extension.sharedExtensionPatch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE

@Suppress("unused")
val liquidGlassUiPatch = patch(
    name = "Liquid glass UI",
    description = "Applies liquid glass styling hooks for YouTube UI surfaces."
) {
    dependsOn(
        sharedExtensionPatch
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        // Add target layout/view or window/surface hook instructions here
        // once matched with repo bytecode helpers.
    }
}
