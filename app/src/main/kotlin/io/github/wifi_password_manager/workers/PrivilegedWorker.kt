package io.github.wifi_password_manager.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import io.github.wifi_password_manager.manager.PrivilegedManager
import kotlin.coroutines.cancellation.CancellationException
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

abstract class PrivilegedWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params), KoinComponent {
    companion object {
        const val TAG = "PrivilegedWorker"
        const val KEY_FAILURE_REASON = "failure_reason"
        const val REASON_NO_ACCESS = "no_access"
    }

    private val privilegedManager by inject<PrivilegedManager>()

    protected abstract suspend fun doPrivilegedWork(): Result

    override suspend fun doWork(): Result {
        if (!hasPrivilegedAccess()) {
            Log.i(TAG, "Privileged permission not available, skipping work")
            return noAccess()
        }

        val result =
            try {
                doPrivilegedWork()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error during work execution", e)
                Result.failure()
            }
        return if (hasPrivilegedAccess()) result else noAccess()
    }

    private suspend fun hasPrivilegedAccess(): Boolean {
        privilegedManager.refresh()
        return privilegedManager.currentMode.hasPrivilegedAccess
    }

    private fun noAccess() = Result.failure(workDataOf(KEY_FAILURE_REASON to REASON_NO_ACCESS))
}
