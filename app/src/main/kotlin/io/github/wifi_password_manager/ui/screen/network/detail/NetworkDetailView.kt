package io.github.wifi_password_manager.ui.screen.network.detail

import android.content.ClipData
import android.os.Build
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.ConnectionInfo
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.navigation.LocalBackButtonVisibility
import io.github.wifi_password_manager.navigation.LocalNavBackStack
import io.github.wifi_password_manager.navigation.Route
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.icons.Close
import io.github.wifi_password_manager.ui.icons.History
import io.github.wifi_password_manager.ui.icons.Info
import io.github.wifi_password_manager.ui.icons.Lock
import io.github.wifi_password_manager.ui.icons.Tune
import io.github.wifi_password_manager.ui.icons.Wifi
import io.github.wifi_password_manager.ui.screen.network.detail.components.NetworkActions
import io.github.wifi_password_manager.ui.shared.BackButton
import io.github.wifi_password_manager.ui.shared.GroupedSection
import io.github.wifi_password_manager.ui.shared.GroupedSectionItemDivider
import io.github.wifi_password_manager.ui.shared.PasswordItem
import io.github.wifi_password_manager.ui.shared.TooltipIconButton
import io.github.wifi_password_manager.ui.shared.WarningConfirmDialog
import io.github.wifi_password_manager.ui.shared.WifiQRDialog
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import io.github.wifi_password_manager.utils.MOCK
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkDetailView(
    state: NetworkDetailViewModel.State,
    connectionInfo: ConnectionInfo?,
    noteState: TextFieldState,
    onAction: (NetworkDetailViewModel.Action) -> Unit,
) {
    val resources = LocalResources.current
    val navBackStack = LocalNavBackStack.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val locale = LocalConfiguration.current.locales[0] ?: LocalLocale.current.platformLocale

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val dateFormat =
        remember(locale) {
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
        }

    val network = state.shown
    var showQr by retain { mutableStateOf(false) }
    var showForgetConfirm by retain { mutableStateOf(false) }

    Scaffold(
        modifier =
            Modifier.imePadding().nestedScroll(scrollBehavior.nestedScrollConnection).pointerInput(
                Unit,
            ) {
                detectTapGestures {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }
            },
        topBar = {
            TopAppBar(
                title = {
                    Text(text = network.ssid, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                subtitle = { Text(text = network.securityLabel) },
                navigationIcon = {
                    if (LocalBackButtonVisibility.current) {
                        BackButton()
                    }
                },
                actions = {
                    if (!LocalBackButtonVisibility.current) {
                        TooltipIconButton(
                            onClick = { navBackStack.removeIf { it is Route.NetworkDetailScreen } },
                            imageVector = Close,
                            tooltip = stringResource(R.string.close),
                            positioning = TooltipAnchorPosition.Below,
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val unknown = stringResource(R.string.unknown)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding + PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!network.existInSystem) {
                item {
                    Card(
                        colors =
                            CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            ),
                    ) {
                        val contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ListItem(
                            leadingContent = {
                                Icon(imageVector = Info, contentDescription = null)
                            },
                            supportingContent = {
                                Text(text = stringResource(R.string.network_app_only_description))
                            },
                            verticalAlignment = Alignment.CenterVertically,
                            shapes = UiConfig.listItemShapes(),
                            colors =
                                ListItemDefaults.colors(
                                    containerColor = Color.Transparent,
                                    headlineColor = contentColor,
                                    leadingIconColor = contentColor,
                                    overlineColor = contentColor,
                                    supportingColor = contentColor,
                                    trailingIconColor = contentColor,
                                ),
                        ) {
                            Text(text = stringResource(R.string.filter_app_only))
                        }
                    }
                }
            }

            item {
                NetworkActions(
                    connected = connectionInfo != null,
                    isConnecting = state.isConnecting,
                    isCacheMode = state.isCacheMode,
                    onForget = { showForgetConfirm = true },
                    onShowQr = { showQr = true },
                    onAction = onAction,
                )
            }

            if (network.securityType.none { it in WifiNetwork.SecurityType.withoutPassword }) {
                item {
                    GroupedSection(
                        imageVector = Lock,
                        title = stringResource(R.string.password_label),
                    ) {
                        PasswordItem(
                            network = network,
                            connected = false,
                            shapes = UiConfig.listItemShapes(),
                            colors = UiConfig.listItemColors(),
                            showLabel = false,
                        )
                    }
                }
            }

            if (connectionInfo != null) {
                item {
                    GroupedSection(
                        imageVector = Wifi,
                        title = stringResource(R.string.network_detail_connection),
                    ) {
                        ListItem(
                            trailingContent = {
                                Text(
                                    text =
                                        connectionInfo.rssi?.let {
                                            stringResource(R.string.network_signal_dbm, it)
                                        } ?: unknown,
                                )
                            },
                            shapes = UiConfig.listItemShapes(),
                            colors = UiConfig.listItemColors(),
                        ) {
                            Text(text = stringResource(R.string.network_signal))
                        }

                        GroupedSectionItemDivider()

                        var showGHz by retain { mutableStateOf(true) }
                        ListItem(
                            onClick = { showGHz = !showGHz },
                            trailingContent = {
                                val freq = connectionInfo.frequencyMhz
                                Text(
                                    text =
                                        when {
                                            freq == null -> unknown
                                            !showGHz -> {
                                                stringResource(
                                                    R.string.network_frequency_mhz,
                                                    freq,
                                                )
                                            }
                                            freq in 2400..2500 -> {
                                                stringResource(R.string.network_band_2_4_ghz)
                                            }
                                            freq in 4900..5900 -> {
                                                stringResource(R.string.network_band_5_ghz)
                                            }
                                            freq in 5925..7125 -> {
                                                stringResource(R.string.network_band_6_ghz)
                                            }
                                            else -> {
                                                stringResource(
                                                    R.string.network_frequency_mhz,
                                                    freq,
                                                )
                                            }
                                        },
                                )
                            },
                            shapes = UiConfig.listItemShapes(),
                            colors = UiConfig.listItemColors(),
                        ) {
                            Text(text = stringResource(R.string.network_frequency))
                        }

                        GroupedSectionItemDivider()

                        CopyableItem(
                            label = stringResource(R.string.network_bssid),
                            value = connectionInfo.bssid,
                        )
                    }
                }
            }

            item {
                val canEdit = network.existInSystem && !state.isCacheMode
                GroupedSection(
                    imageVector = Tune,
                    title = stringResource(R.string.network_detail_settings),
                ) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        ListItem(
                            onClick = {
                                onAction(
                                    NetworkDetailViewModel.Action.AutojoinToggled(
                                        !network.autojoin,
                                    ),
                                )
                            },
                            enabled = canEdit,
                            trailingContent = {
                                Switch(
                                    checked = network.autojoin,
                                    onCheckedChange = {
                                        onAction(NetworkDetailViewModel.Action.AutojoinToggled(it))
                                    },
                                    enabled = canEdit,
                                )
                            },
                            shapes = UiConfig.listItemShapes(),
                            colors = UiConfig.listItemColors(),
                        ) {
                            Text(text = stringResource(R.string.network_autojoin))
                        }
                    }

                    GroupedSectionItemDivider()

                    ListItem(
                        trailingContent = {
                            Switch(checked = network.private, onCheckedChange = null)
                        },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.network_private))
                    }

                    GroupedSectionItemDivider()

                    ListItem(
                        onClick = {
                            onAction(NetworkDetailViewModel.Action.HiddenToggled(!network.hidden))
                        },
                        enabled = canEdit,
                        trailingContent = {
                            Switch(
                                checked = network.hidden,
                                onCheckedChange = {
                                    onAction(NetworkDetailViewModel.Action.HiddenToggled(it))
                                },
                                enabled = canEdit,
                            )
                        },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.hidden_network))
                    }

                    GroupedSectionItemDivider()

                    ListItem(
                        trailingContent = {
                            Text(
                                text =
                                    WifiNetwork.MeteredOverride.fromValue(network.meteredOverride)
                                        ?.labelResId
                                        ?.let { stringResource(it) } ?: unknown,
                            )
                        },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.metered_section))
                    }

                    GroupedSectionItemDivider()

                    ListItem(
                        trailingContent = {
                            Text(
                                text =
                                    WifiNetwork.Randomization.fromValue(
                                            network.macRandomizationSetting,
                                        )
                                        ?.labelResId
                                        ?.let { stringResource(it) } ?: unknown,
                            )
                        },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.mac_randomization_section))
                    }

                    GroupedSectionItemDivider()

                    CopyableItem(
                        label = stringResource(R.string.network_randomized_mac),
                        value = network.randomizedMacAddress,
                    )
                }
            }

            item {
                GroupedSection(
                    imageVector = History,
                    title = stringResource(R.string.network_detail_history),
                ) {
                    ListItem(
                        trailingContent = {
                            Text(
                                text =
                                    network.createdAt?.let { dateFormat.format(Date(it)) }
                                        ?: unknown,
                            )
                        },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.network_created))
                    }

                    GroupedSectionItemDivider()

                    ListItem(
                        trailingContent = {
                            Text(
                                text =
                                    network.updatedAt?.let { dateFormat.format(Date(it)) }
                                        ?: unknown,
                            )
                        },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.network_updated))
                    }
                }
            }

            item {
                Column(horizontalAlignment = Alignment.End) {
                    OutlinedTextField(
                        state = noteState,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = stringResource(R.string.note_label)) },
                        placeholder = { Text(text = stringResource(R.string.note_hint)) },
                        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3),
                        supportingText = {
                            state.noteStatus.labelResId?.let { Text(text = stringResource(it)) }
                        },
                    )
                    if (noteState.text.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                val previousNote = noteState.text.toString()
                                noteState.clearText()
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result =
                                        snackbarHostState.showSnackbar(
                                            message = resources.getString(R.string.note_deleted),
                                            actionLabel = resources.getString(R.string.undo),
                                            withDismissAction = true,
                                        )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        noteState.setTextAndPlaceCursorAtEnd(previousNote)
                                    }
                                }
                            },
                        ) {
                            Text(text = stringResource(R.string.clear))
                        }
                    }
                }
            }
        }
    }

    if (showQr) {
        WifiQRDialog(network = network, onDismiss = { showQr = false })
    }

    if (showForgetConfirm) {
        WarningConfirmDialog(
            title = stringResource(R.string.forget_confirmation_title),
            message = stringResource(R.string.forget_confirmation_message, network.ssid),
            onDismiss = { showForgetConfirm = false },
            onConfirm = {
                showForgetConfirm = false
                onAction(NetworkDetailViewModel.Action.Forget)
            },
        )
    }
}

@Composable
private fun CopyableItem(label: String, value: String?) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    val trailingContent =
        @Composable {
            Text(
                text = value ?: stringResource(R.string.unknown),
                fontFamily = FontFamily.Monospace.takeIf { value != null },
            )
        }

    if (value == null) {
        ListItem(
            trailingContent = trailingContent,
            shapes = UiConfig.listItemShapes(),
            colors = UiConfig.listItemColors(),
        ) {
            Text(text = label)
        }
    } else {
        ListItem(
            onClick = {},
            onLongClick = {
                scope.launch {
                    clipboard.setClipEntry(ClipData.newPlainText(label, value).toClipEntry())
                }
            },
            trailingContent = trailingContent,
            shapes = UiConfig.listItemShapes(),
            colors = UiConfig.listItemColors(),
        ) {
            Text(text = label)
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun ConnectedNetworkDetailViewPreview() {
    val network = WifiNetwork.MOCK.random()
    NetworkDetailView(
        state = NetworkDetailViewModel.State(network),
        connectionInfo =
            ConnectionInfo(
                networkId = network.networkId,
                rssi = -55,
                frequencyMhz = 5180,
                bssid = "aa:bb:cc:dd:ee:ff",
            ),
        noteState = rememberTextFieldState(initialText = network.note.orEmpty()),
        onAction = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun SavedNetworkDetailViewPreview() {
    val network = WifiNetwork.MOCK.random().copy(existInSystem = true)
    NetworkDetailView(
        state = NetworkDetailViewModel.State(network, NetworkDetailViewModel.NoteStatus.Saved),
        connectionInfo = null,
        noteState = rememberTextFieldState(initialText = network.note.orEmpty()),
        onAction = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun AppOnlyNetworkDetailViewPreview() {
    val network = WifiNetwork.MOCK.random().copy(existInSystem = false)
    NetworkDetailView(
        state = NetworkDetailViewModel.State(network),
        connectionInfo = null,
        noteState = rememberTextFieldState(initialText = network.note.orEmpty()),
        onAction = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun CacheModeNetworkDetailViewPreview() {
    val network = WifiNetwork.MOCK.random()
    NetworkDetailView(
        state = NetworkDetailViewModel.State(network, isCacheMode = true),
        connectionInfo = null,
        noteState = rememberTextFieldState(initialText = network.note.orEmpty()),
        onAction = {},
    )
}
