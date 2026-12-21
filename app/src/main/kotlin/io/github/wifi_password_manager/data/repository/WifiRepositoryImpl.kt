package io.github.wifi_password_manager.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiConfigurationHidden
import android.net.wifi.WifiInfo
import android.os.Build
import android.os.Process
import android.util.Log
import androidx.core.content.getSystemService
import dev.rikka.tools.refine.Refine
import io.github.wifi_password_manager.data.datasource.wifi.CachedWifiDataSourceImpl
import io.github.wifi_password_manager.data.datasource.wifi.RootWifiDataSourceImpl
import io.github.wifi_password_manager.data.datasource.wifi.ShizukuUserServiceWifiDataSourceImpl
import io.github.wifi_password_manager.data.datasource.wifi.ShizukuWifiDataSourceImpl
import io.github.wifi_password_manager.data.datasource.wifi.WifiDataSource
import io.github.wifi_password_manager.data.datasource.wifi.fromWifiConfiguration
import io.github.wifi_password_manager.data.datasource.wifi.toWifiConfigurations
import io.github.wifi_password_manager.data.local.dao.WifiNetworkDao
import io.github.wifi_password_manager.data.local.entity.WifiNetworkEntity
import io.github.wifi_password_manager.data.local.entity.toDomain
import io.github.wifi_password_manager.data.local.entity.toEntity
import io.github.wifi_password_manager.domain.model.ConnectionInfo
import io.github.wifi_password_manager.domain.model.ImportResult
import io.github.wifi_password_manager.domain.model.PrivilegedMode
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.domain.repository.WifiRepository
import io.github.wifi_password_manager.manager.PrivilegedManager
import io.github.wifi_password_manager.manager.SystemApiErrorReporter
import io.github.wifi_password_manager.manager.isSystemApiMismatch
import io.github.wifi_password_manager.utils.withoutEap
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku

class WifiRepositoryImpl(
    private val context: Context,
    private val wifiNetworkDao: WifiNetworkDao,
    private val privilegedManager: PrivilegedManager,
    private val systemApiErrorReporter: SystemApiErrorReporter,
    private val dispatcher: CoroutineDispatcher,
) : WifiRepository {
    companion object {
        private const val TAG = "WifiRepository"
    }

    private val connectivityManager by lazy { context.getSystemService<ConnectivityManager>() }

    private var cachedPrivilegedMode: PrivilegedMode? = null
    private var cachedDataSource: WifiDataSource? = null

    private val dataSource: WifiDataSource
        @Synchronized
        get() {
            val mode = privilegedManager.currentMode
            if (mode != cachedPrivilegedMode) {
                cachedPrivilegedMode = mode
                cachedDataSource = createDataSource(mode)
            }
            return cachedDataSource ?: createDataSource(mode).also { cachedDataSource = it }
        }

    private fun createDataSource(mode: PrivilegedMode): WifiDataSource {
        return when (mode) {
            PrivilegedMode.ROOT -> {
                Log.d(TAG, "Using RootWifiDataSource")
                RootWifiDataSourceImpl(context)
            }

            PrivilegedMode.SHIZUKU -> {
                if (
                    Build.VERSION.SDK_INT == Build.VERSION_CODES.Q &&
                        Shizuku.getUid() == Process.ROOT_UID
                ) {
                    Log.d(TAG, "Using ShizukuUserServiceWifiDataSource")
                    ShizukuUserServiceWifiDataSourceImpl(context)
                } else {
                    Log.d(TAG, "Using ShizukuWifiDataSource")
                    ShizukuWifiDataSourceImpl(context)
                }
            }

            PrivilegedMode.NONE -> {
                Log.d(TAG, "Using CachedWifiDataSource")
                CachedWifiDataSourceImpl(context, wifiNetworkDao)
            }
        }
    }

    private suspend fun <T> withDataSource(
        default: T,
        block: suspend CoroutineScope.(WifiDataSource) -> T,
    ): T =
        withContext(dispatcher) {
            try {
                block(dataSource)
            } catch (e: Throwable) {
                if (!e.isSystemApiMismatch) throw e
                systemApiErrorReporter.report(e)
                default
            }
        }

    private suspend fun getConnectionInfo(): WifiInfo? =
        withDataSource(null) { it.getConnectionInfo() }

    private suspend fun systemNetworksBySsid(): Map<String, List<WifiNetwork>> =
        withDataSource(emptyMap()) { source ->
            source
                .getPrivilegedConfiguredNetworks()
                .map(WifiNetwork::fromWifiConfiguration)
                .groupBy { it.ssid }
        }

    private fun replacedNetworks(
        systemNetworksBySsid: Map<String, List<WifiNetwork>>,
        network: WifiNetwork,
    ): List<WifiNetwork> {
        val sameSsid = systemNetworksBySsid[network.ssid].orEmpty()
        val netIds =
            sameSsid
                .filter { it.securityType.any(network.securityType::contains) }
                .map { it.networkId }
                .toSet()
        return sameSsid.filter { it.networkId in netIds }
    }

    private fun WifiNetwork.isSameNetwork(other: WifiNetwork): Boolean =
        ssid == other.ssid &&
            password == other.password &&
            securityType.any(other.securityType::contains)

    private suspend fun markNotExistInSystem(networks: List<WifiNetwork>) {
        wifiNetworkDao.markNotExistInSystem(
            networks.flatMap { old -> old.securityType.map { old.ssid to it.name } },
        )
    }

    private fun manualRows(network: WifiNetwork, now: Long): List<WifiNetworkEntity> =
        network.securityType.map {
            network
                .copy(securityType = setOf(it), existInSystem = false)
                .toEntity()
                .copy(createdAt = now, updatedAt = now)
        }

    override val connectingNetwork: StateFlow<WifiNetwork?>
        field = MutableStateFlow<WifiNetwork?>(null)

    override fun getConnectionInfoFlow(): Flow<ConnectionInfo?> {
        return callbackFlow {
                suspend fun sendInfo(wifiInfo: WifiInfo?) {
                    send(wifiInfo?.let(ConnectionInfo::fromWifiInfo))
                }

                val callback =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        object : ConnectivityManager.NetworkCallback(FLAG_INCLUDE_LOCATION_INFO) {
                            override fun onCapabilitiesChanged(
                                network: Network,
                                capabilities: NetworkCapabilities,
                            ) {
                                launch {
                                    sendInfo(
                                        getConnectionInfo()
                                            ?: capabilities.transportInfo as? WifiInfo,
                                    )
                                }
                            }

                            override fun onLost(network: Network) {
                                launch { sendInfo(null) }
                            }
                        }
                    } else {
                        object : ConnectivityManager.NetworkCallback() {
                            override fun onCapabilitiesChanged(
                                network: Network,
                                capabilities: NetworkCapabilities,
                            ) {
                                launch {
                                    sendInfo(
                                        getConnectionInfo()
                                            ?: capabilities.transportInfo as? WifiInfo,
                                    )
                                }
                            }

                            override fun onLost(network: Network) {
                                launch { sendInfo(null) }
                            }
                        }
                    }

                val request =
                    NetworkRequest.Builder()
                        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                        .build()

                sendInfo(getConnectionInfo())

                connectivityManager?.registerNetworkCallback(request, callback)
                awaitClose { connectivityManager?.unregisterNetworkCallback(callback) }
            }
            .flowOn(dispatcher)
            .distinctUntilChanged()
    }

    override fun getAllNetworks(): Flow<List<WifiNetwork>> =
        wifiNetworkDao
            .getAllNetworks()
            .map { entities -> entities.map { it.toDomain() } }
            .distinctUntilChanged()

    override fun getAllNetworks(query: String): Flow<List<WifiNetwork>> =
        wifiNetworkDao
            .getAllNetworks(query)
            .map { entities -> entities.map { it.toDomain() } }
            .distinctUntilChanged()

    override suspend fun getAllNetworksList(): List<WifiNetwork> {
        return wifiNetworkDao.getAllNetworksList().map { it.toDomain() }
    }

    override suspend fun getNetworkCount(): Int {
        return wifiNetworkDao.getNetworkCount()
    }

    override suspend fun refresh(): Boolean {
        if (!privilegedManager.currentMode.hasPrivilegedAccess) return false
        return withDataSource(false) { source ->
            val configs = source.getPrivilegedConfiguredNetworks()
            val networks = configs.map(WifiNetwork::fromWifiConfiguration)
            wifiNetworkDao.syncNetworks(networks.map { it.toEntity() })
            true
        }
    }

    override suspend fun forgetNetwork(network: WifiNetwork, removeFromApp: Boolean) {
        forgetNetworks(listOf(network), removeFromApp)
    }

    override suspend fun forgetNetworks(
        networks: List<WifiNetwork>,
        removeFromApp: Boolean,
        onProgress: (Int, Int) -> Unit,
    ): List<WifiNetwork> {
        val onDevice = networks.filter { it.existInSystem }
        val failed =
            withDataSource(onDevice) { source ->
                val configs =
                    source.getPrivilegedConfiguredNetworks().map(WifiNetwork::fromWifiConfiguration)
                onDevice.filterIndexed { index, network ->
                    configs
                        .asSequence()
                        .filter { it.isSameNetwork(network) }
                        .map { it.networkId }
                        .toSet()
                        .map { source.forget(it) }
                        .any { !it }
                        .also { onProgress(index + 1, onDevice.size) }
                }
            }
        wifiNetworkDao.deleteMatchingNetworks(
            networks
                .filter { it !in failed && (removeFromApp || it.isEap || !it.existInSystem) }
                .map { Triple(it.ssid, it.password, it.securityType.map { type -> type.name }) },
        )
        refresh()
        return failed
    }

    override suspend fun forgetAll(clearCache: Boolean, onProgress: (Int, Int) -> Unit): Boolean {
        val netIds =
            withDataSource(emptyList()) { source ->
                source.getPrivilegedConfiguredNetworks().map { it.networkId }.filter { it != -1 }
            }
        if (netIds.isEmpty() && !clearCache) {
            Log.d(TAG, "No valid networks to remove")
            return false
        }
        withDataSource(Unit) { source ->
            netIds.forEachIndexed { index, netId ->
                source.forget(netId)
                onProgress(index + 1, netIds.size)
            }
        }
        if (clearCache) wifiNetworkDao.clearNetworks()
        refresh()
        return true
    }

    override suspend fun addManual(network: WifiNetwork): Boolean {
        val rows = manualRows(network, System.currentTimeMillis())
        return wifiNetworkDao.insertIfAbsent(rows).any { it != -1L }
    }

    override suspend fun saveToSystem(
        networks: List<WifiNetwork>,
        onProgress: (Int, Int) -> Unit,
    ): Boolean {
        if (!privilegedManager.currentMode.hasPrivilegedAccess) return false
        val systemNetworks = systemNetworksBySsid()
        markNotExistInSystem(networks.flatMap { replacedNetworks(systemNetworks, it) })
        val saved =
            withDataSource(false) { source ->
                val configs = networks.flatMap {
                    it.copy(existInSystem = false).toWifiConfigurations()
                }
                configs
                    .mapIndexed { index, config ->
                        source.save(config).also { onProgress(index + 1, configs.size) }
                    }
                    .all { it }
            }
        refresh()
        return saved
    }

    override suspend fun updateNetwork(network: WifiNetwork): Boolean {
        if (!privilegedManager.currentMode.hasPrivilegedAccess) return false
        val saved =
            withDataSource(false) { source ->
                val configs =
                    source.getPrivilegedConfiguredNetworks().filter { config ->
                        WifiNetwork.fromWifiConfiguration(config).isSameNetwork(network)
                    }
                configs.isNotEmpty() &&
                    configs
                        .map { config ->
                            val hiddenConfig = Refine.unsafeCast<WifiConfigurationHidden>(config)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                hiddenConfig.allowAutojoin = network.autojoin
                            }
                            hiddenConfig.hiddenSSID = network.hidden
                            source.save(Refine.unsafeCast(hiddenConfig))
                        }
                        .all { it }
            }
        refresh()
        return saved
    }

    override suspend fun importNetworks(
        networks: List<WifiNetwork>,
        toDevice: Boolean,
        onProgress: (Int, Int) -> Unit,
    ): ImportResult {
        val cards =
            networks
                .withoutEap()
                .groupBy { it.ssid to it.password }
                .values
                .map { duplicateNetworks ->
                    val notes =
                        duplicateNetworks
                            .mapNotNull { it.note?.trim() }
                            .filter { it.isNotBlank() }
                            .distinct()
                    duplicateNetworks
                        .first()
                        .copy(
                            securityType = duplicateNetworks.flatMap { it.securityType }.toSet(),
                            note = notes.joinToString("\n").ifEmpty { null },
                        )
                }
        if (cards.isEmpty()) return ImportResult.NOTHING_TO_IMPORT

        val now = System.currentTimeMillis()
        val addedAny = wifiNetworkDao.importNetworks(cards.flatMap { manualRows(it, now) })
        val savedToDevice =
            toDevice &&
                saveToSystem(cards.groupBy { it.ssid }.values.map { it.first() }, onProgress)
        return when {
            toDevice && savedToDevice -> ImportResult.SAVED_TO_DEVICE
            toDevice -> ImportResult.DEVICE_REJECTED_SOME
            addedAny -> ImportResult.SAVED_TO_APP
            else -> ImportResult.ALREADY_SAVED
        }
    }

    override suspend fun persistEphemeralNetworks() =
        withDataSource(Unit) { it.persistEphemeralNetworks() }

    override suspend fun updateNote(ssid: String, password: String, note: String?) {
        wifiNetworkDao.updateNote(ssid, password, note)
    }

    override suspend fun clearNotes(networks: List<WifiNetwork>) {
        wifiNetworkDao.clearNotes(
            networks.filter { it.note != null }.map { it.ssid to it.password },
        )
    }

    override suspend fun disconnect(): Boolean = withDataSource(false) { it.disconnect() }

    override suspend fun connect(network: WifiNetwork): Boolean {
        if (!connectingNetwork.compareAndSet(null, network)) return false
        return try {
            connectExclusive(network)
        } finally {
            connectingNetwork.update { null }
        }
    }

    private suspend fun connectExclusive(network: WifiNetwork): Boolean =
        withContext(NonCancellable) {
            val [same, others] =
                replacedNetworks(systemNetworksBySsid(), network).partition {
                    it.password == network.password
                }

            val requested =
                withDataSource(false) { source ->
                    if (same.isNotEmpty()) {
                        return@withDataSource same.any { source.connect(netId = it.networkId) }
                    }

                    if (network.isEap) return@withDataSource false

                    others.map { it.networkId }.toSet().forEach { source.forget(it) }
                    markNotExistInSystem(others)
                    network.copy(existInSystem = false).toWifiConfigurations().any {
                        source.connect(config = it)
                    }
                }

            if (network.isEap && !requested) {
                refresh()
                return@withContext false
            }

            withDataSource(false) { source ->
                val connected =
                    withTimeoutOrNull(10.seconds) {
                        getConnectionInfoFlow()
                            .map { it?.networkId ?: -1 }
                            .distinctUntilChanged()
                            .first { id ->
                                source
                                    .getPrivilegedConfiguredNetworks()
                                    .map(WifiNetwork::fromWifiConfiguration)
                                    .any {
                                        it.networkId == id &&
                                            it.ssid == network.ssid &&
                                            it.password == network.password
                                    }
                            }
                    } != null

                if (!connected && same.isEmpty()) {
                    source
                        .getPrivilegedConfiguredNetworks()
                        .map(WifiNetwork::fromWifiConfiguration)
                        .filter { it.isSameNetwork(network) }
                        .forEach { source.forget(it.networkId) }
                    others
                        .flatMap { it.copy(existInSystem = false).toWifiConfigurations() }
                        .forEach { source.save(it) }
                }

                refresh()
                connected
            }
        }
}
