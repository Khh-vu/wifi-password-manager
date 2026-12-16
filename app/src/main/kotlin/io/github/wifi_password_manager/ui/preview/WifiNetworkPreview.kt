package io.github.wifi_password_manager.ui.preview

import io.github.wifi_password_manager.domain.model.EnterpriseConfig
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.domain.model.WifiNetwork.SecurityType

val mockWifiNetworks
    get() =
        listOf(
            WifiNetwork(
                networkId = 0,
                ssid = "TP-Link_A3F2_5G",
                securityType = setOf(SecurityType.WPA2, SecurityType.WPA3),
                password = "Kx7mPq2vL9wR",
                note = "Router in the living room",
            ),
            WifiNetwork(
                networkId = 1,
                ssid = "TP-Link_A3F2",
                securityType = setOf(SecurityType.WPA2),
                password = "Kx7mPq2vL9wR",
            ),
            WifiNetwork(
                networkId = 2,
                ssid = "Office-Corp",
                securityType = setOf(SecurityType.EAP),
                password = "",
                enterprise =
                    EnterpriseConfig(
                        eapMethod = EnterpriseConfig.EapMethod.PEAP.value,
                        phase2Method = EnterpriseConfig.Phase2Method.MSCHAPV2.value,
                        identity = "jdoe@example.com",
                        anonymousIdentity = "anonymous@example.com",
                        domainSuffixMatch = "example.com",
                    ),
            ),
            WifiNetwork(
                networkId = 3,
                ssid = "Office-Guest",
                securityType = setOf(SecurityType.WPA2),
                password = "OfficeGuestDec",
                note = "Rotate every month",
            ),
            WifiNetwork(
                networkId = 4,
                ssid = "Starbucks WiFi",
                securityType = setOf(SecurityType.OPEN),
                password = "",
                autojoin = false,
            ),
            WifiNetwork(
                networkId = 5,
                ssid = "Airport Free WiFi",
                securityType = setOf(SecurityType.OWE),
                password = "",
                autojoin = false,
            ),
            WifiNetwork(
                networkId = 6,
                ssid = "NETGEAR",
                securityType = setOf(SecurityType.WPA2),
                password = "quietmoon482",
                note = "Parents' house",
            ),
            WifiNetwork(
                networkId = 7,
                ssid = "Hotspot",
                securityType = setOf(SecurityType.WPA3),
                password = "a8kxm2pqwz",
                private = true,
                meteredOverride = WifiNetwork.MeteredOverride.METERED.value,
            ),
            WifiNetwork(
                networkId = 8,
                ssid = "Public Library",
                securityType = setOf(SecurityType.OPEN),
                password = "",
                existInSystem = false,
            ),
            WifiNetwork(
                networkId = 9,
                ssid = "linksys",
                securityType = setOf(SecurityType.WEP),
                password = "A1B2C3D4E5",
                autojoin = false,
                existInSystem = false,
            ),
            WifiNetwork(
                networkId = 10,
                ssid = "Gym_Members",
                securityType = setOf(SecurityType.WPA2),
                password = "LiftHeavy2026",
                hidden = true,
            ),
            WifiNetwork(
                networkId = 11,
                ssid = "Café Lumière",
                securityType = setOf(SecurityType.WPA2),
                password = "croissant",
            ),
            WifiNetwork(
                networkId = 12,
                ssid = "Hotel_Room_413",
                securityType = setOf(SecurityType.WPA2),
                password = "hotelguest413",
                note = "Valid until checkout",
                existInSystem = false,
            ),
            WifiNetwork(
                networkId = 13,
                ssid = "eduroam",
                securityType = setOf(SecurityType.EAP),
                password = "",
                enterprise =
                    EnterpriseConfig(
                        eapMethod = EnterpriseConfig.EapMethod.TTLS.value,
                        phase2Method = EnterpriseConfig.Phase2Method.PAP.value,
                        identity = "student@uni.example.edu",
                        anonymousIdentity = "anonymous@university.edu",
                        domainSuffixMatch = "uni.example.edu",
                    ),
            ),
            WifiNetwork(
                networkId = 14,
                ssid = "SmartHome_IoT",
                securityType = setOf(SecurityType.WPA2),
                password = "Iot9vRt2Lm4x",
                hidden = true,
                private = true,
                autojoin = false,
            ),
            WifiNetwork(
                networkId = 15,
                ssid = "Home Guest",
                securityType = setOf(SecurityType.WPA3),
                password = "Tq8fZ3nWk2",
            ),
            WifiNetwork(
                networkId = 16,
                ssid = "Train_WiFi",
                securityType = setOf(SecurityType.OPEN),
                password = "",
                existInSystem = false,
            ),
            WifiNetwork(
                networkId = 17,
                ssid = "ASUS_2G",
                securityType = setOf(SecurityType.WPA2),
                password = "cookies4ever",
            ),
            WifiNetwork(
                networkId = 18,
                ssid = "Airbnb-Oceanview",
                securityType = setOf(SecurityType.WPA2, SecurityType.WPA3),
                password = "SaltyBreeze77",
                existInSystem = false,
            ),
            WifiNetwork(
                networkId = 19,
                ssid = "dlink-6F21",
                securityType = setOf(SecurityType.WEP),
                password = "0123456789",
                hidden = true,
            ),
        )
