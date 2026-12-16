// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.soundcloud.privacy

import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patches.soundcloud.SoundCloudPatchStrings
import app.reseam.patches.soundcloud.core.SOUNDCLOUD

val blockAnalytics = patch(SoundCloudPatchStrings.blockAnalytics) {
    description(SoundCloudPatchStrings.blockAnalyticsDescription)
    compatibleWith(SOUNDCLOUD)

    execute {
        trackingHandleMessage.alwaysReturn()
    }
}

private val trackingHandleMessage = klass("com.soundcloud.android.analytics.base.TrackingHandler").method("handleMessage") {
    params("android.os.Message")
    returns(Type.Void)
}
