package io.github.wifi_password_manager.ui.screen.network.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonShapes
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
import io.github.wifi_password_manager.ui.theme.ThemeWrapper

@Composable
fun NetworkActions(
    modifier: Modifier = Modifier,
    connected: Boolean,
    isConnecting: Boolean,
    isCacheMode: Boolean,
    onForget: () -> Unit,
    onShowQr: () -> Unit,
    onAction: (NetworkDetailViewModel.Action) -> Unit,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        if (!isCacheMode) {
            ActionButton(
                modifier = Modifier.weight(1f),
                onClick = onForget,
                shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                imageVector = Delete,
                label = stringResource(R.string.forget_action),
            )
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
                shapes = ButtonGroupDefaults.connectedMiddleButtonShapes(),
                imageVector = if (connected) Close else Wifi,
                label =
                    stringResource(
                        if (connected) R.string.disconnect_action else R.string.connect_action,
                    ),
            )
        }
        if (isCacheMode) Spacer(Modifier.weight(1f))
        ActionButton(
            modifier = Modifier.weight(1f),
            onClick = onShowQr,
            shapes =
                if (isCacheMode) {
                    ButtonGroupDefaults.connectedMiddleButtonShapes()
                } else {
                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                },
            imageVector = QrCode2,
            label = stringResource(R.string.share),
        )
        if (isCacheMode) Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun ActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    shapes: ToggleButtonShapes,
    imageVector: ImageVector,
    label: String,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shapes =
            ButtonDefaults.shapes(
                shape = shapes.shape,
                pressedShape = shapes.pressedShape,
            ),
        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(imageVector = imageVector, contentDescription = null)
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun ConnectedNetworkActionsPreview() {
    NetworkActions(
        connected = true,
        isConnecting = false,
        isCacheMode = false,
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
        isCacheMode = false,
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
        isCacheMode = true,
        onForget = {},
        onShowQr = {},
        onAction = {},
    )
}
