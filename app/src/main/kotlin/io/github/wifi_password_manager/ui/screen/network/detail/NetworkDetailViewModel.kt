package io.github.wifi_password_manager.ui.screen.network.detail

import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.domain.repository.WifiRepository
import io.github.wifi_password_manager.manager.PrivilegedManager
import io.github.wifi_password_manager.utils.UiText
import io.github.wifi_password_manager.utils.groupBySsidAndPassword
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@OptIn(FlowPreview::class)
class NetworkDetailViewModel(
    private val wifiRepository: WifiRepository,
    privilegedManager: PrivilegedManager,
    private val applicationScope: CoroutineScope,
    network: WifiNetwork,
) : ViewModel() {
    companion object {
        private const val TAG = "NetworkDetailViewModel"
    }

    enum class NoteStatus(@StringRes val labelResId: Int?) {
        Idle(null),
        Saving(R.string.note_saving),
        Saved(R.string.note_saved),
    }

    @Immutable
    data class State(
        val network: WifiNetwork,
        val noteStatus: NoteStatus = NoteStatus.Idle,
        val isConnecting: Boolean = false,
        val isCacheMode: Boolean = false,
        val pending: WifiNetwork? = null,
    ) {
        val shown: WifiNetwork
            get() = pending ?: network
    }

    sealed interface Action {
        data object SaveNote : Action

        data object Connect : Action

        data object Disconnect : Action

        data class Forget(val removeFromApp: Boolean) : Action

        data class AutojoinToggled(val autojoin: Boolean) : Action

        data class HiddenToggled(val hidden: Boolean) : Action

        data object RefreshMacRandomization : Action
    }

    sealed interface Event {
        data class ShowMessage(val message: UiText) : Event

        data object Close : Event
    }

    private val _uiState = MutableStateFlow(State(network))

    val state =
        combine(_uiState, privilegedManager.mode, wifiRepository.connectingNetwork) {
                ui,
                mode,
                connecting ->
                ui.copy(isCacheMode = !mode.hasPrivilegedAccess, isConnecting = connecting != null)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5.seconds),
                initialValue =
                    State(
                        network,
                        isConnecting = wifiRepository.connectingNetwork.value != null,
                        isCacheMode = !privilegedManager.currentMode.hasPrivilegedAccess,
                    ),
            )

    val connectionInfo =
        combine(_uiState, wifiRepository.getConnectionInfoFlow()) { ui, info ->
                info?.takeIf { ui.network.existInSystem && ui.network.networkId == it.networkId }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5.seconds),
                initialValue = null,
            )

    val noteState = TextFieldState(network.note.orEmpty())

    @Volatile private var savedNote: String? = network.note

    private val mutex = Mutex()
    private var job: Job? = null

    private val _event = Channel<Event>()
    val event = _event.receiveAsFlow()

    init {
        viewModelScope.launch {
            wifiRepository.getAllNetworks().collect { networks ->
                val live =
                    networks.groupBySsidAndPassword().find {
                        it.ssid == network.ssid &&
                            it.password == network.password &&
                            it.isEap == network.isEap
                    }
                if (live == null) {
                    _event.send(Event.Close)
                    return@collect
                }

                _uiState.update { it.copy(network = live) }

                if (live.note != savedNote) {
                    val dirty = noteState.text.toString().trim().ifBlank { null } != savedNote
                    savedNote = live.note
                    if (!dirty) noteState.edit { replace(0, length, live.note.orEmpty()) }
                }
            }
        }

        viewModelScope.launch {
            snapshotFlow { noteState.text }
                .onEach { note ->
                    if (note.trim().ifBlank { null } != savedNote) {
                        _uiState.update { it.copy(noteStatus = NoteStatus.Saving) }
                    }
                }
                .debounce(1.seconds)
                .collect { saveNote(it.toString()).join() }
        }
    }

    fun onAction(action: Action) {
        when (action) {
            is Action.SaveNote -> saveNote(noteState.text.toString())
            is Action.Connect -> onConnect()
            is Action.Disconnect -> onDisconnect()
            is Action.Forget -> onForget(action.removeFromApp)
            is Action.AutojoinToggled -> updateNetwork { it.copy(autojoin = action.autojoin) }
            is Action.HiddenToggled -> updateNetwork { it.copy(hidden = action.hidden) }
            is Action.RefreshMacRandomization -> onRefreshMacRandomization()
        }
    }

    private fun updateNetwork(transform: (WifiNetwork) -> WifiNetwork) {
        val next = transform(_uiState.value.shown)
        _uiState.update { it.copy(pending = next) }

        job?.cancel()
        job = applicationScope.launch {
            delay(1.seconds)
            mutex.withLock {
                if (_uiState.value.pending != next) return@withLock

                val saved = runCatching {
                    withContext(NonCancellable) { wifiRepository.updateNetwork(next) }
                }
                    .onFailure { Log.e(TAG, "Failed to update network", it) }
                    .getOrDefault(false)
                _uiState.update {
                    when {
                        it.pending != next -> it
                        saved -> it.copy(network = next, pending = null)
                        else -> it.copy(pending = null)
                    }
                }
                if (!saved) {
                    _event.trySend(
                        Event.ShowMessage(
                            UiText.StringResource(R.string.network_settings_save_failed),
                        ),
                    )
                }
            }
        }
    }

    private fun onConnect() {
        if (wifiRepository.connectingNetwork.value != null) return
        val network = _uiState.value.network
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

    private fun onDisconnect() {
        viewModelScope.launch {
            if (!wifiRepository.disconnect()) return@launch
            _event.send(
                Event.ShowMessage(
                    UiText.StringResource(
                        R.string.disconnected_from_message,
                        _uiState.value.network.ssid,
                    ),
                ),
            )
        }
    }

    private fun onForget(removeFromApp: Boolean) {
        val network = _uiState.value.network
        viewModelScope.launch {
            wifiRepository.forgetNetwork(network, removeFromApp)
            _event.send(
                Event.ShowMessage(UiText.StringResource(R.string.forgot_message, network.ssid)),
            )
            _event.send(Event.Close)
        }
    }

    private fun onRefreshMacRandomization() {
        val network = _uiState.value.network
        viewModelScope.launch {
            val refreshed = runCatching {
                wifiRepository.refreshMacRandomization(network)
            }
                .onFailure { Log.e(TAG, "Failed to refresh MAC randomization", it) }
                .getOrDefault(false)
            _event.send(
                Event.ShowMessage(
                    UiText.StringResource(
                        if (refreshed) R.string.randomized_mac_refreshed
                        else R.string.randomized_mac_refresh_failed,
                    ),
                ),
            )
        }
    }

    private fun saveNote(text: String) = applicationScope.launch {
        val note = text.trim().ifBlank { null }
        if (note == savedNote) {
            _uiState.update { it.copy(noteStatus = NoteStatus.Idle) }
            return@launch
        }

        val network = _uiState.value.network
        val previous = savedNote
        savedNote = note
        runCatching { wifiRepository.updateNote(network.ssid, network.password, note) }
            .onSuccess {
                _uiState.update {
                    it.copy(
                        noteStatus =
                            if (noteState.text.trim().ifBlank { null } == savedNote) {
                                NoteStatus.Saved
                            } else {
                                NoteStatus.Saving
                            },
                    )
                }
            }
            .onFailure { e ->
                Log.e(TAG, "Failed to update note", e)
                savedNote = previous
                _uiState.update { it.copy(noteStatus = NoteStatus.Idle) }
                _event.trySend(
                    Event.ShowMessage(UiText.StringResource(R.string.note_save_failed)),
                )
            }
    }
}
