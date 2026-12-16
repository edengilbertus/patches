// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.soundcloud.premium

import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.enumConstant
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.replace
import app.reseam.patches.soundcloud.SoundCloudPatchStrings
import app.reseam.patches.soundcloud.core.SOUNDCLOUD
import app.reseam.patches.soundcloud.core.defaultFeatureOperations
import app.reseam.patches.soundcloud.core.forceFeatureEnabled

val enableGoControls = patch(SoundCloudPatchStrings.enableGoControls) {
    description(SoundCloudPatchStrings.enableGoControlsDescription)
    compatibleWith(SOUNDCLOUD)
    enabledByDefault(false)

    execute {
        forceFeatureEnabled("offline_sync", "hq_audio")

        userConsumerPlanConstructor.before {
            param(0).assign(string("high_tier"))
            param(4).assign(string("go-plus"))
            param(5).assign(string("SoundCloud Go"))
        }

        currentTier.replace { returnValue(staticField(tierHigh)) }
        currentConsumerPlan.replace { returnValue(staticField(consumerPlanGoPlus)) }
        pendingPlanDowngrade.replace { returnValue(staticField(tierHigh)) }
    }
}

private const val TIER_TYPE = "com.soundcloud.android.configuration.plans.Tier"
private const val CONSUMER_PLAN_TYPE = "com.soundcloud.android.configuration.plans.ConsumerPlan"

private val tierClass = klass(TIER_TYPE)
private val tierHigh = tierClass.enumConstant("HIGH")

private val consumerPlanClass = klass(CONSUMER_PLAN_TYPE)
private val consumerPlanGoPlus = consumerPlanClass.enumConstant("GO_PLUS")

private val userConsumerPlanConstructor =
    klass("com.soundcloud.android.configuration.plans.UserConsumerPlan").method("<init>") {
        params(Type.String, Type.Boolean, Type.String, "java.util.List", Type.String, Type.String)
    }

private val currentTier = defaultFeatureOperations.method("getCurrentTier") {
    returns(TIER_TYPE)
}

private val currentConsumerPlan = defaultFeatureOperations.method("getCurrentConsumerPlan") {
    returns(CONSUMER_PLAN_TYPE)
}

private val configurationSettingsStorage =
    klass("com.soundcloud.android.configuration.data.ConfigurationSettingsStorage")

private val pendingPlanDowngrade = method("pendingPlanDowngrade") {
    inClass(configurationSettingsStorage)
    strings("pending_plan_downgrade")
    returns(TIER_TYPE)
}
