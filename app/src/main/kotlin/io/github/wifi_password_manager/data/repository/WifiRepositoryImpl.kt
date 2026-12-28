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
import androidx.annotation.RequiresApi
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
import io.github.wifi_password_manager.utils.isSameNetwork
import io.github.wifi_password_manager.utils.mergeDuplicates
import io.github.wifi_password_manager.utils.replacedBy
import io.github.wifi_password_manager.utils.withoutEap
import kotlin.coroutines.cancellation.CancellationException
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
import kotlinx.coroutines.flow.filterNotNull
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

    override val connectingNetwork: StateFlow<WifiNetwork?>
        field = MutableStateFlow<WifiNetwork?>(null)

    private var cachedDataSource: Pair<PrivilegedMode, WifiDataSource>? = null

    private val dataSource: WifiDataSource
        @Synchronized
        get() {
            val mode = privilegedManager.currentMode
            return cachedDataSource?.takeIf { it.first == mode }?.second
                ?: createDataSource(mode).also { cachedDataSource = mode to it }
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

    override fun getConnectionInfoFlow(): Flow<ConnectionInfo?> {
        return callbackFlow {
                suspend fun sendInfo(wifiInfo: WifiInfo?) {
                    send(wifiInfo?.let(ConnectionInfo::fromWifiInfo))
                }

                class Callback : ConnectivityManager.NetworkCallback {
                    constructor() : super()

                    @RequiresApi(Build.VERSION_CODES.S) constructor(flags: Int) : super(flags)

                    override fun onCapabilitiesChanged(
                        network: Network,
                        capabilities: NetworkCapabilities,
                    ) {
                        launch {
                            sendInfo(
                                getConnectionInfo() ?: capabilities.transportInfo as? WifiInfo,
                            )
                        }
                    }

                    override fun onLost(network: Network) {
                        launch { sendInfo(null) }
                    }
                }

                val callback =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Callback(ConnectivityManager.NetworkCallback.FLAG_INCLUDE_LOCATION_INFO)
                    } else {
                        Callback()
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

    private suspend fun getConnectionInfo(): WifiInfo? =
        withDataSource(null) { it.getConnectionInfo() }

    override fun getAllNetworks(): Flow<List<WifiNetwork>> =
        wifiNetworkDao.getAllNetworks().asDomain()

    override fun getAllNetworks(query: String): Flow<List<WifiNetwork>> =
        wifiNetworkDao.getAllNetworks(query).asDomain()

    private fun Flow<List<WifiNetworkEntity>>.asDomain(): Flow<List<WifiNetwork>> =
        map { entities ->
            entities.map { it.toDomain() }
        }
        .distinctUntilChanged()

    override suspend fun getAllNetworksList(): List<WifiNetwork> {
        return wifiNetworkDao.getAllNetworksList().map { it.toDomain() }
    }

    override suspend fun getNetworkCount(): Int {
        return wifiNetworkDao.getNetworkCount()
    }

    override suspend fun refresh(): Boolean {
        privilegedManager.refresh()
        if (!privilegedManager.currentMode.hasPrivilegedAccess) return false
        return withDataSource(false) { source ->
            wifiNetworkDao.syncNetworks(source.systemNetworks().map { it.toEntity() })
            true
        }
    }

    private suspend fun WifiDataSource.systemNetworks(): List<WifiNetwork> =
        getPrivilegedConfiguredNetworks().map(WifiNetwork::fromWifiConfiguration)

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
                val configs = source.systemNetworks()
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
        val removedAny =
            withDataSource(false) { source ->
                val netIds =
                    source
                        .getPrivilegedConfiguredNetworks()
                        .map { it.networkId }
                        .filter { it != -1 }
                netIds.forEachIndexed { index, netId ->
                    source.forget(netId)
                    onProgress(index + 1, netIds.size)
                }
                netIds.isNotEmpty()
            }
        if (!removedAny && !clearCache) {
            Log.d(TAG, "No valid networks to remove")
            return false
        }
        if (clearCache) wifiNetworkDao.clearNetworks()
        refresh()
        return true
    }

    override suspend fun addManual(network: WifiNetwork): Boolean {
        val rows = manualRows(network, System.currentTimeMillis())
        return wifiNetworkDao.insertIfAbsent(rows).any { it != -1L }
    }

    private fun manualRows(network: WifiNetwork, now: Long): List<WifiNetworkEntity> =
        network.securityType.map {
            network
                .copy(securityType = setOf(it), existInSystem = false)
                .toEntity()
                .copy(createdAt = now, updatedAt = now)
        }

    override suspend fun saveToSystem(
        networks: List<WifiNetwork>,
        onProgress: (Int, Int) -> Unit,
    ): Boolean {
        privilegedManager.refresh()
        if (!privilegedManager.currentMode.hasPrivilegedAccess) return false
        val systemNetworks = systemNetworksBySsid()
        markNotExistInSystem(networks.flatMap { systemNetworks.replacedBy(it) })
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

    private suspend fun systemNetworksBySsid(): Map<String, List<WifiNetwork>> =
        withDataSource(emptyMap()) { source -> source.systemNetworks().groupBy { it.ssid } }

    private suspend fun markNotExistInSystem(networks: List<WifiNetwork>) {
        wifiNetworkDao.markNotExistInSystem(
            networks.flatMap { old -> old.securityType.map { old.ssid to it.name } },
        )
    }

    override suspend fun updateNetwork(network: WifiNetwork): Boolean {
        privilegedManager.refresh()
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

    override suspend fun refreshMacRandomization(network: WifiNetwork): Boolean {
        privilegedManager.refresh()
        if (!privilegedManager.currentMode.hasPrivilegedAccess) return false
        return withDataSource(false) { source ->
            val ids =
                source
                    .systemNetworks()
                    .filter { it.isSameNetwork(network) }
                    .map { it.networkId }
                    .toSet()
            ids.isNotEmpty() && ids.map { source.refreshMacRandomization(it) }.all { it }
        }
    }

    override suspend fun importNetworks(
        networks: List<WifiNetwork>,
        toDevice: Boolean,
        onProgress: (Int, Int) -> Unit,
    ): ImportResult {
        val cards = networks.withoutEap().mergeDuplicates()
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

    override suspend fun trackLastConnected() {
        var previous = -1
        getConnectionInfoFlow()
            .map { it?.networkId ?: -1 }
            .distinctUntilChanged()
            .collect { current ->
                try {
                    recordLastConnected(listOf(previous, current))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to record last connected network", e)
                }
                previous = current
            }
    }

    private suspend fun recordLastConnected(networkIds: List<Int>) {
        val ids = networkIds.filter { it != -1 }.takeIf { it.isNotEmpty() } ?: return
        wifiNetworkDao.updateLastConnected(ids, System.currentTimeMillis())
    }

    override suspend fun recordCurrentConnection() {
        val info = withTimeoutOrNull(5.seconds) { getConnectionInfoFlow().filterNotNull().first() }
        recordLastConnected(listOfNotNull(info?.networkId))
    }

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
                systemNetworksBySsid().replacedBy(network).partition {
                    it.password == network.password
                }

            val connected =
                withDataSource(false) { source ->
                    when {
                        same.isNotEmpty() ->
                            same.any { source.connect(netId = it.networkId) } &&
                                source.awaitConnected(network)

                        network.isEap -> false

                        else -> source.connectReplacing(network, others)
                    }
                }

            refresh()
            connected
        }

    private suspend fun WifiDataSource.connectReplacing(
        network: WifiNetwork,
        others: List<WifiNetwork>,
    ): Boolean {
        others.map { it.networkId }.toSet().forEach { forget(it) }
        markNotExistInSystem(others)
        val connected =
            network.copy(existInSystem = false).toWifiConfigurations().any {
                connect(config = it)
            } && awaitConnected(network)
        if (!connected) rollback(network, others)
        return connected
    }

    private suspend fun WifiDataSource.awaitConnected(network: WifiNetwork): Boolean =
        withTimeoutOrNull(10.seconds) {
            getConnectionInfoFlow()
                .map { it?.networkId ?: -1 }
                .distinctUntilChanged()
                .first { id ->
                    systemNetworks().any {
                        it.networkId == id &&
                            it.ssid == network.ssid &&
                            it.password == network.password
                    }
                }
        } != null

    private suspend fun WifiDataSource.rollback(network: WifiNetwork, others: List<WifiNetwork>) {
        systemNetworks().filter { it.isSameNetwork(network) }.forEach { forget(it.networkId) }
        others
            .flatMap { it.copy(existInSystem = false).toWifiConfigurations() }
            .forEach { save(it) }
    }
}
