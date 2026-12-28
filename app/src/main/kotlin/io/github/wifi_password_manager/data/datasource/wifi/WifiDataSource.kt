package io.github.wifi_password_manager.data.datasource.wifi

import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiInfo

interface WifiDataSource {
    suspend fun getPrivilegedConfiguredNetworks(): List<WifiConfiguration>

    suspend fun forget(netId: Int): Boolean

    suspend fun getConnectionInfo(): WifiInfo?

    suspend fun persistEphemeralNetworks()

    suspend fun disconnect(): Boolean

    suspend fun connect(config: WifiConfiguration? = null, netId: Int = -1): Boolean

    suspend fun save(config: WifiConfiguration): Boolean

    suspend fun refreshMacRandomization(netId: Int): Boolean
}
