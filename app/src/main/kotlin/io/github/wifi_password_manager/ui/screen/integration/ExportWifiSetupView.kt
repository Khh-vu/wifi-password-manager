package io.github.wifi_password_manager.ui.screen.integration

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.receivers.ExportWifiReceiver
import io.github.wifi_password_manager.ui.screen.integration.components.IntegrationSetupView
import io.github.wifi_password_manager.ui.screen.integration.components.SetupInfoField
import io.github.wifi_password_manager.ui.theme.ThemeWrapper

@Composable
fun ExportWifiSetupView() {
    IntegrationSetupView(
        action = ExportWifiReceiver.ACTION_EXPORT_WIFI,
        receiverClass = ExportWifiReceiver::class,
    ) {
        // Extras
        item {
            SetupInfoField(
                label = "Extra",
                state = rememberTextFieldState(ExportWifiReceiver.EXTRA_FORMAT),
                hint = stringResource(R.string.export_wifi_extra_format_hint),
            )
        }
        item {
            SetupInfoField(
                label = "Extra",
                state = rememberTextFieldState(ExportWifiReceiver.EXTRA_PASSWORD),
                hint = stringResource(R.string.export_wifi_extra_password_hint),
            )
        }
        item {
            SetupInfoField(
                label = "Extra",
                state = rememberTextFieldState(ExportWifiReceiver.EXTRA_FILE_NAME),
                hint = stringResource(R.string.export_wifi_extra_filename_hint),
            )
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun ExportWifiSetupViewPreview() {
    ExportWifiSetupView()
}
