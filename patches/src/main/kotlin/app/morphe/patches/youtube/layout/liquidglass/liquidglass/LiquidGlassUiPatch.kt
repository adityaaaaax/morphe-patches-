/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 */

package app.morphe.patches.youtube.layout.liquidglass

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.youtube.misc.extension.sharedExtensionPatch
import app.morphe.patches.youtube.shared.startVideoInformerPatch

@Suppress("unused")
val liquidGlassUiPatch = bytecodePatch(
    name = "Liquid glass UI",
    description = "Applies liquid glass styling hooks for YouTube UI surfaces."
) {
    dependsOn(
        sharedExtensionPatch,
        startVideoInformerPatch
    )

    compatibleWith("com.google.android.youtube")

    execute { _: BytecodePatchContext ->
        // Add target layout/view or window/surface hook instructions here
        // once matched with repo bytecode helpers.
    }
}
