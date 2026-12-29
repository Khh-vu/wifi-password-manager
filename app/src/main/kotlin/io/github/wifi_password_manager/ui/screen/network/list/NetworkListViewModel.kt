package io.github.wifi_password_manager.ui.screen.network.list

import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.exists
import io.github.vinceglb.filekit.extension
import io.github.vinceglb.filekit.write
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.ExportOption
import io.github.wifi_password_manager.domain.model.PrivilegedMode
import io.github.wifi_password_manager.domain.model.WifiConnectionStatus
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.domain.model.WifiNetwork.SecurityType
import io.github.wifi_password_manager.domain.repository.FileRepository
import io.github.wifi_password_manager.domain.repository.WifiRepository
import io.github.wifi_password_manager.manager.PrivilegedManager
import io.github.wifi_password_manager.utils.Crypto
import io.github.wifi_password_manager.utils.UiText
import io.github.wifi_password_manager.utils.groupBySsidAndPassword
import io.github.wifi_password_manager.utils.selectionKey
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.crypto.AEADBadTagException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class NetworkListViewModel(
    private val wifiRepository: WifiRepository,
    private val fileRepository: FileRepository,
    private val privilegedManager: PrivilegedManager,
) : ViewModel() {
    companion object {
        private const val TAG = "NetworkListViewModel"
        private val searchQueryRegex = "[^\\p{L}\\p{N}\\s]".toRegex()
    }

    enum class Filter(
        val group: Group,
        @StringRes val labelResId: Int,
        val matches: (WifiNetwork) -> Boolean,
    ) {
        ON_DEVICE(
            group = Group.LOCATION,
            labelResId = R.string.filter_on_device,
            matches = { it.existInSystem },
        ),
        APP_ONLY(
            group = Group.LOCATION,
            labelResId = R.string.filter_app_only,
            matches = { !it.existInSystem },
        ),
        OPEN(
            group = Group.SECURITY,
            labelResId = R.string.security_open,
            matches = { SecurityType.OPEN in it.securityType },
        ),
        OWE(
            group = Group.SECURITY,
            labelResId = R.string.security_owe,
            matches = { SecurityType.OWE in it.securityType },
        ),
        WPA2(
            group = Group.SECURITY,
            labelResId = R.string.security_wpa2,
            matches = { SecurityType.WPA2 in it.securityType },
        ),
        WPA3(
            group = Group.SECURITY,
            labelResId = R.string.security_wpa3,
            matches = { SecurityType.WPA3 in it.securityType },
        ),
        WEP(
            group = Group.SECURITY,
            labelResId = R.string.security_wep,
            matches = { SecurityType.WEP in it.securityType },
        ),
        WAPI_PSK(
            group = Group.SECURITY,
            labelResId = R.string.security_wapi_psk,
            matches = { SecurityType.WAPI_PSK in it.securityType },
        ),
        EAP(
            group = Group.SECURITY,
            labelResId = R.string.security_eap,
            matches = { SecurityType.EAP in it.securityType },
        ),
        HAS_NOTE(
            group = Group.ATTRIBUTES,
            labelResId = R.string.filter_has_note,
            matches = { it.note != null },
        ),
        HIDDEN(
            group = Group.ATTRIBUTES,
            labelResId = R.string.filter_hidden,
            matches = { it.hidden },
        );

        enum class Group(@StringRes val labelResId: Int) {
            LOCATION(R.string.filter_location),
            SECURITY(R.string.security_section),
            ATTRIBUTES(R.string.filter_attributes),
        }
    }

    enum class SortBy(@StringRes val labelResId: Int) {
        SSID(R.string.ssid),
        CREATED(R.string.sort_created),
        UPDATED(R.string.sort_updated),
        LAST_CONNECTED(R.string.network_last_connected),
    }

    sealed interface Dialog {
        data object ForgetAll : Dialog

        data class Export(val selectedOnly: Boolean) : Dialog

        data object ImportMode : Dialog

        data class ImportPassword(val files: List<PlatformFile>, val toDevice: Boolean) : Dialog

        data object BulkForget : Dialog

        data object BulkDeleteNote : Dialog
    }

    sealed interface Progress {
        data object Indeterminate : Progress

        data class Determinate(val fraction: Float) : Progress
    }

    @Immutable
    data class State(
        val savedNetworks: List<WifiNetwork> = emptyList(),
        val showingSearch: Boolean = false,
        val connectionStatus: WifiConnectionStatus = WifiConnectionStatus.Disconnected,
        val isCacheMode: Boolean = false,
        val filters: Set<Filter> = emptySet(),
        val sortBy: SortBy = SortBy.SSID,
        val sortAscending: Boolean = true,
        val progress: Progress? = null,
        val isRefreshing: Boolean = false,
        val dialog: Dialog? = null,
        val selection: Set<Triple<String, String, Boolean>> = emptySet(),
        val selectionMode: Boolean = false,
    ) {
        val selectedNetworks: List<WifiNetwork>
            get() = savedNetworks.filter { it.selectionKey in selection }
    }

    sealed interface Action {
        data object Refresh : Action

        data object ToggleSearch : Action

        data class FilterToggled(val filter: Filter) : Action

        data class SortChanged(val sortBy: SortBy) : Action

        data class SortDirectionChanged(val ascending: Boolean) : Action

        data object ResetSortFilter : Action

        data class DeleteNote(val network: WifiNetwork) : Action

        data object Disconnect : Action

        data class Connect(val network: WifiNetwork) : Action

        data class Forget(val network: WifiNetwork, val removeFromApp: Boolean) : Action

        data object ImportNetworks : Action

        data class ChooseImportMode(val toDevice: Boolean) : Action

        data object DismissDialog : Action

        data class ConfirmImportWithPassword(val password: String) : Action

        data object ShowExportDialog : Action

        data class ConfirmExport(val option: ExportOption, val password: String) : Action

        data object ShowForgetAllDialog : Action

        data class ConfirmForgetAllNetworks(val clearCache: Boolean) : Action

        data class ToggleSelection(val network: WifiNetwork) : Action

        data object ToggleSelectAllVisible : Action

        data object ClearSelection : Action

        data object ShowBulkForgetDialog : Action

        data class ConfirmBulkForget(val removeFromApp: Boolean) : Action

        data object ExportSelected : Action

        data object ShowBulkDeleteNoteDialog : Action

        data object ConfirmBulkDeleteNote : Action
    }

    sealed interface Event {
        data class ShowMessage(val message: UiText) : Event
    }

    private val _uiState = MutableStateFlow(State())
    private val _networks = snapshotFlow {
        searchState.text
    }
        .debounce(200.milliseconds)
        .distinctUntilChanged()
        .flatMapLatest { searchText ->
            val query = searchText.replace(searchQueryRegex, "").trim()
            if (query.isBlank()) {
                wifiRepository.getAllNetworks()
            } else {
                wifiRepository.getAllNetworks(query.lowercase())
            }
        }

    val state =
        combine(
                _uiState,
                _networks,
                privilegedManager.mode,
                wifiRepository
                    .getConnectionInfoFlow()
                    .map { it?.networkId ?: -1 }
                    .distinctUntilChanged()
                    .onEach { wifiRepository.refresh() },
                wifiRepository.connectingNetwork,
            ) { ui, networks, mode, connectedNetworkId, pendingNetwork ->
                val sorted =
                    networks
                        .groupBySsidAndPassword()
                        .filter { network ->
                            ui.filters
                                .groupBy { it.group }
                                .all { [group, selected] ->
                                    if (group == Filter.Group.ATTRIBUTES) {
                                        selected.all { it.matches(network) }
                                    } else {
                                        selected.any { it.matches(network) }
                                    }
                                }
                        }
                        .let { list ->
                            when (ui.sortBy) {
                                SortBy.SSID -> list
                                SortBy.CREATED -> list.sortedBy { it.createdAt }
                                SortBy.UPDATED -> list.sortedBy { it.updatedAt }
                                SortBy.LAST_CONNECTED -> list.sortedBy { it.lastConnectedAt }
                            }
                        }
                        .let { if (ui.sortAscending) it else it.asReversed() }
                val connectedStatus =
                    networks
                        .firstOrNull { it.existInSystem && it.networkId == connectedNetworkId }
                        ?.let { WifiConnectionStatus.Connected(it.ssid, it.password) }
                ui.copy(
                    savedNetworks =
                        if (connectedStatus != null) {
                            val [connected, others] = sorted.partition(connectedStatus::matches)
                            connected + others
                        } else {
                            sorted
                        },
                    isCacheMode = mode == PrivilegedMode.NONE,
                    connectionStatus =
                        when {
                            connectedStatus != null -> connectedStatus
                            pendingNetwork != null ->
                                WifiConnectionStatus.Connecting(
                                    pendingNetwork.ssid,
                                    pendingNetwork.password,
                                )
                            else -> WifiConnectionStatus.Disconnected
                        },
                )
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5.seconds),
                initialValue =
                    State(isCacheMode = !privilegedManager.currentMode.hasPrivilegedAccess),
            )
    val searchState = TextFieldState()

    private val _event = Channel<Event>()
    val event = _event.receiveAsFlow()

    init {
        wifiRepository
            .getAllNetworks()
            .onEach { networks ->
                val keys = networks.map { it.selectionKey }.toSet()
                _uiState.update { it.copy(selection = it.selection intersect keys) }
            }
            .launchIn(viewModelScope)
    }

    fun onAction(action: Action) {
        when (action) {
            is Action.Refresh -> onRefresh()
            is Action.ToggleSearch -> {
                searchState.clearText()
                _uiState.update { it.copy(showingSearch = !it.showingSearch) }
            }

            is Action.FilterToggled -> onFilterToggled(action.filter)
            is Action.SortChanged -> _uiState.update { it.copy(sortBy = action.sortBy) }
            is Action.SortDirectionChanged ->
                _uiState.update { it.copy(sortAscending = action.ascending) }
            is Action.ResetSortFilter -> onResetSortFilter()
            is Action.DeleteNote -> onDeleteNote(action.network)
            is Action.Disconnect -> onDisconnect()
            is Action.Connect -> onConnect(action.network)
            is Action.Forget -> onForget(action.network, action.removeFromApp)
            is Action.ImportNetworks -> onImportNetworks()
            is Action.ChooseImportMode -> onChooseImportMode(action.toDevice)
            is Action.DismissDialog -> _uiState.update { it.copy(dialog = null) }
            is Action.ConfirmImportWithPassword -> onConfirmImportWithPassword(action.password)
            is Action.ShowExportDialog -> onShowExportDialog()
            is Action.ConfirmExport -> onExportNetworks(action.option, action.password)
            is Action.ShowForgetAllDialog -> onShowForgetAllDialog()
            is Action.ConfirmForgetAllNetworks -> onForgetAllNetworks(action.clearCache)
            is Action.ToggleSelection ->
                _uiState.update {
                    it.copy(
                        selection =
                            if (action.network.selectionKey in it.selection) {
                                it.selection - action.network.selectionKey
                            } else {
                                it.selection + action.network.selectionKey
                            },
                        selectionMode = true,
                    )
                }
            is Action.ToggleSelectAllVisible -> onToggleSelectAllVisible()
            is Action.ClearSelection ->
                _uiState.update { it.copy(selection = emptySet(), selectionMode = false) }
            is Action.ShowBulkForgetDialog ->
                _uiState.update { it.copy(dialog = Dialog.BulkForget) }
            is Action.ConfirmBulkForget -> onBulkForget(action.removeFromApp)
            is Action.ExportSelected ->
                _uiState.update { it.copy(dialog = Dialog.Export(selectedOnly = true)) }
            is Action.ShowBulkDeleteNoteDialog ->
                _uiState.update { it.copy(dialog = Dialog.BulkDeleteNote) }
            is Action.ConfirmBulkDeleteNote -> onBulkDeleteNote()
        }
    }

    private fun onToggleSelectAllVisible() {
        val visibleKeys = state.value.savedNetworks.map { it.selectionKey }.toSet()
        _uiState.update {
            it.copy(
                selection =
                    if (it.selection.containsAll(visibleKeys)) {
                        it.selection - visibleKeys
                    } else {
                        it.selection + visibleKeys
                    },
            )
        }
    }

    private fun onBulkForget(removeFromApp: Boolean) {
        val networks = state.value.selectedNetworks
        _uiState.update { it.copy(dialog = null) }
        viewModelScope.launch {
            runCatching {
                    withProgress { onProgress ->
                        wifiRepository.forgetNetworks(networks, removeFromApp, onProgress)
                    }
                }
                .fold(
                    onSuccess = { failed ->
                        val succeeded =
                            networks
                                .filter { network -> network !in failed }
                                .map { network -> network.selectionKey }
                                .toSet()
                        _uiState.update {
                            val selection = it.selection - succeeded
                            it.copy(selection = selection, selectionMode = selection.isNotEmpty())
                        }
                        val message =
                            if (failed.isEmpty()) {
                                UiText.PluralResource(
                                    R.plurals.forgot_networks,
                                    networks.size,
                                    networks.size,
                                )
                            } else {
                                UiText.PluralResource(
                                    R.plurals.forgot_networks_partial,
                                    networks.size,
                                    networks.size - failed.size,
                                    networks.size,
                                )
                            }
                        _event.send(Event.ShowMessage(message))
                    },
                    onFailure = {
                        if (it is CancellationException) throw it
                        Log.e(TAG, "Failed to forget selected networks", it)
                        _event.send(
                            Event.ShowMessage(
                                UiText.StringResource(R.string.forget_networks_failed),
                            ),
                        )
                    },
                )
        }
    }

    private suspend fun <T> withProgress(block: suspend (onProgress: (Int, Int) -> Unit) -> T): T {
        _uiState.update { it.copy(progress = Progress.Indeterminate) }
        return try {
            withContext(Dispatchers.IO + NonCancellable) {
                var lastPercent = -1
                block { done, total ->
                    val percent = done * 100 / total
                    if (percent == lastPercent && done != total) return@block
                    lastPercent = percent
                    _uiState.update {
                        it.copy(progress = Progress.Determinate(done.toFloat() / total))
                    }
                }
            }
        } finally {
            _uiState.update { it.copy(progress = null) }
        }
    }

    private fun onBulkDeleteNote() {
        val networks = state.value.selectedNetworks.filter { it.note != null }
        _uiState.update { it.copy(dialog = null) }
        viewModelScope.launch {
            wifiRepository.clearNotes(networks)
            _uiState.update { it.copy(selection = emptySet(), selectionMode = false) }
            _event.send(
                Event.ShowMessage(
                    UiText.PluralResource(R.plurals.notes_deleted, networks.size, networks.size),
                ),
            )
        }
    }

    private fun onRefresh() {
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            try {
                if (!wifiRepository.refresh()) return@launch
                _event.send(Event.ShowMessage(UiText.StringResource(R.string.refresh_success)))
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    private fun onFilterToggled(filter: Filter) {
        _uiState.update {
            it.copy(
                filters =
                    if (filter in it.filters) {
                        it.filters - filter
                    } else {
                        it.filters + filter
                    },
            )
        }
    }

    private fun onResetSortFilter() {
        _uiState.update {
            val default = State()
            it.copy(
                filters = default.filters,
                sortBy = default.sortBy,
                sortAscending = default.sortAscending,
            )
        }
    }

    private fun onDeleteNote(network: WifiNetwork) {
        viewModelScope.launch {
            wifiRepository.updateNote(network.ssid, network.password, null)
            _event.send(Event.ShowMessage(UiText.StringResource(R.string.note_deleted)))
        }
    }

    private fun onDisconnect() {
        viewModelScope.launch {
            val status = state.value.connectionStatus
            if (status is WifiConnectionStatus.Connected) {
                if (!wifiRepository.disconnect()) return@launch
                _event.send(
                    Event.ShowMessage(
                        UiText.StringResource(R.string.disconnected_from_message, status.ssid),
                    ),
                )
            }
        }
    }

    private fun onConnect(network: WifiNetwork) {
        if (wifiRepository.connectingNetwork.value != null) return
        viewModelScope.launch {
            _event.send(
                Event.ShowMessage(
                    UiText.StringResource(R.string.connecting_to_message, network.ssid),
                ),
            )

            val connected = wifiRepository.connect(network)

            _event.send(
                Event.ShowMessage(
                    UiText.StringResource(
                        if (connected) R.string.connected_to_message
                        else R.string.connect_failed_message,
                        network.ssid,
                    ),
                ),
            )
        }
    }

    private fun onForget(network: WifiNetwork, removeFromApp: Boolean) {
        viewModelScope.launch {
            wifiRepository.forgetNetwork(network, removeFromApp)
            _event.send(
                Event.ShowMessage(UiText.StringResource(R.string.forgot_message, network.ssid)),
            )
        }
    }

    private fun onShowExportDialog() {
        viewModelScope.launch {
            val count = wifiRepository.getNetworkCount()
            if (count == 0) {
                _event.send(Event.ShowMessage(UiText.StringResource(R.string.no_network_to_export)))
                return@launch
            }
            _uiState.update { it.copy(dialog = Dialog.Export(selectedOnly = false)) }
        }
    }

    private fun onExportNetworks(option: ExportOption, password: String) {
        val selectedNetworks =
            state.value.selectedNetworks.takeIf {
                val dialog = _uiState.value.dialog
                dialog is Dialog.Export && dialog.selectedOnly
            }
        _uiState.update { it.copy(dialog = null) }
        viewModelScope.launch {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
            val file =
                FileKit.openFileSaver(
                    suggestedName = "WiFi_${LocalDateTime.now().format(formatter)}",
                    defaultExtension = option.getFileExtension(password),
                ) ?: return@launch

            runCatching {
                    withProgress {
                        val networks =
                            selectedNetworks
                                ?: wifiRepository.getAllNetworksList().groupBySsidAndPassword()
                        file.write(fileRepository.encodeNetworks(networks, option, password))
                    }
                }
                .fold(
                    onSuccess = {
                        if (selectedNetworks != null) {
                            _uiState.update {
                                it.copy(selection = emptySet(), selectionMode = false)
                            }
                        }
                        _event.send(
                            Event.ShowMessage(
                                UiText.StringResource(R.string.export_networks_success),
                            ),
                        )
                    },
                    onFailure = {
                        Log.e(TAG, "Error exporting networks", it)
                        _event.send(
                            Event.ShowMessage(
                                UiText.StringResource(R.string.export_networks_failed),
                            ),
                        )
                        if (file.exists()) file.delete()
                    },
                )
        }
    }

    private fun onImportNetworks() {
        if (privilegedManager.mode.value.hasPrivilegedAccess) {
            _uiState.update { it.copy(dialog = Dialog.ImportMode) }
        } else {
            pickAndImport(toDevice = false)
        }
    }

    private fun onChooseImportMode(toDevice: Boolean) {
        _uiState.update { it.copy(dialog = null) }
        pickAndImport(toDevice)
    }

    private fun pickAndImport(toDevice: Boolean) {
        viewModelScope.launch {
            val files =
                FileKit.openFilePicker(
                        mode = FileKitMode.Multiple(),
                        type = FileKitType.File("json", "gz", "bin"),
                    )
                    ?.takeIf { it.isNotEmpty() } ?: return@launch

            val hasEncryptedFiles = files.any { it.extension.lowercase() == "bin" }
            if (hasEncryptedFiles) {
                _uiState.update { it.copy(dialog = Dialog.ImportPassword(files, toDevice)) }
                return@launch
            }

            performImport(files, password = null, toDevice = toDevice)
        }
    }

    private fun onConfirmImportWithPassword(password: String) {
        val dialog = _uiState.value.dialog as? Dialog.ImportPassword ?: return
        _uiState.update { it.copy(dialog = null) }
        performImport(dialog.files, password, dialog.toDevice)
    }

    private fun performImport(files: List<PlatformFile>, password: String?, toDevice: Boolean) {
        viewModelScope.launch {
            try {
                val result = withProgress { onProgress ->
                    val networks = fileRepository.readNetworks(files, password)
                    wifiRepository.importNetworks(networks, toDevice, onProgress)
                }
                _event.send(Event.ShowMessage(UiText.StringResource(result.messageResId)))
            } catch (e: SerializationException) {
                Log.w(TAG, "Error parsing JSON", e)
                _event.send(Event.ShowMessage(UiText.StringResource(R.string.invalid_json)))
            } catch (e: AEADBadTagException) {
                Log.w(TAG, "Decryption failed - wrong password or malformed", e)
                _event.send(Event.ShowMessage(UiText.StringResource(R.string.wrong_password)))
            } catch (e: Crypto.CorruptedFileException) {
                Log.w(TAG, "Encrypted file is corrupted", e)
                _event.send(
                    Event.ShowMessage(UiText.StringResource(R.string.encrypted_file_corrupted)),
                )
            } catch (e: Crypto.UnsupportedFormatException) {
                Log.w(TAG, "Encrypted file format is not supported", e)
                _event.send(
                    Event.ShowMessage(UiText.StringResource(R.string.encrypted_file_unsupported)),
                )
            } catch (e: Throwable) {
                Log.e(TAG, "Error importing networks", e)
                _event.send(
                    Event.ShowMessage(UiText.StringResource(R.string.import_networks_failed)),
                )
            } finally {
                wifiRepository.refresh()
            }
        }
    }

    private fun onShowForgetAllDialog() {
        if (!privilegedManager.mode.value.hasPrivilegedAccess) return
        viewModelScope.launch {
            val count = wifiRepository.getNetworkCount()
            if (count == 0) {
                _event.send(Event.ShowMessage(UiText.StringResource(R.string.no_network_to_forget)))
                return@launch
            }

            _uiState.update { it.copy(dialog = Dialog.ForgetAll) }
        }
    }

    private fun onForgetAllNetworks(clearCache: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(dialog = null) }

            runCatching {
                    withProgress { onProgress -> wifiRepository.forgetAll(clearCache, onProgress) }
                }
                .fold(
                    onSuccess = { forgot ->
                        if (forgot) {
                            _event.send(
                                Event.ShowMessage(UiText.StringResource(R.string.forget_success)),
                            )
                        }
                    },
                    onFailure = {
                        if (it is CancellationException) throw it
                        Log.e(TAG, "Failed to remove networks", it)
                        _event.send(
                            Event.ShowMessage(UiText.StringResource(R.string.forget_failed)),
                        )
                    },
                )
        }
    }
}
