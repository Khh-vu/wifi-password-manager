package io.github.wifi_password_manager.navigation

import androidx.navigation3.runtime.NavKey
import io.github.wifi_password_manager.domain.model.InspectorTarget
import io.github.wifi_password_manager.domain.model.WifiNetwork
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
    @Serializable data object NetworkListScreen : Route, NavKey

    @Serializable data class NetworkDetailScreen(val network: WifiNetwork) : Route, NavKey

    @Serializable data object AddNetworkScreen : Route, NavKey

    @Serializable data object SettingScreen : Route, NavKey

    @Serializable sealed interface SettingDetail : Route

    @Serializable data object LockTimeoutScreen : SettingDetail, NavKey

    @Serializable data object LicenseListScreen : SettingDetail, NavKey

    @Serializable data class LicenseDetailScreen(val uniqueId: String) : SettingDetail, NavKey

    @Serializable data object ExportWifiSetupScreen : SettingDetail, NavKey

    @Serializable data object PersistEphemeralNetworksSetupScreen : SettingDetail, NavKey

    @Serializable
    data class MemberInspectorScreen(val target: InspectorTarget) : SettingDetail, NavKey
}
