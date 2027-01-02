package io.github.wifi_password_manager.data.datasource.wifi

import android.annotation.SuppressLint
import android.content.AttributionSource
import android.content.AttributionSourceHidden
import android.content.Context
import android.net.wifi.IActionListener
import android.net.wifi.IWifiManager
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiConfigurationHidden
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Binder
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.util.Log
import androidx.annotation.RequiresApi
import dev.rikka.tools.refine.Refine
import io.github.wifi_password_manager.manager.isSystemApiMismatch
import io.github.wifi_password_manager.utils.WifiManagerHelper
import io.github.wifi_password_manager.utils.awaitAction
import io.github.wifi_password_manager.utils.hasShizukuPermission
import kotlin.coroutines.cancellation.CancellationException
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.SystemServiceHelper

class ShizukuWifiDataSourceImpl(private val context: Context) : WifiDataSource {
    companion object {
        private const val TAG = "ShizukuWifiDataSource"
    }

    private val wifiManager: IWifiManager by lazy {
        SystemServiceHelper.getSystemService(Context.WIFI_SERVICE)
            .let(::ShizukuBinderWrapper)
            .let(IWifiManager.Stub::asInterface)
    }

    private val user: String
        get() =
            when (val uid = Shizuku.getUid()) {
                Process.ROOT_UID -> "root"
                Process.SYSTEM_UID -> "android"
                Process.SHELL_UID -> "shell"
                else -> throw IllegalArgumentException("Unknown Shizuku user $uid")
            }

    private val callingPackage: String
        get() = if (Shizuku.getUid() == Process.SYSTEM_UID) "android" else "com.android.shell"

    private val attributionSource: AttributionSource?
        get() =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Refine.unsafeCast(
                    AttributionSourceHidden(
                        Shizuku.getUid(),
                        callingPackage,
                        callingPackage,
                        null,
                        null,
                    ),
                )
            } else {
                null
            }

    override suspend fun getPrivilegedConfiguredNetworks(): List<WifiConfiguration> {
        if (!context.hasShizukuPermission) {
            Log.d(TAG, "Shizuku permission not available, returning empty list")
            return emptyList()
        }

        val extras =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Bundle().apply {
                    putParcelable("EXTRA_PARAM_KEY_ATTRIBUTION_SOURCE", attributionSource)
                }
            } else {
                null
            }

        return WifiManagerHelper.getWifiConfigurations(
            wifiManager = wifiManager,
            packageName = user,
            featureId = callingPackage,
            extras = extras,
        )
    }

    override suspend fun forget(netId: Int): Boolean {
        if (!context.hasShizukuPermission) {
            Log.d(TAG, "Shizuku permission not available, cannot forget network")
            return false
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            awaitAction { listener ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    wifiManager.forget(netId, listener)
                } else {
                    wifiManager.forget(netId, Binder(), listener, listener.hashCode())
                }
            }
        } else {
            wifiManager.removeNetwork(netId, user)
        }
    }

    override suspend fun getConnectionInfo(): WifiInfo? {
        if (!context.hasShizukuPermission) {
            Log.d(TAG, "Shizuku permission not available, returning null")
            return null
        }
        if (wifiManager.wifiEnabledState != WifiManager.WIFI_STATE_ENABLED) return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            wifiManager.getConnectionInfo(callingPackage, null)
        } else {
            wifiManager.getConnectionInfo(callingPackage)
        }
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
        if (!context.hasShizukuPermission) {
            Log.d(TAG, "Shizuku permission not available, cannot disconnect")
            return false
        }
        return wifiManager.disconnect(callingPackage)
    }

    override suspend fun connect(config: WifiConfiguration?, netId: Int): Boolean {
        if (!context.hasShizukuPermission) {
            Log.d(TAG, "Shizuku permission not available, cannot connect to network")
            return false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val result = awaitAction { listener ->
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM -> {
                        connectWithExtras(config, netId, listener)
                    }

                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                        try {
                            wifiManager.connect(config, netId, listener, callingPackage)
                        } catch (_: NoSuchMethodError) {
                            connectWithExtras(config, netId, listener)
                        }
                    }

                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                        wifiManager.connect(config, netId, listener)
                    }

                    else -> {
                        wifiManager.connect(config, netId, Binder(), listener, listener.hashCode())
                    }
                }
            }
            if (result && config != null) setAutoJoin(config)
            return result
        }

        val id =
            when {
                netId != -1 -> netId
                config != null -> wifiManager.addOrUpdateNetwork(config, user)
                else -> -1
            }

        return id != -1 &&
            wifiManager.enableNetwork(
                id,
                true,
                user,
            ) &&
            wifiManager.reconnect(user)
    }

    @SuppressLint("NewApi")
    private fun connectWithExtras(
        config: WifiConfiguration?,
        netId: Int,
        listener: IActionListener,
    ) {
        wifiManager.connect(
            config,
            netId,
            listener,
            callingPackage,
            Bundle().apply {
                putParcelable("EXTRA_PARAM_KEY_ATTRIBUTION_SOURCE", attributionSource)
            },
        )
    }

    override suspend fun save(config: WifiConfiguration): Boolean {
        if (!context.hasShizukuPermission) {
            Log.d(TAG, "Shizuku permission not available, cannot save network")
            return false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val result = awaitAction { listener ->
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                        wifiManager.save(config, listener, callingPackage)
                    }

                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                        wifiManager.save(config, listener)
                    }

                    else -> {
                        wifiManager.save(config, Binder(), listener, listener.hashCode())
                    }
                }
            }
            if (result) setAutoJoin(config)
            return result
        }

        val netId = wifiManager.addOrUpdateNetwork(config, user)
        return netId != -1 && wifiManager.enableNetwork(netId, false, user)
    }

    override suspend fun refreshMacRandomization(netId: Int): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN) return false
        if (!context.hasShizukuPermission) {
            Log.d(TAG, "Shizuku permission not available, cannot refresh mac randomization")
            return false
        }
        wifiManager.refreshMacRandomization(netId)
        return true
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private suspend fun setAutoJoin(config: WifiConfiguration) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return
        try {
            val netId =
                config.networkId.takeIf { it != -1 }
                    ?: getPrivilegedConfiguredNetworks().findSaved(config)?.networkId
            if (netId == null) {
                Log.w(TAG, "${config.SSID} not found, cannot set auto-join")
                return
            }
            wifiManager.allowAutojoin(
                netId,
                Refine.unsafeCast<WifiConfigurationHidden>(config).allowAutojoin,
            )
        } catch (e: Exception) {
            if (e is CancellationException || e.isSystemApiMismatch) throw e
            Log.e(TAG, "Failed to set auto-join for ${config.SSID}", e)
        }
    }
}
