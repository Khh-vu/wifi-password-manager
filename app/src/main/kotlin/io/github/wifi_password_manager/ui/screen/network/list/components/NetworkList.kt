package io.github.wifi_password_manager.ui.screen.network.list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import com.composeunstyled.rememberScrollbarState
import io.github.wifi_password_manager.domain.model.WifiConnectionStatus
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.ui.preview.mockWifiNetworks
import io.github.wifi_password_manager.ui.screen.network.list.NetworkListViewModel
import io.github.wifi_password_manager.ui.shared.VerticalScrollbar
import io.github.wifi_password_manager.ui.theme.SurfaceWrapper
import io.github.wifi_password_manager.utils.selectionKey

@Composable
fun NetworkList(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    toolbarPadding: PaddingValues = PaddingValues(0.dp),
    gridState: LazyGridState = rememberLazyGridState(),
    networks: List<WifiNetwork>,
    connectionStatus: WifiConnectionStatus,
    isCacheMode: Boolean = false,
    selectionMode: Boolean = false,
    selection: Set<Triple<String, String, Boolean>> = emptySet(),
    onAction: (NetworkListViewModel.Action) -> Unit,
) {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val isCompact =
        !windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
    val spacing = if (isCompact) 12.dp else 16.dp

    Box(modifier = modifier) {
        LazyVerticalGrid(
            columns =
                when {
                    isCompact -> GridCells.Fixed(1)
                    !windowSizeClass.isWidthAtLeastBreakpoint(
                        WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
                    ) -> GridCells.Fixed(2)
                    else -> GridCells.Adaptive(400.dp)
                },
            state = gridState,
            contentPadding = contentPadding + toolbarPadding + PaddingValues(spacing),
            verticalArrangement = Arrangement.spacedBy(spacing),
            horizontalArrangement = Arrangement.spacedBy(spacing),
        ) {
            items(
                items = networks,
                key = { it.selectionKey },
                contentType = { it.password.isEmpty() },
            ) { network ->
                WifiCard(
                    network = network,
                    connectionStatus = connectionStatus,
                    isCacheMode = isCacheMode,
                    expanded = !isCompact,
                    selectionMode = selectionMode,
                    selected = network.selectionKey in selection,
                    onAction = onAction,
                )
            }
        }

        VerticalScrollbar(
            modifier = Modifier.align(Alignment.TopEnd),
            scrollbarState = rememberScrollbarState(gridState),
            contentPadding = contentPadding,
        )
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun NetworkListPreview() {
    NetworkList(
        networks = mockWifiNetworks,
        connectionStatus = WifiConnectionStatus.Disconnected,
        onAction = {},
    )
}

@PreviewScreenSizes
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun AdaptiveNetworkListPreview() {
    NetworkList(
        networks = mockWifiNetworks,
        connectionStatus = WifiConnectionStatus.Disconnected,
        onAction = {},
    )
}
