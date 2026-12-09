package io.github.wifi_password_manager.domain.model

import kotlin.reflect.KClass

enum class InspectorTarget(val forClass: KClass<*>) {
    IWifiManager(android.net.wifi.IWifiManager::class),
    WifiConfiguration(android.net.wifi.WifiConfiguration::class),
    WifiInfo(android.net.wifi.WifiInfo::class),
}
