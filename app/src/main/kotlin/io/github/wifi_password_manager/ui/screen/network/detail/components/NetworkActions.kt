package io.github.wifi_password_manager.ui.screen.network.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.ui.icons.Close
import io.github.wifi_password_manager.ui.icons.Delete
import io.github.wifi_password_manager.ui.icons.QrCode2
import io.github.wifi_password_manager.ui.icons.Wifi
import io.github.wifi_password_manager.ui.screen.network.detail.NetworkDetailViewModel
import io.github.wifi_password_manager.ui.shared.TooltipIconButton
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import io.github.wifi_password_manager.utils.AvailableActions

@Composable
fun NetworkActions(
    modifier: Modifier = Modifier,
    connected: Boolean,
    isConnecting: Boolean,
    actions: AvailableActions,
    onForget: () -> Unit,
    onShowQr: () -> Unit,
    onAction: (NetworkDetailViewModel.Action) -> Unit,
) {
    Row(modifier = modifier) {
        if (actions.forget) {
            ActionButton(
                modifier = Modifier.weight(1f),
                onClick = onForget,
                imageVector = Delete,
                label = stringResource(R.string.forget_action),
            )
        }
        if (actions.connect) {
            ActionButton(
                modifier = Modifier.weight(1f),
                onClick = {
                    if (connected) {
                        onAction(NetworkDetailViewModel.Action.Disconnect)
                    } else {
                        onAction(NetworkDetailViewModel.Action.Connect)
                    }
                },
                enabled = !isConnecting,
                imageVector = if (connected) Close else Wifi,
                label =
                    stringResource(
                        if (connected) R.string.disconnect_action else R.string.connect_action,
                    ),
            )
        }
        if (actions.share) {
            ActionButton(
                modifier = Modifier.weight(1f),
                onClick = onShowQr,
                imageVector = QrCode2,
                label = stringResource(R.string.share),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    imageVector: ImageVector,
    label: String,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TooltipIconButton(
            modifier = Modifier.size(width = 72.dp, height = 56.dp),
            onClick = onClick,
            enabled = enabled,
            colors = IconButtonDefaults.filledTonalIconButtonColors(),
            imageVector = imageVector,
            tooltip = label,
            positioning = TooltipAnchorPosition.Above,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun ConnectedNetworkActionsPreview() {
    NetworkActions(
        connected = true,
        isConnecting = false,
        actions = AvailableActions(forget = true, connect = true, share = true),
        onForget = {},
        onShowQr = {},
        onAction = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun DisconnectedNetworkActionsPreview() {
    NetworkActions(
        connected = false,
        isConnecting = false,
        actions = AvailableActions(forget = true, connect = true, share = true),
        onForget = {},
        onShowQr = {},
        onAction = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun CacheModeNetworkActionsPreview() {
    NetworkActions(
        connected = false,
        isConnecting = false,
        actions = AvailableActions(forget = false, connect = false, share = true),
        onForget = {},
        onShowQr = {},
        onAction = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun CacheModeAppOnlyNetworkActionsPreview() {
    NetworkActions(
        connected = false,
        isConnecting = false,
        actions = AvailableActions(forget = true, connect = false, share = true),
        onForget = {},
        onShowQr = {},
        onAction = {},
    )
}
