package io.github.wifi_password_manager.ui.screen.integration

import androidx.compose.runtime.Composable
import io.github.wifi_password_manager.ui.LocalSettings
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ExportWifiSetupScreen() {
    val viewModel = koinViewModel<IntegrationSetupViewModel>()
    val settings = LocalSettings.current

    ExportWifiSetupView(
        token = settings.receiverToken.takeIf { settings.requireReceiverToken },
        onRegenerateToken = {
            viewModel.onAction(IntegrationSetupViewModel.Action.RegenerateToken)
        },
    )
}
