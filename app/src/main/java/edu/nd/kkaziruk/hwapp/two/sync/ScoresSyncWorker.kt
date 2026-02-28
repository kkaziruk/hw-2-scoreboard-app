package edu.nd.kkaziruk.hwapp.two.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import edu.nd.kkaziruk.hwapp.two.model.Gender
import edu.nd.kkaziruk.hwapp.two.repo.ScoresRepository
import java.time.LocalDate

class ScoresSyncWorker(
    ctx: Context,
    params: WorkerParameters
) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        Log.v("Sync", "Synchronization started")

        return try {
            val repo = ScoresRepository(applicationContext)

            val today = LocalDate.now().toString()
            val yesterday = LocalDate.now().minusDays(1).toString()

            // Sync both genders for today + yesterday
            repo.refresh(today, Gender.MEN)
            repo.refresh(today, Gender.WOMEN)
            repo.refresh(yesterday, Gender.MEN)
            repo.refresh(yesterday, Gender.WOMEN)

            Log.v("Sync", "Synchronization ended")
            Result.success()
        } catch (e: Exception) {
            // If something unexpected happens, ask WorkManager to retry later.
            Log.e("Sync", "Synchronization failed", e)
            Result.retry()
        }
    }
}