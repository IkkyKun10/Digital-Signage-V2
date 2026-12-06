package com.sentuh.dsv2.data.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sentuh.dsv2.data.remote.payload.MediaParamsPayload
import com.sentuh.dsv2.data.utils.Resource
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
import com.sentuh.dsv2.domain.use_case.MediaAnalyticsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

/**
 * @author riezky maisyar
 */


@HiltWorker
class MediaAnalyticsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val useCase: MediaAnalyticsUseCase,
    private val dataStore: DSignageDataStore
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = coroutineScope {
        return@coroutineScope try {
            var result = Result.success()
            Log.d("MediaAnalyticsWorker", "doWork MediaAnalyticsWorker started")
            val hostUrl = dataStore.urlHostSignage.distinctUntilChanged().firstOrNull()
            val token = dataStore.token.distinctUntilChanged().firstOrNull()
            val templateId = dataStore.templateId.distinctUntilChanged().firstOrNull() ?: "0"
            val campaignId = dataStore.campaignId.distinctUntilChanged().firstOrNull() ?: 0

            val medias = getMediaAnalyticsFromLocal()

            val mediaParamsPayload = MediaParamsPayload(
                templateId = templateId.trim().toIntOrNull() ?: 0,
                campaignId = campaignId,
                medias = medias
            )

            if (hostUrl.isNullOrEmpty() || token.isNullOrEmpty()) {
                Log.e("MediaAnalyticsWorker", "Host URL or token is empty")
                result = Result.failure()
                return@coroutineScope result
            }

            val jobWorker = async {
                sendMediaAnalyticsToServer(
                    hostUrl = hostUrl,
                    payload = mediaParamsPayload,
                    token = token,
                ) { result = it }
            }

            jobWorker.await()
            Log.d("MediaAnalyticsWorker", "doWork MediaAnalyticsWorker finished")
            Log.d("MediaAnalyticsWorker", "doWork: MediaAnalyticsWorker result => $result")
            result
        } catch (e: Exception) {
            Log.e("MediaAnalyticsWorker", "Error in doWork: ${e.message}")
            Result.failure()
        }
    }


    private suspend fun getMediaAnalyticsFromLocal() = useCase.getMediaAnalytics().first()

    private suspend fun sendMediaAnalyticsToServer(
        hostUrl: String,
        payload: MediaParamsPayload,
        token: String,
        result: (Result) -> Unit
    ) = withContext(Dispatchers.IO) {
        useCase.sendMediaAnalyticsToServer(
            hostUrl,
            payload,
            token
        ).collectLatest { result ->
            when (result) {
                is Resource.Loading -> {
                    // Handle loading state if needed
                }

                is Resource.Success -> {
                    useCase.deleteAllMediaAnalytics()
                    result(Result.success())
                }

                is Resource.Error -> {
                    // Handle error
                    Log.e(
                        "MediaAnalyticsWorker",
                        "Error sendMediaAnalyticsToServer => message: ${result.message}, errorType: ${result.statusCode}"
                    )
                    result(Result.retry())
                }
            }
        }
    }
}