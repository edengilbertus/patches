// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.soundcloud.core

import app.reseam.patch.ClassTarget
import app.reseam.patch.CompatiblePackage
import app.reseam.patch.FieldTarget
import app.reseam.patch.PatchRuntime
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.ref
import app.reseam.patch.fieldTarget
import app.reseam.patch.invoke
import app.reseam.patch.klass
import app.reseam.patch.method

const val SOUNDCLOUD_PACKAGE = "com.soundcloud.android"

val SOUNDCLOUD: CompatiblePackage = SOUNDCLOUD_PACKAGE(
    "2026.11.20-release",
    "2026.11.02-release",
    "2026.09.23-release",
    "2026.08.26-release",
)

val defaultFeatureOperations = klass("com.soundcloud.android.configuration.features.DefaultFeatureOperations")

private val featureConstructor = klass("com.soundcloud.android.configuration.plans.Feature").method("<init>") {
    params(Type.String, Type.Boolean, Type.List)
}

/** Forces the named SoundCloud feature switches to enabled when parsed into `Feature`. */
fun PatchRuntime.forceFeatureEnabled(vararg names: String) {
    if (names.isEmpty()) return
    featureConstructor.before {
        for (name in names) {
            whenTrue(string(name).callVirtual("java.lang.String", "equals", "(Ljava/lang/Object;)Z", param(0))) {
                param(1).assign(bool(true))
            }
        }
    }
}

/** Resolves a Kotlin `object` singleton static field by type, surviving R8 renames. */
fun ClassTarget.staticSingletonField(debugName: String): FieldTarget = fieldTarget(debugName) {
    classDef.staticFields.single { it.fieldType == descriptor }.ref
}
