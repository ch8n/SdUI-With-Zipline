package com.ch8n.medreminder.core

import app.cash.zipline.loader.DefaultFreshnessCheckerNotFresh
import app.cash.zipline.loader.LoadResult
import app.cash.zipline.loader.ZiplineLoader
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

private const val ApplicationName = "zipline-example"

fun startZipline(
    scope: CoroutineScope,
    dispatcher: CoroutineDispatcher,
    loader: ZiplineLoader,
    manifestUrl: String,
    data: MutableStateFlow<String>,
    doseLabel: MutableStateFlow<DoseLabelFormatter>,
    adherence: MutableStateFlow<AdherenceCounts>,
) {

    scope.launch(dispatcher + SupervisorJob()) {
        // load the manifest
        val loadResultFlow: Flow<LoadResult> = loader.load(
            applicationName = ApplicationName,
            freshnessChecker = DefaultFreshnessCheckerNotFresh,
            manifestUrlFlow = repeatFlow(manifestUrl, 500L),
        )
        var previousJob: Job? = null
        loadResultFlow.collect { result ->
            previousJob?.cancel()
            if (result is LoadResult.Success) {
                val zipline = result.zipline
                // Take the dynamic rules service. The current adherence state is replayed
                // immediately, so a guest refresh changes the tip without a host rebuild.
                val service = zipline.take<MedicineRulesService>("MedicineRulesService")
                doseLabel.value = { medicineName, dosageText ->
                    service.formatDoseLabel(medicineName, dosageText)
                }

                val job = launch {
                    adherence.collect { counts ->
                        data.emit(
                            service.adherenceTip(
                                takenCount = counts.takenCount,
                                pendingCount = counts.pendingCount,
                                skippedCount = counts.skippedCount,
                            )
                        )
                    }
                }

                job.invokeOnCompletion {
                    service.close()
                    zipline.close()
                }

                previousJob = job
            }
        }
    }
}

data class AdherenceCounts(
    val takenCount: Int,
    val pendingCount: Int,
    val skippedCount: Int,
)

/** Poll for code updates by emitting the manifest on an interval. */
private fun <T> repeatFlow(content: T, delayMillis: Long): Flow<T> {
    return flow {
        while (true) {
            emit(content)
            delay(delayMillis)
        }
    }
}
