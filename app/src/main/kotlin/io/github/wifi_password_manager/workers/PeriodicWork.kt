package io.github.wifi_password_manager.workers

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import kotlin.reflect.KClass

abstract class PeriodicWork(
    private val workerClass: KClass<out ListenableWorker>,
    val workName: String,
    private val constraints: Constraints = Constraints.NONE,
) {
    fun schedule(context: Context) {
        val workRequest =
            PeriodicWorkRequest.Builder(
                    workerClass = workerClass,
                    repeatInterval = PeriodicWorkRequest.MIN_PERIODIC_INTERVAL_MILLIS,
                    repeatIntervalTimeUnit = TimeUnit.MILLISECONDS,
                )
                .setConstraints(constraints)
                .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                uniqueWorkName = workName,
                existingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.KEEP,
                request = workRequest,
            )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(uniqueWorkName = workName)
    }
}
