package io.github.wifi_password_manager.workers

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.WorkerParameters
import io.github.wifi_password_manager.domain.repository.WifiRepository
import io.github.wifi_password_manager.manager.PrivilegedManager
import kotlin.coroutines.cancellation.CancellationException
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class RecordLastConnectedWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params), KoinComponent {
    companion object :
        PeriodicWork(
            workerClass = RecordLastConnectedWorker::class,
            workName = "record_last_connected",
            constraints =
                Constraints.Builder().setRequiredNetworkType(NetworkType.UNMETERED).build(),
        ) {
        private const val TAG = "RecordLastConnectedWorker"
    }

    private val privilegedManager by inject<PrivilegedManager>()
    private val wifiRepository by inject<WifiRepository>()

    override suspend fun doWork(): Result {
        return try {
            privilegedManager.refresh()
            wifiRepository.recordCurrentConnection()
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to record last connected network", e)
            Result.failure()
        }
    }
}
