package io.github.wifi_password_manager.services

import android.annotation.SuppressLint
import android.content.AttributionSource
import android.content.AttributionSourceHidden
import android.content.Context
import android.net.wifi.IActionListener
import android.net.wifi.IWifiManager
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiManager
import android.os.Binder
import android.os.Build
import android.os.Bundle
import android.os.Parcel
import android.os.Process
import androidx.annotation.RequiresApi
import dev.rikka.tools.refine.Refine
import io.github.wifi_password_manager.IWifiRootService
import io.github.wifi_password_manager.ipc.WifiConfigurationListParcel
import io.github.wifi_password_manager.ipc.WifiConfigurationParcel
import io.github.wifi_password_manager.ipc.WifiInfoParcel
import io.github.wifi_password_manager.utils.WifiManagerHelper
import rikka.shizuku.SystemServiceHelper

open class WiFiRootServiceImpl(private val context: Context) : IWifiRootService.Stub() {
    companion object {
        private const val PACKAGE_NAME = "android"
    }

    private val wifiManager: IWifiManager by lazy {
        SystemServiceHelper.getSystemService(Context.WIFI_SERVICE)
            .let(IWifiManager.Stub::asInterface)
    }

    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
        val callingUid = getCallingUid()
        if (callingUid != context.applicationInfo.uid) {
            throw SecurityException("Untrusted caller uid=$callingUid")
        }
        return try {
            super.onTransact(code, data, reply, flags)
        } catch (e: Throwable) {
            if (e is LinkageError || e is NoSuchMethodException) {
                throw UnsupportedOperationException(e.stackTraceToString())
            }
            throw e
        }
    }

    private val user: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) "root" else "android"

    private val attributionSource: AttributionSource?
        get() =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Refine.unsafeCast(
                    AttributionSourceHidden(
                        Process.ROOT_UID,
                        PACKAGE_NAME,
                        PACKAGE_NAME,
                        null,
                        null,
                    ),
                )
            } else {
                null
            }

    private fun getConfiguredNetworks(): List<WifiConfiguration> {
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
            featureId = PACKAGE_NAME,
            extras = extras,
        )
    }

    override fun getPrivilegedConfiguredNetworks(): WifiConfigurationListParcel {
        return WifiConfigurationListParcel(
            getConfiguredNetworks().map(::WifiConfigurationParcel),
        )
    }

    override fun addOrUpdateNetwork(config: WifiConfigurationParcel): Int {
        return wifiManager.addOrUpdateNetwork(config.wifiConfiguration, user)
    }

    override fun removeNetwork(netId: Int): Boolean {
        return wifiManager.removeNetwork(netId, user)
    }

    override fun enableNetwork(netId: Int, disableOthers: Boolean): Boolean {
        return wifiManager.enableNetwork(netId, disableOthers, user)
    }

    override fun reconnect(): Boolean {
        return wifiManager.reconnect(user)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun forget(netId: Int, listener: IActionListener) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            wifiManager.forget(netId, listener)
        } else {
            wifiManager.forget(netId, Binder(), listener, listener.hashCode())
        }
    }

    override fun getConnectionInfo(): WifiInfoParcel? {
        if (wifiManager.wifiEnabledState != WifiManager.WIFI_STATE_ENABLED) return null
        val info =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                wifiManager.getConnectionInfo(user, null)
            } else {
                wifiManager.getConnectionInfo(user)
            }
        return info?.let(::WifiInfoParcel)
    }

    override fun disconnect(): Boolean {
        return wifiManager.disconnect(PACKAGE_NAME)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun connect(config: WifiConfigurationParcel?, netId: Int, listener: IActionListener) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM -> {
                connectWithExtras(config?.wifiConfiguration, netId, listener)
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                try {
                    wifiManager.connect(config?.wifiConfiguration, netId, listener, PACKAGE_NAME)
                } catch (_: NoSuchMethodError) {
                    connectWithExtras(config?.wifiConfiguration, netId, listener)
                }
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                wifiManager.connect(config?.wifiConfiguration, netId, listener)
            }

            else -> {
                wifiManager.connect(
                    config?.wifiConfiguration,
                    netId,
                    Binder(),
                    listener,
                    listener.hashCode(),
                )
            }
        }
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
            PACKAGE_NAME,
            Bundle().apply {
                putParcelable("EXTRA_PARAM_KEY_ATTRIBUTION_SOURCE", attributionSource)
            },
        )
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun save(config: WifiConfigurationParcel, listener: IActionListener) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                wifiManager.save(config.wifiConfiguration, listener, PACKAGE_NAME)
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                wifiManager.save(config.wifiConfiguration, listener)
            }

            else -> {
                wifiManager.save(config.wifiConfiguration, Binder(), listener, listener.hashCode())
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun allowAutojoin(netId: Int, choice: Boolean) {
        wifiManager.allowAutojoin(netId, choice)
    }

    @RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
    override fun refreshMacRandomization(netId: Int) {
        wifiManager.refreshMacRandomization(netId)
    }
}
