package io.github.wifi_password_manager.ipc

import android.net.wifi.WifiInfo
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize data class WifiInfoParcel(val wifiInfo: WifiInfo) : Parcelable
