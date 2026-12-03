package io.github.wifi_password_manager.ipc

import android.net.wifi.WifiConfiguration
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize data class WifiConfigurationParcel(val wifiConfiguration: WifiConfiguration) : Parcelable
