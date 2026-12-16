package io.github.wifi_password_manager.ui.shared

import android.content.ClipData
import android.content.ClipDescription
import android.os.Build
import android.os.PersistableBundle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.ui.LocalSettings
import io.github.wifi_password_manager.ui.icons.ContentCopy
import io.github.wifi_password_manager.ui.preview.mockWifiNetworks
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import kotlinx.coroutines.launch

private fun WifiNetwork.passwordClipEntry(isSensitive: Boolean = true): ClipEntry {
    val clipData = ClipData.newPlainText(ssid, password)
    if (isSensitive) {
        clipData.description.extras =
            PersistableBundle().apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                } else {
                    putBoolean("android.content.extra.IS_SENSITIVE", true)
                }
            }
    }
    return clipData.toClipEntry()
}

@Composable
fun PasswordItem(
    modifier: Modifier = Modifier,
    network: WifiNetwork,
    connected: Boolean,
    colors: ListItemColors,
    shapes: ListItemShapes = ListItemDefaults.shapes(),
    showLabel: Boolean = true,
) {
    val plaintextPasswords = LocalSettings.current.plaintextPasswords
    var obscured by retain { mutableStateOf(!plaintextPasswords) }

    val trailingContent =
        @Composable {
            val clipboard = LocalClipboard.current
            val scope = rememberCoroutineScope()

            Button(
                onClick = {
                    scope.launch { clipboard.setClipEntry(network.passwordClipEntry(obscured)) }
                },
                shapes = ButtonDefaults.shapes(),
                colors =
                    if (connected) {
                        ButtonDefaults.elevatedButtonColors()
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                elevation =
                    if (connected) {
                        ButtonDefaults.elevatedButtonElevation()
                    } else {
                        ButtonDefaults.buttonElevation()
                    },
            ) {
                Icon(
                    imageVector = ContentCopy,
                    contentDescription = stringResource(R.string.copy_description),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.copy_action))
            }
        }

    val passwordText =
        @Composable {
            if (network.password.isNotEmpty()) {
                Text(
                    text =
                        if (obscured) {
                            stringResource(R.string.password_mask_character)
                                .repeat(network.password.length)
                        } else {
                            network.password
                        },
                    modifier =
                        Modifier.clickable(enabled = !plaintextPasswords) { obscured = !obscured },
                    letterSpacing = if (obscured) 2.sp else TextUnit.Unspecified,
                )
            } else {
                Text(text = stringResource(R.string.no_password))
            }
        }

    if (showLabel) {
        ListItem(
            modifier = modifier,
            supportingContent = passwordText,
            trailingContent = trailingContent.takeIf { network.password.isNotEmpty() },
            shapes = shapes,
            colors = colors,
        ) {
            Text(
                text = stringResource(R.string.password_label),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    } else {
        ListItem(
            modifier = modifier,
            trailingContent = trailingContent.takeIf { network.password.isNotEmpty() },
            shapes = shapes,
            colors = colors,
        ) {
            passwordText()
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun PasswordItemPreview() {
    PasswordItem(
        network = mockWifiNetworks.first { it.password.isNotEmpty() },
        connected = false,
        colors = ListItemDefaults.colors(),
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun ConnectedPasswordItemPreview() {
    PasswordItem(
        network = mockWifiNetworks.first { it.password.isNotEmpty() },
        connected = true,
        colors = ListItemDefaults.colors(),
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun NoLabelPasswordItemPreview() {
    PasswordItem(
        network = mockWifiNetworks.first { it.password.isNotEmpty() },
        connected = false,
        colors = ListItemDefaults.colors(),
        showLabel = false,
    )
}
