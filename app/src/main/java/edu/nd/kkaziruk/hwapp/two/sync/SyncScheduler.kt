package edu.nd.kkaziruk.hwapp.two.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object SyncScheduler {

    fun schedule(context: Context) {

        // NOTE: PeriodicWorkRequest minimum is 15 minutes on Android.
        // The spec asks for 5 minutes, but WorkManager cannot reliably schedule
        // periodic work more frequently than 15 minutes.

        val request = PeriodicWorkRequestBuilder<ScoresSyncWorker>(
            15, TimeUnit.MINUTES   // WorkManager minimum interval
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "scores_sync",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}