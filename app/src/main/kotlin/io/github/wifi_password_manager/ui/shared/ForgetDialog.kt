package io.github.wifi_password_manager.ui.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.icons.Warning
import io.github.wifi_password_manager.ui.theme.SurfaceWrapper
import io.github.wifi_password_manager.utils.MOCK

@Composable
fun ForgetAllDialog(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onConfirm: (Boolean) -> Unit,
) {
    ForgetDialog(
        modifier = modifier,
        title = stringResource(R.string.forget_all_confirmation_title),
        message = stringResource(R.string.forget_all_removed_from_device),
        removeFromAppMessage = stringResource(R.string.forget_all_removed_from_device_and_app),
        onDismiss = onDismiss,
        onConfirm = onConfirm,
    )
}

@Composable
fun ForgetNetworkDialog(
    modifier: Modifier = Modifier,
    network: WifiNetwork,
    onDismiss: () -> Unit,
    onConfirm: (Boolean) -> Unit,
) {
    val title = stringResource(R.string.forget_confirmation_title)
    if (network.existInSystem) {
        ForgetDialog(
            modifier = modifier,
            title = title,
            message = stringResource(R.string.forget_removed_from_device, network.ssid),
            removeFromAppMessage =
                stringResource(R.string.forget_removed_from_device_and_app, network.ssid),
            onDismiss = onDismiss,
            onConfirm = onConfirm,
        )
    } else {
        ForgetDialog(
            modifier = modifier,
            title = title,
            message = stringResource(R.string.forget_removed_from_app, network.ssid),
            removeFromAppMessage = null,
            onDismiss = onDismiss,
            onConfirm = { onConfirm(true) },
        )
    }
}

@Composable
fun ForgetDialog(
    modifier: Modifier = Modifier,
    title: String,
    message: String,
    removeFromAppMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (Boolean) -> Unit,
) {
    var removeFromApp by retain { mutableStateOf(false) }

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Warning,
                contentDescription = stringResource(R.string.warning),
            )
        },
        title = { Text(text = title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text =
                        if (removeFromApp && removeFromAppMessage != null) removeFromAppMessage
                        else message,
                )

                if (removeFromAppMessage != null) {
                    ListItem(
                        onClick = { removeFromApp = !removeFromApp },
                        trailingContent = {
                            Switch(
                                checked = removeFromApp,
                                onCheckedChange = { removeFromApp = it },
                            )
                        },
                        contentPadding = PaddingValues.Zero,
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.also_remove_from_app))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(removeFromApp) },
                shapes = ButtonDefaults.shapes(),
                colors =
                    ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(text = stringResource(R.string.forget_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun ForgetAllDialogPreview() {
    ForgetAllDialog(onDismiss = {}, onConfirm = {})
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun ForgetNetworkDialogPreview() {
    ForgetNetworkDialog(
        network = WifiNetwork.MOCK.random().copy(existInSystem = true),
        onDismiss = {},
        onConfirm = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun AppOnlyForgetNetworkDialogPreview() {
    ForgetNetworkDialog(
        network = WifiNetwork.MOCK.random().copy(existInSystem = false),
        onDismiss = {},
        onConfirm = {},
    )
}
