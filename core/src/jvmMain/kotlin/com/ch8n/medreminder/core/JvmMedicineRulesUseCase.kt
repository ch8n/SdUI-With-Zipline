package com.ch8n.medreminder.core

import app.cash.zipline.loader.ManifestVerifier.Companion.NO_SIGNATURE_CHECKS
import app.cash.zipline.loader.ZiplineLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import java.util.concurrent.Executors

/**
 * JVM / desktop Zipline host: loads guest JS from [manifestUrl] (typically
 * `http://127.0.0.1:8080/manifest.zipline.json` served from `server/build/zipline/Development`).
 */
class JvmMedicineRulesUseCase(
    private val manifestUrl: String,
    override val scope: CoroutineScope,
) : MedicineRulesUseCase {

    private val ziplineExecutorService = Executors.newSingleThreadExecutor { Thread(it, "Zipline") }
    private val ziplineDispatcher = ziplineExecutorService.asCoroutineDispatcher()
    private val okHttpClient = OkHttpClient()

    override val data = MutableStateFlow("Loading dynamic rules…")
    override val doseLabel = MutableStateFlow<DoseLabelFormatter> { name, dosage -> "$name · $dosage" }
    private val adherence = MutableStateFlow(AdherenceCounts(0, 0, 0))

    override fun start() {
        startZipline(
            scope = scope,
            dispatcher = ziplineDispatcher,
            loader = ZiplineLoader(
                dispatcher = ziplineDispatcher,
                manifestVerifier = NO_SIGNATURE_CHECKS,
                httpClient = okHttpClient,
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

    override fun stop() {
        ziplineExecutorService.shutdown()
    }
}
