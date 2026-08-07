package com.ch8n.medreminder.desktop

import com.ch8n.medreminder.core.JvmMedicineRulesUseCase
import com.ch8n.medreminder.core.MedicineRulesUseCase
import kotlinx.coroutines.CoroutineScope

/**
 * Desktop host for dynamic medicine rules via Cash App Zipline.
 *
 * Requires guest artifacts served locally, e.g.:
 * `python3 -m http.server 8080 --directory server/build/zipline/Development`
 */
class DesktopMedicineRulesUseCase(
    scope: CoroutineScope,
    manifestUrl: String = DEFAULT_MANIFEST_URL,
) : MedicineRulesUseCase by JvmMedicineRulesUseCase(
    manifestUrl = manifestUrl,
    scope = scope,
) {
    companion object {
        const val DEFAULT_MANIFEST_URL = "http://127.0.0.1:8080/manifest.zipline.json"
    }
}
