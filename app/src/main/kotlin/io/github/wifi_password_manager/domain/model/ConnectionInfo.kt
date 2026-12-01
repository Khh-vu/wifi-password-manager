package io.github.wifi_password_manager.domain.model

import android.net.wifi.WifiInfo
import androidx.compose.runtime.Immutable

@Immutable
data class ConnectionInfo(
    val networkId: Int,
    val rssi: Int?,
    val frequencyMhz: Int?,
    val bssid: String?,
) {
    companion object {
        fun fromWifiInfo(wifiInfo: WifiInfo): ConnectionInfo {
            return ConnectionInfo(
                networkId = wifiInfo.networkId,
                rssi = wifiInfo.rssi.takeIf { it != -127 },
                frequencyMhz = wifiInfo.frequency.takeIf { it != -1 },
                bssid = wifiInfo.bssid.takeIf { it != "02:00:00:00:00:00" },
            )
        }
    }
}
