package io.github.wifi_password_manager.ui.screen.integration

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.receivers.ExportWifiReceiver
import io.github.wifi_password_manager.ui.screen.integration.components.IntegrationSetupView
import io.github.wifi_password_manager.ui.screen.integration.components.SetupExtra
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import io.github.wifi_password_manager.utils.Token

@Composable
fun ExportWifiSetupView(token: String?, onRegenerateToken: () -> Unit) {
    IntegrationSetupView(
        action = ExportWifiReceiver.ACTION_EXPORT_WIFI,
        receiverClass = ExportWifiReceiver::class,
        token = token,
        onRegenerateToken = onRegenerateToken,
        extras =
            listOf(
                SetupExtra(
                    key = ExportWifiReceiver.EXTRA_FORMAT,
                    description = stringResource(R.string.export_wifi_extra_format_hint),
                ),
                SetupExtra(
                    key = ExportWifiReceiver.EXTRA_PASSWORD,
                    description = stringResource(R.string.export_wifi_extra_password_hint),
                ),
                SetupExtra(
                    key = ExportWifiReceiver.EXTRA_FILE_NAME,
                    description = stringResource(R.string.export_wifi_extra_filename_hint),
                ),
            ),
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun ExportWifiSetupViewPreview() {
    ExportWifiSetupView(token = Token.generateToken(), onRegenerateToken = {})
}
