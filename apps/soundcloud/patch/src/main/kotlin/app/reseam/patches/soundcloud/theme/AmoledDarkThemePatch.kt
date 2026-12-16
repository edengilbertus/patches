// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.soundcloud.theme

import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patches.soundcloud.SoundCloudPatchStrings
import app.reseam.patches.soundcloud.core.SOUNDCLOUD

private const val PURE_BLACK_HEX = "#FF000000"
private const val PURE_BLACK_REF = "@android:color/black"
private const val PURE_BLACK_ARGB = 0xFF000000.toInt()

private val amoledColorNames = listOf(
    "dark_mode_surface",
    "design_dark_default_color_background",
    "design_dark_default_color_surface",
    "black",
    "dialog_dark",
)

val amoledDarkTheme = patch(SoundCloudPatchStrings.amoledDarkTheme) {
    description(SoundCloudPatchStrings.amoledDarkThemeDescription)
    compatibleWith(SOUNDCLOUD)
    enabledByDefault(false)

    execute {
        var colorsPatched = 0
        for (name in amoledColorNames) {
            if (resources.exists("color", name, "")) {
                resources.addColor(name, PURE_BLACK_HEX)
                colorsPatched++
            }
            if (resources.exists("color", name, "night")) {
                resources.addColor(name, PURE_BLACK_HEX, "night")
                colorsPatched++
            }
        }
        require(colorsPatched > 0) { "No SoundCloud dark theme colors found to override" }

        require(resources.exists("drawable", "bth_footer_shape")) {
            "SoundCloud drawable bth_footer_shape not found"
        }
        for (drawable in listOf("bth_footer_shape", "bth_footer_shape_dark_surfaces")) {
            if (!resources.exists("drawable", drawable)) continue
            for (path in resources.paths("drawable", drawable).distinct()) {
                files.editXml(path) {
                    val shapes = findByTag("shape")
                    require(shapes.isNotEmpty()) { "Drawable $path contains no <shape> element" }
                    for (shape in shapes) {
                        shape.children.filter { it.tag == "gradient" }.forEach { it.remove() }
                        val solid = shape.children.firstOrNull { it.tag == "solid" }
                            ?: createElement("solid").also { shape.appendChild(it) }
                        solid["android:color"] = PURE_BLACK_REF
                    }
                }
            }
        }

        bottomBarConstructor.after {
            thisObject.callVirtual("android.view.View", "setBackgroundColor", "(I)V", int(PURE_BLACK_ARGB))
        }
    }
}

private val bottomBarConstructor =
    klass("com.soundcloud.android.ui.components.navigations.BottomTabBarRestyle").method("<init>") {
        params("android.content.Context", "android.util.AttributeSet", Type.Int)
    }
