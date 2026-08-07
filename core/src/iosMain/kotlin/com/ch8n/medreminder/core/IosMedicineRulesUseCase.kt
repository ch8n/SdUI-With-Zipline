package com.ch8n.medreminder.core

import app.cash.zipline.loader.ManifestVerifier.Companion.NO_SIGNATURE_CHECKS
import app.cash.zipline.loader.ZiplineLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import platform.Foundation.NSURLSession

class IosMedicineRulesUseCase(
    private val manifestUrl: String,
    override val scope: CoroutineScope
) : MedicineRulesUseCase {

    private val ziplineDispatcher = Dispatchers.Main
    private val urlSession = NSURLSession.sharedSession

    override val data = MutableStateFlow("Add a medicine to start your routine.")
    override val doseLabel = MutableStateFlow<DoseLabelFormatter> { name, dosage -> "$name · $dosage" }
    private val adherence = MutableStateFlow(AdherenceCounts(0, 0, 0))

    override fun start() {
        startZipline(
            scope = scope,
            dispatcher = ziplineDispatcher,
            loader = ZiplineLoader(
                dispatcher = ziplineDispatcher,
                manifestVerifier = NO_SIGNATURE_CHECKS,
                urlSession = urlSession,
            ),
            manifestUrl = manifestUrl,
            data = data,
            doseLabel = doseLabel,
            adherence = adherence,
        )
    }

    override fun updateAdherence(takenCount: Int, pendingCount: Int, skippedCount: Int) {
        adherence.value = AdherenceCounts(takenCount, pendingCount, skippedCount)
    }

    override fun stop() {}
}
