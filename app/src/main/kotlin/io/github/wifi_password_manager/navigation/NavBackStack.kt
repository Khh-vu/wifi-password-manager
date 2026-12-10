package io.github.wifi_password_manager.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.savedstate.serialization.SavedStateConfiguration
import io.github.wifi_password_manager.domain.model.WifiNetwork
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

val LocalNavBackStack = compositionLocalOf { NavBackStack<NavKey>() }
val LocalBackButtonVisibility = compositionLocalOf { true }

@Composable
fun rememberAppBackStack(): NavBackStack<NavKey> =
    rememberNavBackStack(
        configuration =
            SavedStateConfiguration {
                serializersModule = SerializersModule {
                    polymorphic(NavKey::class) {
                        subclass(Route.NetworkListScreen::class)
                        subclass(Route.NetworkDetailScreen::class)
                        subclass(Route.AddNetworkScreen::class)
                        subclass(Route.SettingScreen::class)
                        subclass(Route.LockTimeoutScreen::class)
                        subclass(Route.LicenseListScreen::class)
                        subclass(Route.LicenseDetailScreen::class)
                        subclass(Route.ExportWifiSetupScreen::class)
                        subclass(Route.PersistEphemeralNetworksSetupScreen::class)
                        subclass(Route.MemberInspectorScreen::class)
                    }
                }
            },
        Route.NetworkListScreen,
    )

fun NavBackStack<NavKey>.openNetworkDetail(network: WifiNetwork) {
    removeAll { it is Route.NetworkDetailScreen }
    add(Route.NetworkDetailScreen(network))
}

fun NavBackStack<NavKey>.openSettingDetail(route: Route.SettingDetail) {
    removeAll { it is Route.SettingDetail }
    add(route)
}

fun NavBackStack<NavKey>.openLicenseDetail(uniqueId: String) {
    removeAll { it is Route.LicenseDetailScreen }
    add(Route.LicenseDetailScreen(uniqueId))
}

fun NavBackStack<NavKey>.closeSetting() {
    removeAll { it is Route.SettingDetail }
    removeLastOrNull()
}
