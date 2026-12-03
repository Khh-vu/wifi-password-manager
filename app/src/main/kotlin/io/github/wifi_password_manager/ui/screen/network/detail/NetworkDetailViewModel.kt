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
import kotlinx.coroutines.channels.Channel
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
    )

    sealed interface Action {
        data object SaveNote : Action

        data object Connect : Action

        data object Disconnect : Action

        data object Forget : Action
    }

    sealed interface Event {
        data class ShowMessage(val message: UiText) : Event

        data object NavigateBack : Event
    }

    private val _network = MutableStateFlow(network)
    private val _noteStatus = MutableStateFlow(NoteStatus.Idle)
    private val _isConnecting = MutableStateFlow(false)

    val state =
        combine(_network, _noteStatus, _isConnecting, privilegedManager.mode) {
                network,
                noteStatus,
                isConnecting,
                mode ->
                State(network, noteStatus, isConnecting, isCacheMode = !mode.hasPrivilegedAccess)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5.seconds),
                State(network, isCacheMode = !privilegedManager.currentMode.hasPrivilegedAccess),
            )

    val connectionInfo =
        combine(_network, wifiRepository.getConnectionInfoFlow()) { network, info ->
                info?.takeIf { network.existInSystem && network.networkId == it.networkId }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), null)

    val noteState = TextFieldState(network.note.orEmpty())

    @Volatile private var savedNote: String? = network.note

    private val _event = Channel<Event>()
    val event = _event.receiveAsFlow()

    init {
        viewModelScope.launch {
            wifiRepository.getAllNetworks().collect { networks ->
                val live =
                    networks.groupBySsidAndPassword().find {
                        it.ssid == network.ssid && it.password == network.password
                    }
                if (live == null) {
                    _event.send(Event.NavigateBack)
                    return@collect
                }
                _network.update { live }
                if (live.note != savedNote) {
                    savedNote = live.note
                    noteState.edit { replace(0, length, live.note.orEmpty()) }
                }
            }
        }

        viewModelScope.launch {
            snapshotFlow { noteState.text }
                .onEach {
                    if (it.trim().ifBlank { null } != savedNote) {
                        _noteStatus.update { NoteStatus.Saving }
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
            is Action.Forget -> onForget()
        }
    }

    private fun onConnect() {
        if (_isConnecting.value) return
        val network = _network.value
        viewModelScope.launch {
            _isConnecting.value = true
            _event.send(
                Event.ShowMessage(
                    UiText.StringResource(R.string.connecting_to_message, network.ssid),
                ),
            )
            val connected =
                try {
                    wifiRepository.connect(network)
                } finally {
                    _isConnecting.value = false
                }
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
                    UiText.StringResource(R.string.disconnected_from_message, _network.value.ssid),
                ),
            )
        }
    }

    private fun onForget() {
        val network = _network.value
        viewModelScope.launch {
            wifiRepository.forgetNetwork(network)
            _event.send(
                Event.ShowMessage(UiText.StringResource(R.string.forgot_message, network.ssid)),
            )
            _event.send(Event.NavigateBack)
        }
    }

    private fun saveNote(text: String) = applicationScope.launch {
        val note = text.trim().ifBlank { null }
        if (note == savedNote) {
            _noteStatus.update { NoteStatus.Idle }
            return@launch
        }

        val network = _network.value
        val previous = savedNote
        savedNote = note
        runCatching { wifiRepository.updateNote(network.ssid, network.password, note) }
            .onSuccess {
                _noteStatus.update {
                    if (noteState.text.trim().ifBlank { null } == savedNote) NoteStatus.Saved
                    else NoteStatus.Saving
                }
            }
            .onFailure {
                Log.e(TAG, "Failed to update note", it)
                savedNote = previous
                _noteStatus.update { NoteStatus.Idle }
                _event.trySend(
                    Event.ShowMessage(UiText.StringResource(R.string.note_save_failed)),
                )
            }
    }
}
