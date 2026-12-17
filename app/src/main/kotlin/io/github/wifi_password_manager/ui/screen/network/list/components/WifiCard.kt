package io.github.wifi_password_manager.ui.screen.network.list.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.WifiConnectionStatus
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.navigation.LocalNavBackStack
import io.github.wifi_password_manager.navigation.openNetworkDetail
import io.github.wifi_password_manager.ui.icons.MoreVert
import io.github.wifi_password_manager.ui.preview.mockWifiNetworks
import io.github.wifi_password_manager.ui.screen.network.list.NetworkListViewModel
import io.github.wifi_password_manager.ui.shared.ForgetNetworkDialog
import io.github.wifi_password_manager.ui.shared.PasswordItem
import io.github.wifi_password_manager.ui.shared.TooltipIconButton
import io.github.wifi_password_manager.ui.shared.WifiQRDialog
import io.github.wifi_password_manager.ui.theme.SurfaceWrapper

private sealed interface OptionState {
    data object WifiQR : OptionState

    data object ForgetConfirm : OptionState
}

@Composable
fun WifiCard(
    modifier: Modifier = Modifier,
    network: WifiNetwork,
    connectionStatus: WifiConnectionStatus,
    isCacheMode: Boolean = false,
    expanded: Boolean = false,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onAction: (NetworkListViewModel.Action) -> Unit,
) {
    val navBackStack = LocalNavBackStack.current
    var optionState by remember { mutableStateOf<OptionState?>(null) }
    val connected =
        connectionStatus is WifiConnectionStatus.Connected && connectionStatus.matches(network)
    val contentColor =
        when {
            selected -> MaterialTheme.colorScheme.onTertiaryContainer
            connected -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> ListItemDefaults.colors().supportingContentColor
        }

    val itemColors =
        if (connected || selected) {
            ListItemDefaults.colors(
                containerColor = Color.Transparent,
                headlineColor = contentColor,
                leadingIconColor = contentColor,
                overlineColor = contentColor,
                supportingColor = contentColor,
                trailingIconColor = contentColor,
            )
        } else {
            ListItemDefaults.colors(containerColor = Color.Transparent)
        }

    Card(
        modifier =
            modifier
                .clip(CardDefaults.shape)
                .combinedClickable(
                    onClick = {
                        if (selectionMode) {
                            onAction(NetworkListViewModel.Action.ToggleSelection(network))
                        } else {
                            navBackStack.openNetworkDetail(network)
                        }
                    },
                    onLongClick = {
                        onAction(NetworkListViewModel.Action.ToggleSelection(network))
                    },
                )
                .semantics { if (selectionMode) this.selected = selected },
        colors =
            when {
                selected ->
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    )
                connected ->
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    )
                else -> CardDefaults.cardColors()
            },
    ) {
        SSIDItem(
            network = network,
            connectionStatus = connectionStatus,
            isCacheMode = isCacheMode,
            selectionMode = selectionMode,
            colors = itemColors,
            onOptionStateChange = { optionState = it },
            onAction = onAction,
        )

        if (network.password.isNotEmpty() || expanded) {
            Separator(color = contentColor)
            PasswordItem(network = network, connected = connected || selected, colors = itemColors)
        }

        if (network.note != null) {
            Separator(color = contentColor)
            NoteItem(
                network = network,
                colors = itemColors,
            )
        }
    }

    when (optionState) {
        OptionState.WifiQR -> {
            WifiQRDialog(network = network, onDismiss = { optionState = null })
        }

        OptionState.ForgetConfirm -> {
            ForgetNetworkDialog(
                network = network,
                onDismiss = { optionState = null },
                onConfirm = {
                    optionState = null
                    onAction(NetworkListViewModel.Action.Forget(network, it))
                },
            )
        }

        null -> Unit
    }
}

@Composable
private fun Separator(modifier: Modifier = Modifier, color: Color) {
    HorizontalDivider(modifier = modifier.padding(horizontal = 16.dp), color = color)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SSIDItem(
    modifier: Modifier = Modifier,
    network: WifiNetwork,
    connectionStatus: WifiConnectionStatus,
    isCacheMode: Boolean = false,
    selectionMode: Boolean = false,
    colors: ListItemColors,
    onOptionStateChange: (OptionState?) -> Unit,
    onAction: (NetworkListViewModel.Action) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    ListItem(
        modifier = modifier,
        supportingContent = {
            Text(
                text =
                    when (connectionStatus) {
                        is WifiConnectionStatus.Connecting if connectionStatus.matches(network) -> {
                            stringResource(R.string.connecting_status)
                        }

                        else -> network.securityLabel
                    },
            )
        },
        trailingContent = {
            if (!selectionMode) {
                TooltipIconButton(
                    onClick = { expanded = true },
                    imageVector = MoreVert,
                    tooltip = stringResource(R.string.more_options),
                    positioning = TooltipAnchorPosition.Below,
                )

                WifiCardDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    network = network,
                    connectionStatus = connectionStatus,
                    isCacheMode = isCacheMode,
                    onShowWifiQrRequest = { onOptionStateChange(OptionState.WifiQR) },
                    onForgetRequest = { onOptionStateChange(OptionState.ForgetConfirm) },
                    onAction = onAction,
                )
            }
        },
        colors = colors,
    ) {
        Text(
            text = network.ssid,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NoteItem(
    modifier: Modifier = Modifier,
    network: WifiNetwork,
    colors: ListItemColors,
) {
    ListItem(
        modifier = modifier,
        supportingContent = {
            Text(text = network.note.orEmpty(), maxLines = 3, overflow = TextOverflow.Ellipsis)
        },
        colors = colors,
    ) {
        Text(
            text = stringResource(R.string.note_label),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun WifiCardPreview() {
    LazyColumn(
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(mockWifiNetworks) { index, network ->
            WifiCard(
                network = network,
                connectionStatus =
                    if (index == 0) {
                        WifiConnectionStatus.Connected(network.ssid, network.password)
                    } else {
                        WifiConnectionStatus.Disconnected
                    },
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun ConnectingWifiCardPreview() {
    LazyColumn(
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(mockWifiNetworks) { index, network ->
            WifiCard(
                network = network,
                connectionStatus =
                    if (index == 0) {
                        WifiConnectionStatus.Connecting(network.ssid, network.password)
                    } else {
                        WifiConnectionStatus.Disconnected
                    },
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun ExpandedWifiCardPreview() {
    LazyColumn(
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(mockWifiNetworks) { index, network ->
            WifiCard(
                network = network,
                connectionStatus =
                    if (index == 0) {
                        WifiConnectionStatus.Connected(network.ssid, network.password)
                    } else {
                        WifiConnectionStatus.Disconnected
                    },
                expanded = true,
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun SelectedWifiCardPreview() {
    LazyColumn(
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(mockWifiNetworks) { index, network ->
            WifiCard(
                network = network,
                connectionStatus = WifiConnectionStatus.Disconnected,
                selectionMode = true,
                selected = index % 2 == 0,
                onAction = {},
            )
        }
    }
}
