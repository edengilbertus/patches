// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.soundcloud.ads

import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patches.soundcloud.SoundCloudPatchStrings
import app.reseam.patches.soundcloud.core.SOUNDCLOUD
import app.reseam.patches.soundcloud.core.defaultFeatureOperations
import app.reseam.patches.soundcloud.core.forceFeatureEnabled

val blockAds = patch(SoundCloudPatchStrings.blockAds) {
    description(SoundCloudPatchStrings.blockAdsDescription)
    compatibleWith(SOUNDCLOUD)

    execute {
        forceFeatureEnabled("no_audio_ads")
        shouldRequestAds.alwaysReturn(false)
        monetizableAdGeo.alwaysReturn(false)

        val constructors = adPlacementConfigConstructors.all
        require(constructors.isNotEmpty()) { "AdPlacementConfiguration constructor with boolean enabled flag not found" }
        // Clear only the enabled flag so GAM/Aditude configuration objects remain non-null.
        constructors.forEach { ctor ->
            ctor.before { paramOfType(Type.Boolean).assign(bool(false)) }
        }
    }
}

private val shouldRequestAds = defaultFeatureOperations.method("getShouldRequestAds") {
    returns(Type.Boolean)
}

private val monetizableAdGeo = defaultFeatureOperations.method("isMonetizableAdGeo") {
    returns(Type.Boolean)
}

private val adPlacementConfig = klass("com.soundcloud.android.ads.display.data.config.AdPlacementConfiguration")

private val adPlacementConfigConstructors = adPlacementConfig.methods("adPlacementConfigConstructors") {
    name("<init>")
    hasParam(Type.Boolean)
}
