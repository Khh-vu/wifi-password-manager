package io.github.wifi_password_manager.ui.screen.memberinspector

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.wifi_password_manager.ui.shared.ObserveAsEvent
import io.github.wifi_password_manager.utils.toast
import kotlin.reflect.KClass
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MemberInspectorScreen(forClass: KClass<*>) {
    val context = LocalContext.current
    val resources = LocalResources.current

    val viewModel = koinViewModel<MemberInspectorViewModel> { parametersOf(forClass) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvent(viewModel.event) { event ->
        when (event) {
            is MemberInspectorViewModel.Event.ShowMessage -> {
                context.toast(event.message.asString(resources))
            }
        }
    }

    MemberInspectorView(
        state = state,
        searchState = viewModel.searchState,
        onAction = viewModel::onAction,
    )
}
