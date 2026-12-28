package io.github.wifi_password_manager.ui.screen.memberinspector

import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.exists
import io.github.vinceglb.filekit.writeString
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.Member
import io.github.wifi_password_manager.domain.model.MemberInspectorExport
import io.github.wifi_password_manager.utils.UiText
import java.lang.reflect.Array as ReflectArray
import java.lang.reflect.Constructor
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.util.BitSet
import kotlin.reflect.KClass
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.lsposed.hiddenapibypass.HiddenApiBypass

@OptIn(FlowPreview::class)
class MemberInspectorViewModel(
    private val forClass: KClass<*>,
    private val json: Json,
) : ViewModel() {
    companion object {
        private const val TAG = "MemberInspectorViewModel"
    }

    enum class Section(@StringRes val labelResId: Int) {
        METHODS(R.string.member_inspector_methods),
        INSTANCE_FIELDS(R.string.member_inspector_instance_fields),
        STATIC_FIELDS(R.string.member_inspector_static_fields),
    }

    @Immutable
    data class State(
        val members: Map<Section, List<Member>> = emptyMap(),
        val isExporting: Boolean = false,
        val showingSearch: Boolean = false,
    )

    sealed interface Action {
        data object ExportMembers : Action

        data object ToggleSearch : Action
    }

    sealed interface Event {
        data class ShowMessage(val message: UiText) : Event
    }

    private val methods =
        viewModelScope.async(Dispatchers.Default) {
            HiddenApiBypass.getDeclaredMethods(forClass.java)
                .filterNot {
                    it.isSynthetic ||
                        (it is Constructor<*> && Modifier.isStatic(it.modifiers)) ||
                        it.name in
                            setOf(
                                "writeToParcel",
                                "describeContents",
                                "toString",
                                "equals",
                                "hashCode",
                            )
                }
                .map { Member(name = it.name, signature = it.toGenericString()) }
        }

    private val instanceFields =
        viewModelScope.async(Dispatchers.Default) {
            val instance = runCatching {
                forClass.java.getDeclaredConstructor().newInstance()
            }
                .onFailure { Log.w(TAG, "Cannot create ${forClass.simpleName} instance", it) }
                .getOrNull()
            HiddenApiBypass.getInstanceFields(forClass.java).map {
                Member(
                    name = it.name,
                    signature = it.toGenericString(),
                    value = instance?.let { receiver -> it.readValue(receiver) },
                )
            }
        }

    private val staticFields =
        viewModelScope.async(Dispatchers.Default) {
            HiddenApiBypass.getStaticFields(forClass.java)
                .filterNot { it.isSynthetic || it.name in setOf("CREATOR", "TAG") }
                .map {
                    Member(
                        name = it.name,
                        signature = it.toGenericString(),
                        value = it.readValue(null),
                    )
                }
        }

    private val _isExporting = MutableStateFlow(false)
    private val _showingSearch = MutableStateFlow(false)
    private val _members = snapshotFlow {
        searchState.text
    }
        .debounce(200.milliseconds)
        .distinctUntilChanged()
        .map { searchText ->
            val query = searchText.trim()
            mapOf(
                    Section.METHODS to methods.await(),
                    Section.INSTANCE_FIELDS to instanceFields.await(),
                    Section.STATIC_FIELDS to staticFields.await(),
                )
                .mapValues { [_, members] ->
                    if (query.isBlank()) {
                        members
                    } else {
                        members.filter { [_, signature] ->
                            signature.contains(query, ignoreCase = true)
                        }
                    }
                }
        }

    val state: StateFlow<State> =
        combine(
                _members,
                _isExporting,
                _showingSearch,
            ) { members, isExporting, showingSearch ->
                State(
                    members = members,
                    isExporting = isExporting,
                    showingSearch = showingSearch,
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5.seconds),
                initialValue = State(),
            )
    val searchState = TextFieldState()

    private val _event = Channel<Event>()
    val event = _event.receiveAsFlow()

    fun onAction(action: Action) {
        when (action) {
            is Action.ExportMembers -> onExportMembers()
            is Action.ToggleSearch -> onToggleSearch()
        }
    }

    private fun Field.readValue(receiver: Any?): String? = runCatching {
        isAccessible = true
        get(receiver)?.toDisplayString()
    }
        .onFailure { Log.w(TAG, "Cannot read field $name", it) }
        .getOrNull()

    private fun Any?.toDisplayString(): String =
        when (this) {
            null,
            is Number,
            is Boolean,
            is Char,
            is CharSequence,
            is Enum<*>,
            is BitSet -> toString()
            is Collection<*> -> map { it.toDisplayString() }.toString()
            else ->
                if (javaClass.isArray) {
                    List(ReflectArray.getLength(this)) { ReflectArray.get(this, it) }
                        .toDisplayString()
                } else {
                    "<${javaClass.simpleName}>"
                }
        }

    private fun Member.exportString() = value?.let { "$signature = $it" } ?: signature

    private fun onToggleSearch() {
        _showingSearch.update { !it }
        searchState.clearText()
    }

    private fun onExportMembers() {
        viewModelScope.launch {
            val file =
                FileKit.openFileSaver(
                    suggestedName = "${forClass.simpleName}_members",
                    defaultExtension = "json",
                ) ?: return@launch

            _isExporting.update { true }

            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val data =
                        MemberInspectorExport(
                            methods = methods.await().map { it.signature },
                            instanceFields = instanceFields.await().map { it.exportString() },
                            staticFields = staticFields.await().map { it.exportString() },
                        )
                    val jsonString = json.encodeToString(data)
                    file.writeString(jsonString)
                }
            }

            result.fold(
                onSuccess = {
                    _event.send(
                        Event.ShowMessage(UiText.StringResource(R.string.export_members_success)),
                    )
                },
                onFailure = {
                    Log.e(TAG, "Error exporting members", it)
                    _event.send(
                        Event.ShowMessage(UiText.StringResource(R.string.export_members_failed)),
                    )
                    if (file.exists()) file.delete()
                },
            )

            _isExporting.update { false }
        }
    }
}
