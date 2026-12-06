package com.sentuh.dsv2

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.BackoffPolicy
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.sentuh.dsv2.data.worker.MediaAnalyticsWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

@HiltAndroidApp
class DSignageApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        initializeWorker()
    }

    private fun initializeWorker() {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicMediaAnalyticsWorker = PeriodicWorkRequestBuilder<MediaAnalyticsWorker>(
            repeatInterval = 2,
            repeatIntervalTimeUnit = TimeUnit.HOURS,
            flexTimeInterval = 5,
            flexTimeIntervalUnit = TimeUnit.MINUTES
        ).setBackoffCriteria(
            backoffPolicy = BackoffPolicy.EXPONENTIAL,
            backoffDelay = 20,
            timeUnit = TimeUnit.SECONDS
        ).setConstraints(constraints)
            .addTag("MediaAnalyticsWorker")
            .build()

        WorkManager.getInstance(this@DSignageApp).enqueueUniquePeriodicWork(
            "MediaAnalyticsWorker",
            ExistingPeriodicWorkPolicy.KEEP,
            periodicMediaAnalyticsWorker
        ).also {
            WorkManager.getInstance(this).getWorkInfoByIdLiveData(periodicMediaAnalyticsWorker.id)
                .observeForever { workInfo ->
                    if (workInfo != null && workInfo.state.isFinished) {
                        // Handle the completion of the worker if needed
                        Log.i("MediaAnalyticsWorker", "Worker isFinished: ${workInfo.state.isFinished}")
                    }

                    Log.i("MediaAnalyticsWorker", "Work Info: ${workInfo?.state}, ID: ${workInfo?.id}")
                    Log.i("MediaAnalyticsWorker", "Work Info: ${workInfo?.periodicityInfo}, Tag: ${workInfo?.tags}")
                }
        }
    }
}