package io.github.wifi_password_manager.domain.repository

import io.github.wifi_password_manager.domain.model.ConnectionInfo
import io.github.wifi_password_manager.domain.model.ImportResult
import io.github.wifi_password_manager.domain.model.WifiNetwork
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WifiRepository {
    val connectingNetwork: StateFlow<WifiNetwork?>

    fun getConnectionInfoFlow(): Flow<ConnectionInfo?>

    fun getAllNetworks(): Flow<List<WifiNetwork>>

    fun getAllNetworks(query: String): Flow<List<WifiNetwork>>

    suspend fun getAllNetworksList(): List<WifiNetwork>

    suspend fun getNetworkCount(): Int

    suspend fun refresh(): Boolean

    suspend fun forgetNetwork(network: WifiNetwork, removeFromApp: Boolean)

    suspend fun forgetNetworks(
        networks: List<WifiNetwork>,
        removeFromApp: Boolean,
        onProgress: (Int, Int) -> Unit = { _, _ -> },
    ): List<WifiNetwork>

    suspend fun forgetAll(
        clearCache: Boolean,
        onProgress: (Int, Int) -> Unit = { _, _ -> },
    ): Boolean

    suspend fun addManual(network: WifiNetwork): Boolean

    suspend fun saveToSystem(
        networks: List<WifiNetwork>,
        onProgress: (Int, Int) -> Unit = { _, _ -> },
    ): Boolean

    suspend fun updateNetwork(network: WifiNetwork): Boolean

    suspend fun refreshMacRandomization(network: WifiNetwork): Boolean

    suspend fun importNetworks(
        networks: List<WifiNetwork>,
        toDevice: Boolean,
        onProgress: (Int, Int) -> Unit = { _, _ -> },
    ): ImportResult

    suspend fun persistEphemeralNetworks()

    suspend fun trackLastConnected()

    suspend fun recordCurrentConnection()

    suspend fun updateNote(ssid: String, password: String, note: String?)

    suspend fun clearNotes(networks: List<WifiNetwork>)

    suspend fun disconnect(): Boolean

    suspend fun connect(network: WifiNetwork): Boolean
}
