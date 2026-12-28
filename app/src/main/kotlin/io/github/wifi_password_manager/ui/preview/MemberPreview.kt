package io.github.wifi_password_manager.ui.preview

import io.github.wifi_password_manager.domain.model.Member

private const val WIFI_CONFIGURATION = "android.net.wifi.WifiConfiguration"

val mockMembers
    get() =
        listOf(
            Member(
                name = "setSecurityParams",
                signature = "public void $WIFI_CONFIGURATION.setSecurityParams(int)",
            ),
            Member(
                name = "isSecurityType",
                signature = "public boolean $WIFI_CONFIGURATION.isSecurityType(int)",
            ),
            Member(
                name = "isEnterprise",
                signature = "public boolean $WIFI_CONFIGURATION.isEnterprise()",
            ),
            Member(
                name = "getPrintableSsid",
                signature = "public java.lang.String $WIFI_CONFIGURATION.getPrintableSsid()",
            ),
            Member(name = "networkId", signature = "public int $WIFI_CONFIGURATION.networkId"),
            Member(name = "SSID", signature = "public java.lang.String $WIFI_CONFIGURATION.SSID"),
            Member(
                name = "preSharedKey",
                signature = "public java.lang.String $WIFI_CONFIGURATION.preSharedKey",
            ),
            Member(
                name = "allowedKeyManagement",
                signature = "public java.util.BitSet $WIFI_CONFIGURATION.allowedKeyManagement",
            ),
            Member(
                name = "SECURITY_TYPE_WEP",
                signature = "public static final int $WIFI_CONFIGURATION.SECURITY_TYPE_WEP",
                value = "1",
            ),
            Member(
                name = "SECURITY_TYPE_PSK",
                signature = "public static final int $WIFI_CONFIGURATION.SECURITY_TYPE_PSK",
                value = "2",
            ),
            Member(
                name = "SECURITY_TYPE_SAE",
                signature = "public static final int $WIFI_CONFIGURATION.SECURITY_TYPE_SAE",
                value = "4",
            ),
            Member(
                name = "SECURITY_TYPE_OWE",
                signature = "public static final int $WIFI_CONFIGURATION.SECURITY_TYPE_OWE",
                value = "6",
            ),
        )
