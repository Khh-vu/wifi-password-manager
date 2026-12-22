package io.github.wifi_password_manager.workers

import android.content.Context
import androidx.work.WorkerParameters
import io.github.wifi_password_manager.domain.repository.WifiRepository
import org.koin.core.component.inject

class SyncNetworksWorker(appContext: Context, params: WorkerParameters) :
    PrivilegedWorker(appContext, params) {
    companion object : PeriodicWork(SyncNetworksWorker::class, "refresh_networks")

    private val wifiRepository by inject<WifiRepository>()

    override suspend fun doPrivilegedWork(): Result {
        wifiRepository.refresh()
        return Result.success()
    }
}
