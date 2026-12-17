package io.github.wifi_password_manager.ui.screen.network.list.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.sp
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.navigation.LocalNavBackStack
import io.github.wifi_password_manager.navigation.Route
import io.github.wifi_password_manager.ui.LocalSettings
import io.github.wifi_password_manager.ui.icons.Close
import io.github.wifi_password_manager.ui.icons.Deselect
import io.github.wifi_password_manager.ui.icons.SelectAll
import io.github.wifi_password_manager.ui.icons.Settings
import io.github.wifi_password_manager.ui.preview.mockWifiNetworks
import io.github.wifi_password_manager.ui.screen.network.list.NetworkListViewModel
import io.github.wifi_password_manager.ui.shared.SearchBar
import io.github.wifi_password_manager.ui.shared.TooltipIconButton
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import io.github.wifi_password_manager.utils.selectionKey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkListTopBar(
    state: NetworkListViewModel.State,
    searchState: TextFieldState,
    scrollBehavior: TopAppBarScrollBehavior,
    onAction: (NetworkListViewModel.Action) -> Unit,
) {
    val navBackStack = LocalNavBackStack.current
    val searchAtBottom = LocalSettings.current.searchBarAtBottom

    val topBarColors = TopAppBarDefaults.topAppBarColors()
    val transparentColors =
        topBarColors.copy(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
        )

    Surface(
        color =
            lerp(
                topBarColors.containerColor,
                topBarColors.scrolledContainerColor,
                FastOutLinearInEasing.transform(scrollBehavior.state.overlappedFraction),
            ),
    ) {
        if (state.selectionMode) {
            SelectionTopBar(
                state = state,
                scrollBehavior = scrollBehavior,
                colors = transparentColors,
                onAction = onAction,
            )
        } else if (!state.showingSearch || !searchAtBottom) {
            AnimatedContent(
                targetState = state.showingSearch,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
            ) { showingSearch ->
                if (showingSearch) {
                    SearchBar(
                        showingSearch = state.showingSearch,
                        state = searchState,
                        onBack = { onAction(NetworkListViewModel.Action.ToggleSearch) },
                        placeholder = stringResource(R.string.search_hint),
                        actions = {
                            SortFilterButton(
                                filters = state.filters,
                                sortBy = state.sortBy,
                                sortAscending = state.sortAscending,
                                onAction = onAction,
                            )
                        },
                    )
                } else {
                    TopAppBar(
                        title = {
                            Text(
                                text =
                                    if (state.savedNetworks.isEmpty()) {
                                        stringResource(R.string.network_list_title_empty)
                                    } else {
                                        pluralStringResource(
                                            R.plurals.network_list_title,
                                            state.savedNetworks.size,
                                            state.savedNetworks.size,
                                        )
                                    },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                autoSize =
                                    TextAutoSize.StepBased(
                                        minFontSize = 16.sp,
                                        maxFontSize = LocalTextStyle.current.fontSize,
                                    ),
                            )
                        },
                        actions = {
                            TooltipIconButton(
                                onClick = { navBackStack.add(Route.SettingScreen) },
                                imageVector = Settings,
                                tooltip = stringResource(R.string.settings_title),
                                positioning = TooltipAnchorPosition.Below,
                            )
                        },
                        scrollBehavior = scrollBehavior,
                        colors = transparentColors,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectionTopBar(
    state: NetworkListViewModel.State,
    scrollBehavior: TopAppBarScrollBehavior,
    colors: TopAppBarColors,
    onAction: (NetworkListViewModel.Action) -> Unit,
) {
    val allVisibleSelected = state.savedNetworks.all { it.selectionKey in state.selection }

    TopAppBar(
        navigationIcon = {
            TooltipIconButton(
                onClick = { onAction(NetworkListViewModel.Action.ClearSelection) },
                imageVector = Close,
                tooltip = stringResource(R.string.close),
                positioning = TooltipAnchorPosition.Below,
            )
        },
        title = {
            Text(
                text =
                    pluralStringResource(
                        R.plurals.selected_count,
                        state.selection.size,
                        state.selection.size,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        actions = {
            TooltipIconButton(
                onClick = { onAction(NetworkListViewModel.Action.ToggleSelectAllVisible) },
                imageVector = if (allVisibleSelected) Deselect else SelectAll,
                tooltip =
                    stringResource(
                        if (allVisibleSelected) R.string.deselect_all else R.string.select_all,
                    ),
                positioning = TooltipAnchorPosition.Below,
            )
        },
        scrollBehavior = scrollBehavior,
        colors = colors,
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun NetworkListTopBarPreview() {
    NetworkListTopBar(
        state = NetworkListViewModel.State(savedNetworks = mockWifiNetworks),
        searchState = rememberTextFieldState(),
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
        onAction = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun SearchNetworkListTopBarPreview() {
    NetworkListTopBar(
        state = NetworkListViewModel.State(showingSearch = true, savedNetworks = mockWifiNetworks),
        searchState = rememberTextFieldState(),
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
        onAction = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun SelectionNetworkListTopBarPreview() {
    NetworkListTopBar(
        state =
            NetworkListViewModel.State(
                savedNetworks = mockWifiNetworks,
                selection = mockWifiNetworks.take(2).map { it.selectionKey }.toSet(),
                selectionMode = true,
            ),
        searchState = rememberTextFieldState(),
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
        onAction = {},
    )
}
