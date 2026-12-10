package io.github.wifi_password_manager.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.HingePolicy
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.wifi_password_manager.ui.screen.integration.ExportWifiSetupScreen
import io.github.wifi_password_manager.ui.screen.integration.PersistEphemeralNetworksSetupScreen
import io.github.wifi_password_manager.ui.screen.license.detail.LicenseDetailScreen
import io.github.wifi_password_manager.ui.screen.license.list.LicenseListScreen
import io.github.wifi_password_manager.ui.screen.locktimeout.LockTimeoutScreen
import io.github.wifi_password_manager.ui.screen.memberinspector.MemberInspectorScreen
import io.github.wifi_password_manager.ui.screen.network.add.AddNetworkScreen
import io.github.wifi_password_manager.ui.screen.network.detail.NetworkDetailScreen
import io.github.wifi_password_manager.ui.screen.network.list.NetworkListScreen
import io.github.wifi_password_manager.ui.screen.setting.SettingScreen

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun NavigationRoot(modifier: Modifier = Modifier) {
    val backStack = LocalNavBackStack.current

    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val directive =
        remember(windowAdaptiveInfo) {
            calculatePaneScaffoldDirective(windowAdaptiveInfo, HingePolicy.AlwaysAvoid)
                .copy(horizontalPartitionSpacerSize = 0.dp)
        }

    val listDetailStrategy =
        rememberListDetailSceneStrategy<NavKey>(
            backNavigationBehavior = BackNavigationBehavior.PopLatest,
            directive = directive,
            paneExpansionState =
                rememberPaneExpansionState(
                    anchors =
                        listOf(
                            PaneExpansionAnchor.Proportion(0.3f),
                            PaneExpansionAnchor.Proportion(0.5f),
                            PaneExpansionAnchor.Proportion(0.7f),
                        ),
                ),
            paneExpansionDragHandle = { state ->
                val interactionSource = remember { MutableInteractionSource() }
                VerticalDragHandle(
                    modifier =
                        if (directive.excludedBounds.isNotEmpty()) {
                            Modifier
                        } else {
                            Modifier.paneExpansionDraggable(
                                state = state,
                                minTouchTargetSize = LocalMinimumInteractiveComponentSize.current,
                                interactionSource = interactionSource,
                            )
                        },
                    interactionSource = interactionSource,
                )
            },
        )
    val sceneStrategy =
        remember(listDetailStrategy) { DetailOnlyListDetailSceneStrategy(listDetailStrategy) }
    val settingDetailPane = DetailOnlyListDetailSceneStrategy.detailPane(Route.SettingScreen)

    CompositionLocalProvider(
        LocalBackButtonVisibility provides (directive.maxHorizontalPartitions == 1),
    ) {
        SharedTransitionLayout {
            NavDisplay(
                modifier = modifier,
                backStack = backStack,
                onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                sceneStrategies = listOf(sceneStrategy),
                sharedTransitionScope = this,
                entryDecorators =
                    listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                entryProvider =
                    entryProvider {
                        entry<Route.NetworkListScreen>(
                            metadata = ListDetailSceneStrategy.listPane(),
                        ) {
                            NetworkListScreen()
                        }
                        entry<Route.NetworkDetailScreen>(
                            metadata = DetailOnlyListDetailSceneStrategy.detailPane(),
                        ) {
                            NetworkDetailScreen(network = it.network)
                        }
                        entry<Route.AddNetworkScreen> { AddNetworkScreen() }

                        entry<Route.SettingScreen>(
                            metadata = ListDetailSceneStrategy.listPane(Route.SettingScreen),
                        ) {
                            SettingScreen()
                        }
                        entry<Route.LockTimeoutScreen>(metadata = settingDetailPane) {
                            LockTimeoutScreen()
                        }
                        entry<Route.LicenseListScreen>(metadata = settingDetailPane) {
                            LicenseListScreen()
                        }
                        entry<Route.LicenseDetailScreen>(
                            metadata =
                                DetailOnlyListDetailSceneStrategy.extraPane(Route.SettingScreen),
                        ) {
                            LicenseDetailScreen(uniqueId = it.uniqueId)
                        }
                        entry<Route.ExportWifiSetupScreen>(metadata = settingDetailPane) {
                            ExportWifiSetupScreen()
                        }
                        entry<Route.PersistEphemeralNetworksSetupScreen>(
                            metadata = settingDetailPane,
                        ) {
                            PersistEphemeralNetworksSetupScreen()
                        }
                        entry<Route.MemberInspectorScreen>(metadata = settingDetailPane) {
                            MemberInspectorScreen(it.target.forClass)
                        }
                    },
            )
        }
    }
}
