// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.soundcloud.premium

import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patch.replace
import app.reseam.patches.soundcloud.SoundCloudPatchStrings
import app.reseam.patches.soundcloud.core.SOUNDCLOUD
import app.reseam.patches.soundcloud.core.staticSingletonField

val hideGoUpsells = patch(SoundCloudPatchStrings.hideGoUpsells) {
    description(SoundCloudPatchStrings.hideGoUpsellsDescription)
    compatibleWith(SOUNDCLOUD)

    execute {
        mapToPlan.replace { returnValue(staticField(upsellTypeNoneInstance)) }

        val offboarding = offboardingTransitions.all
        require(offboarding.isNotEmpty()) { "SoundCloud offboarding transition handler not found" }
        offboarding.forEach { it.alwaysReturn() }

        val onboarding = onboardingTransitions.all
        require(onboarding.isNotEmpty()) { "SoundCloud onboarding transition handler not found" }
        onboarding.forEach { it.alwaysReturn() }
    }
}

private val upsellTypeNone = klass("com.soundcloud.android.upsell.UpsellType\$None")

private val upsellTypeNoneInstance = upsellTypeNone.staticSingletonField("upsellTypeNoneInstance")

private val mapToPlan = klass("com.soundcloud.android.upsell.UpsellVisibilityController").method("mapToPlan")

private val configUpdatesObserver =
    klass("com.soundcloud.android.configuration.DefaultConfigurationUpdatesLifecycleObserver")

private const val FAN_PLAN = "com.soundcloud.android.payments.plantransitions.pub.PlanInTransition\$Fan"
private const val TRANSITION_OFFBOARDING =
    "com.soundcloud.android.payments.plantransitions.pub.TransitionType\$Offboarding"
private const val TRANSITION_ONBOARDING =
    "com.soundcloud.android.payments.plantransitions.pub.TransitionType\$Onboarding"

private val offboardingTransitions = configUpdatesObserver.methods("offboardingTransitions") {
    returns(Type.Void)
    hasParam(FAN_PLAN)
    hasParam(TRANSITION_OFFBOARDING)
}

private val onboardingTransitions = configUpdatesObserver.methods("onboardingTransitions") {
    returns(Type.Void)
    hasParam(FAN_PLAN)
    hasParam(TRANSITION_ONBOARDING)
}
