package io.github.wifi_password_manager.ui.screen.integration

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import io.github.wifi_password_manager.receivers.PersistEphemeralNetworksReceiver
import io.github.wifi_password_manager.ui.screen.integration.components.IntegrationSetupView
import io.github.wifi_password_manager.ui.theme.ThemeWrapper

@Composable
fun PersistEphemeralNetworksSetupView(token: String?, onRegenerateToken: () -> Unit) {
    IntegrationSetupView(
        action = PersistEphemeralNetworksReceiver.ACTION_PERSIST_EPHEMERAL_NETWORKS,
        receiverClass = PersistEphemeralNetworksReceiver::class,
        token = token,
        onRegenerateToken = onRegenerateToken,
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun PersistEphemeralNetworksSetupViewPreview() {
    PersistEphemeralNetworksSetupView(
        token = "x7Kq2mVb9TzR4nLp0aYc8eWd3fGh6jUs1oPi5lNk-QA",
        onRegenerateToken = {},
    )
}
