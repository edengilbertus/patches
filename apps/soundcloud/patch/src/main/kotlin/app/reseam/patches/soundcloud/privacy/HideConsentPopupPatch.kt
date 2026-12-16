// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.soundcloud.privacy

import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.replace
import app.reseam.patches.soundcloud.SoundCloudPatchStrings
import app.reseam.patches.soundcloud.core.SOUNDCLOUD
import app.reseam.patches.soundcloud.core.staticSingletonField

val hideConsentPopup = patch(SoundCloudPatchStrings.hideConsentPopup) {
    description(SoundCloudPatchStrings.hideConsentPopupDescription)
    compatibleWith(SOUNDCLOUD)

    execute {
        privacyConsentControllerProvider.replace { returnValue(staticField(noopConsentInstance)) }

        for (path in resources.paths("layout", "fragment_ot_banner").distinct()) {
            files.editXml(path) {
                root["android:layout_width"] = "0dp"
                root["android:layout_height"] = "0dp"
                root["android:visibility"] = "gone"
            }
        }
    }
}

private val noopConsentController =
    klass("com.soundcloud.android.privacy.consent.base.NoopPrivacyConsentController")

private val noopConsentInstance = noopConsentController.staticSingletonField("noopConsentInstance")

private val privacyConsentModuleCompanion =
    klass("com.soundcloud.android.privacy.consent.main.PrivacyConsentControllerModule\$Companion")

private val privacyConsentControllerProvider = method("privacyConsentControllerProvider") {
    inClass(privacyConsentModuleCompanion)
    params("com.soundcloud.android.privacy.legislation.LegislationOperations", "dagger.Lazy")
    returns("com.soundcloud.android.privacy.consent.base.PrivacyConsentController")
}
