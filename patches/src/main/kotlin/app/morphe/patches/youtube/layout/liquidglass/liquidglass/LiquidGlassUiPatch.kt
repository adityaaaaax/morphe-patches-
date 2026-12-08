/*
 * Copyright Morphe.
 * https://github.com/MorpheApp/morphe-patches
 */

package app.morphe.patches.youtube.layout.liquidglass.liquidglass

import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION =
    "Lapp/morphe/extension/youtube/patches/LiquidGlassPatch;"

private val watchActivityOnCreateFingerprint = fingerprint {
    custom { method, classDef ->
        classDef.type.endsWith("/WatchWhileActivity;") &&
            method.name == "onCreate"
    }
}

@Suppress("unused")
val liquidGlassUiPatch = bytecodePatch(
    name = "Liquid glass UI",
    description = "Liquid glass effect (refraction, blur, squish and stretch) on YouTube buttons.",
) {
    compatibleWith("com.google.android.youtube")
    extendWith("extensions/youtube.mpe")

    execute {
        watchActivityOnCreateFingerprint.method.addInstruction(
            watchActivityOnCreateFingerprint.method.implementation!!.instructions.size - 1,
            "invoke-static { p0 }, $EXTENSION->install(Landroid/app/Activity;)V"
        )
    }
}
