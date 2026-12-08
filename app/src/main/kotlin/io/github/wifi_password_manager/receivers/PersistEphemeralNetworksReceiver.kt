package io.github.wifi_password_manager.receivers

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import io.github.wifi_password_manager.BuildConfig
import io.github.wifi_password_manager.domain.repository.SettingRepository
import io.github.wifi_password_manager.workers.PersistEphemeralNetworksWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class PersistEphemeralNetworksReceiver : BroadcastReceiver(), KoinComponent {
    companion object {
        private const val TAG = "PersistEphemeralReceiver"

        const val ACTION_PERSIST_EPHEMERAL_NETWORKS =
            "${BuildConfig.APPLICATION_ID}.PERSIST_EPHEMERAL_NETWORKS"
    }

    private val settingRepository by inject<SettingRepository>()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_PERSIST_EPHEMERAL_NETWORKS) return

        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                check(settingRepository.getCurrentSettings().allowInsecureReceiver) {
                    "Insecure receiver is disabled in settings"
                }
                PersistEphemeralNetworksWorker.run(appContext)
                pendingResult.setResult(Activity.RESULT_OK, null, null)
            } catch (e: Exception) {
                Log.e(TAG, "Persist request failed", e)
                pendingResult.setResult(Activity.RESULT_CANCELED, e.message ?: e.toString(), null)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
