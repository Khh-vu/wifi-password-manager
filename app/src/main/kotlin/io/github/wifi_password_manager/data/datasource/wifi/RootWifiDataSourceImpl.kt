package io.github.wifi_password_manager.data.datasource.wifi

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiConfigurationHidden
import android.net.wifi.WifiInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ipc.RootService
import dev.rikka.tools.refine.Refine
import io.github.wifi_password_manager.IWifiRootService
import io.github.wifi_password_manager.ipc.WifiConfigurationParcel
import io.github.wifi_password_manager.manager.isSystemApiMismatch
import io.github.wifi_password_manager.services.WiFiRootService
import io.github.wifi_password_manager.utils.awaitAction
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

open class RootWifiDataSourceImpl(context: Context) : WifiDataSource {
    companion object {
        private const val TAG = "RootWifiDataSource"
    }

    private val mutex = Mutex()
    private var cachedService: IWifiRootService? = null
    private val rootServiceIntent by lazy { Intent(context, WiFiRootService::class.java) }

    open fun bind(connection: ServiceConnection, onUnavailable: () -> Unit) {
        Shell.getShell { shell ->
            if (!shell.isRoot) {
                Log.d(TAG, "Root permission not available")
                onUnavailable()
                return@getShell
            }
            RootService.bind(rootServiceIntent, connection)
        }
    }

    open fun unbind(connection: ServiceConnection) {
        RootService.unbind(connection)
    }

    private suspend fun getService(): IWifiRootService? = mutex.withLock {
        cachedService?.let { service ->
            if (service.asBinder().isBinderAlive) {
                return@withLock service
            } else {
                cachedService = null
            }
        }

        suspendCancellableCoroutine<IWifiRootService?> { continuation ->
            val connection =
                object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                        if (binder != null) {
                            val service = IWifiRootService.Stub.asInterface(binder)
                            cachedService = service
                            continuation.resume(service)
                        } else {
                            continuation.resume(null)
                        }
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        cachedService = null
                    }
                }

            bind(connection) { continuation.resume(null) }
            continuation.invokeOnCancellation { unbind(connection) }
        }
    }

    override suspend fun getPrivilegedConfiguredNetworks(): List<WifiConfiguration> {
        val service = getService()
        if (service == null) {
            Log.d(TAG, "Service not available, returning empty list")
            return emptyList()
        }
        val networks =
            try {
                service.privilegedConfiguredNetworks?.networks.orEmpty()
            } finally {
                Binder.flushPendingCommands()
            }
        return networks.map { it.wifiConfiguration }
    }

    override suspend fun forget(netId: Int): Boolean {
        val service = getService()
        if (service == null) {
            Log.d(TAG, "Service not available, cannot forget network")
            return false
        }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            awaitAction { listener -> service.forget(netId, listener) }
        } else {
            service.removeNetwork(netId)
        }
    }

    override suspend fun getConnectionInfo(): WifiInfo? {
        val service = getService()
        if (service == null) {
            Log.d(TAG, "Service not available, cannot get connection info")
            return null
        }
        return service.connectionInfo?.wifiInfo
    }

    override suspend fun persistEphemeralNetworks() {
        val configs = getPrivilegedConfiguredNetworks()
        val ephemeralConfigs = configs.filter {
            Refine.unsafeCast<WifiConfigurationHidden>(it).isEphemeral
        }

        for (config in ephemeralConfigs) {
            val hiddenConfig =
                Refine.unsafeCast<WifiConfigurationHidden>(config).apply {
                    ephemeral = false
                    fromWifiNetworkSuggestion = false
                }
            if (!save(Refine.unsafeCast(hiddenConfig))) {
                Log.w(TAG, "Failed to persist ephemeral network ${hiddenConfig.SSID}")
            }
        }
    }

    override suspend fun disconnect(): Boolean {
        val service = getService()
        if (service == null) {
            Log.d(TAG, "Service not available, cannot disconnect")
            return false
        }
        return service.disconnect()
    }

    override suspend fun connect(config: WifiConfiguration?, netId: Int): Boolean {
        val service = getService()
        if (service == null) {
            Log.d(TAG, "Service not available, cannot connect to network")
            return false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val result = awaitAction { listener ->
                service.connect(
                    config?.let(::WifiConfigurationParcel),
                    netId,
                    listener,
                )
            }
            if (result && config != null) setAutoJoin(service, config)
            return result
        }

        val id =
            when {
                netId != -1 -> netId
                config != null -> service.addOrUpdateNetwork(WifiConfigurationParcel(config))
                else -> -1
            }

        return id != -1 && service.enableNetwork(id, true) && service.reconnect()
    }

    override suspend fun save(config: WifiConfiguration): Boolean {
        val service = getService()
        if (service == null) {
            Log.d(TAG, "Service not available, cannot save network")
            return false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val result = awaitAction { listener ->
                service.save(WifiConfigurationParcel(config), listener)
            }
            if (result) setAutoJoin(service, config)
            return result
        }

        val netId = service.addOrUpdateNetwork(WifiConfigurationParcel(config))
        return netId != -1 && service.enableNetwork(netId, false)
    }

    override suspend fun refreshMacRandomization(netId: Int): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN) return false
        val service = getService()
        if (service == null) {
            Log.d(TAG, "Service not available, cannot refresh mac randomization")
            return false
        }
        service.refreshMacRandomization(netId)
        return true
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private suspend fun setAutoJoin(service: IWifiRootService, config: WifiConfiguration) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return
        try {
            val netId =
                config.networkId.takeIf { it != -1 }
                    ?: getPrivilegedConfiguredNetworks().findSaved(config)?.networkId
            if (netId == null) {
                Log.w(TAG, "${config.SSID} not found, cannot set auto-join")
                return
            }
            service.allowAutojoin(
                netId,
                Refine.unsafeCast<WifiConfigurationHidden>(config).allowAutojoin,
            )
        } catch (e: Exception) {
            if (e is CancellationException || e.isSystemApiMismatch) throw e
            Log.e(TAG, "Failed to set auto-join for ${config.SSID}", e)
        }
    }
}
