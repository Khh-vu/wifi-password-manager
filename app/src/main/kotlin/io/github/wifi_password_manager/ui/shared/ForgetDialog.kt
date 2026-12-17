package io.github.wifi_password_manager.ui.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.ui.icons.Warning
import io.github.wifi_password_manager.ui.preview.mockWifiNetworks
import io.github.wifi_password_manager.ui.theme.SurfaceWrapper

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
    val deviceAndApp = stringResource(R.string.forget_removed_from_device_and_app, network.ssid)
    val canKeepInApp = network.existInSystem && !network.isEap
    ForgetDialog(
        modifier = modifier,
        title = stringResource(R.string.forget_confirmation_title),
        message =
            when {
                network.isEap -> deviceAndApp
                network.existInSystem ->
                    stringResource(R.string.forget_removed_from_device, network.ssid)
                else -> stringResource(R.string.forget_removed_from_app, network.ssid)
            },
        removeFromAppMessage = deviceAndApp.takeIf { canKeepInApp },
        onDismiss = onDismiss,
        onConfirm = { onConfirm(it || !canKeepInApp) },
    )
}

@Composable
fun ForgetNetworksDialog(
    modifier: Modifier = Modifier,
    networks: List<WifiNetwork>,
    onDismiss: () -> Unit,
    onConfirm: (Boolean) -> Unit,
) {
    val count = networks.size
    val deviceAndApp =
        pluralStringResource(R.plurals.forget_networks_removed_from_device_and_app, count, count)
    val canKeepInApp = networks.any { it.existInSystem && !it.isEap }
    ForgetDialog(
        modifier = modifier,
        title = pluralStringResource(R.plurals.forget_networks_confirmation_title, count, count),
        message =
            if (canKeepInApp) {
                pluralStringResource(R.plurals.forget_networks_removed_from_device, count, count)
            } else {
                deviceAndApp
            },
        removeFromAppMessage = deviceAndApp.takeIf { canKeepInApp },
        onDismiss = onDismiss,
        onConfirm = { onConfirm(it || !canKeepInApp) },
    )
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
                    SwitchListItem(
                        checked = removeFromApp,
                        onCheckedChange = { removeFromApp = it },
                        contentPadding = PaddingValues.Zero,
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
        network = mockWifiNetworks.first { it.existInSystem },
        onDismiss = {},
        onConfirm = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun AppOnlyForgetNetworkDialogPreview() {
    ForgetNetworkDialog(
        network = mockWifiNetworks.first { !it.existInSystem },
        onDismiss = {},
        onConfirm = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun ForgetNetworksDialogPreview() {
    ForgetNetworksDialog(networks = mockWifiNetworks, onDismiss = {}, onConfirm = {})
}
