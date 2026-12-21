package io.github.wifi_password_manager.data.datasource.wifi

import android.annotation.SuppressLint
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiConfigurationHidden
import android.os.Build
import dev.rikka.tools.refine.Refine
import io.github.wifi_password_manager.domain.model.EnterpriseConfig
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.domain.model.WifiNetwork.SecurityType

val WifiConfigurationHidden.simpleKey: String
    get() {
        return when {
            isEnterprise -> enterpriseConfig?.password.orEmpty()
            !preSharedKey.isNullOrBlank() -> preSharedKey.removeSurrounding("\"")
            !wepKeys.all { it.isNullOrBlank() } ->
                wepKeys.filterNotNull().joinToString("\n") { it.removeSurrounding("\"") }

            else -> ""
        }
    }

val WifiConfigurationHidden.securityType: SecurityType
    get() {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            when {
                isEnterprise -> SecurityType.EAP
                isSecurityType(WifiConfiguration.SECURITY_TYPE_SAE) -> SecurityType.WPA3
                isSecurityType(WifiConfiguration.SECURITY_TYPE_OWE) -> SecurityType.OWE
                isSecurityType(WifiConfiguration.SECURITY_TYPE_PSK) -> SecurityType.WPA2
                isSecurityType(WifiConfiguration.SECURITY_TYPE_WEP) -> SecurityType.WEP
                isSecurityType(WifiConfiguration.SECURITY_TYPE_WAPI_PSK) -> SecurityType.WAPI_PSK
                else -> SecurityType.OPEN
            }
        } else {
            when {
                isEnterprise -> SecurityType.EAP
                allowedKeyManagement.get(WifiConfiguration.KeyMgmt.SAE) -> SecurityType.WPA3
                allowedKeyManagement.get(WifiConfiguration.KeyMgmt.OWE) -> SecurityType.OWE
                allowedKeyManagement.get(WifiConfiguration.KeyMgmt.WPA_PSK) ||
                    allowedKeyManagement.get(WifiConfiguration.KeyMgmt.WPA2_PSK) ->
                    SecurityType.WPA2
                allowedKeyManagement.get(WifiConfiguration.KeyMgmt.NONE) &&
                    wepKeys.any { it != null } -> SecurityType.WEP
                allowedKeyManagement.get(WifiConfiguration.KeyMgmt.WAPI_PSK) ->
                    SecurityType.WAPI_PSK
                else -> SecurityType.OPEN
            }
        }
    }

fun List<WifiConfiguration>.findSaved(config: WifiConfiguration): WifiConfiguration? {
    val target = Refine.unsafeCast<WifiConfigurationHidden>(config)
    return find {
        val saved = Refine.unsafeCast<WifiConfigurationHidden>(it)
        saved.networkId != -1 &&
            saved.SSID == target.SSID &&
            saved.securityType == target.securityType
    }
}

fun WifiNetwork.Companion.fromWifiConfiguration(config: WifiConfiguration): WifiNetwork {
    val network = Refine.unsafeCast<WifiConfigurationHidden>(config)
    return WifiNetwork(
        networkId = network.networkId,
        ssid = network.printableSsid,
        securityType = setOf(network.securityType),
        password = network.simpleKey,
        hidden = network.hiddenSSID,
        autojoin = Build.VERSION.SDK_INT < Build.VERSION_CODES.R || network.allowAutojoin,
        private = !network.shared,
        meteredOverride = network.meteredOverride,
        macRandomizationSetting = network.macRandomizationSetting,
        randomizedMacAddress =
            network.randomizedMacAddress.toString().takeIf { it != "02:00:00:00:00:00" },
        enterprise =
            if (!network.isEnterprise || network.enterpriseConfig == null) null
            else EnterpriseConfig.fromWifiEnterpriseConfig(network.enterpriseConfig),
    )
}

@SuppressLint("InlinedApi")
fun WifiNetwork.toWifiConfigurations(): List<WifiConfiguration> {
    return securityType.mapNotNull { type ->
        val config =
            WifiConfigurationHidden().apply {
                networkId = if (existInSystem) this@toWifiConfigurations.networkId else -1
                SSID = "\"$ssid\""
                when (type) {
                    SecurityType.EAP -> return@mapNotNull null

                    SecurityType.OPEN -> {
                        setSecurityParams(WifiConfiguration.SECURITY_TYPE_OPEN)
                    }

                    SecurityType.OWE -> {
                        setSecurityParams(WifiConfiguration.SECURITY_TYPE_OWE)
                    }

                    SecurityType.WPA2 -> {
                        setSecurityParams(WifiConfiguration.SECURITY_TYPE_PSK)
                        preSharedKey = "\"$password\""
                    }

                    SecurityType.WPA3 -> {
                        setSecurityParams(WifiConfiguration.SECURITY_TYPE_SAE)
                        preSharedKey = "\"$password\""
                    }

                    SecurityType.WEP -> {
                        setSecurityParams(WifiConfiguration.SECURITY_TYPE_WEP)
                        // WEP-40, WEP-104, and WEP-256
                        if (
                            (password.length == 10 ||
                                password.length == 26 ||
                                password.length == 58) && password matches "[0-9A-Fa-f]*".toRegex()
                        ) {
                            wepKeys[0] = password
                        } else {
                            wepKeys[0] = "\"$password\""
                        }
                        wepTxKeyIndex = 0
                    }

                    SecurityType.WAPI_PSK -> {
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return@mapNotNull null
                        setSecurityParams(WifiConfiguration.SECURITY_TYPE_WAPI_PSK)
                        preSharedKey = "\"$password\""
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    allowAutojoin = autojoin
                }
                hiddenSSID = hidden
                shared = !private
                meteredOverride = this@toWifiConfigurations.meteredOverride
                macRandomizationSetting =
                    this@toWifiConfigurations.macRandomizationSetting.let {
                        if (
                            Build.VERSION.SDK_INT < Build.VERSION_CODES.S &&
                                (it == WifiNetwork.Randomization.NON_PERSISTENT.value ||
                                    it == WifiNetwork.Randomization.AUTO.value)
                        ) {
                            WifiNetwork.Randomization.PERSISTENT.value
                        } else {
                            it
                        }
                    }
            }
        Refine.unsafeCast(config)
    }
}
