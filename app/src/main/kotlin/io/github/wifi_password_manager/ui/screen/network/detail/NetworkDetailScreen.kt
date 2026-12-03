package io.github.wifi_password_manager.ui.screen.network.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.navigation.LocalNavBackStack
import io.github.wifi_password_manager.navigation.Route
import io.github.wifi_password_manager.ui.shared.ObserveAsEvent
import io.github.wifi_password_manager.utils.toast
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun NetworkDetailScreen(network: WifiNetwork) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val navBackStack = LocalNavBackStack.current

    val viewModel = koinViewModel<NetworkDetailViewModel> { parametersOf(network) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val connectionInfo by viewModel.connectionInfo.collectAsStateWithLifecycle()

    LifecycleStartEffect(viewModel) {
        onStopOrDispose { viewModel.onAction(NetworkDetailViewModel.Action.SaveNote) }
    }

    ObserveAsEvent(viewModel.event) { event ->
        when (event) {
            is NetworkDetailViewModel.Event.ShowMessage -> {
                context.toast(event.message.asString(resources))
            }

            is NetworkDetailViewModel.Event.NavigateBack -> {
                navBackStack.removeIf { it is Route.NetworkDetailScreen }
            }
        }
    }

    NetworkDetailView(
        state = state,
        connectionInfo = connectionInfo,
        noteState = viewModel.noteState,
        onAction = viewModel::onAction,
    )
}
