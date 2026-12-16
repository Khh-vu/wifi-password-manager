package io.github.wifi_password_manager.domain.model

import android.net.wifi.WifiEnterpriseConfig

data class EnterpriseConfig(
    val eapMethod: Int? = null,
    val phase2Method: Int? = null,
    val identity: String? = null,
    val anonymousIdentity: String? = null,
    val domainSuffixMatch: String? = null,
) {
    companion object {
        fun fromWifiEnterpriseConfig(config: WifiEnterpriseConfig): EnterpriseConfig {
            return EnterpriseConfig(
                eapMethod = config.eapMethod,
                phase2Method =
                    config.phase2Method.takeIf { it != WifiEnterpriseConfig.Phase2.NONE },
                identity = config.identity?.ifEmpty { null },
                anonymousIdentity = config.anonymousIdentity?.ifEmpty { null },
                domainSuffixMatch = config.domainSuffixMatch?.ifEmpty { null },
            )
        }
    }

    enum class EapMethod(val value: Int, val label: String) {
        PEAP(0, "PEAP"),
        TLS(1, "TLS"),
        TTLS(2, "TTLS"),
        PWD(3, "PWD"),
        SIM(4, "SIM"),
        AKA(5, "AKA"),
        AKA_PRIME(6, "AKA'"),
        UNAUTH_TLS(7, "UNAUTH_TLS"),
        WAPI_CERT(8, "WAPI_CERT");

        companion object {
            fun fromValue(value: Int): EapMethod? = entries.find { it.value == value }
        }
    }

    enum class Phase2Method(val value: Int, val label: String) {
        PAP(1, "PAP"),
        MSCHAP(2, "MSCHAP"),
        MSCHAPV2(3, "MSCHAPV2"),
        GTC(4, "GTC"),
        SIM(5, "SIM"),
        AKA(6, "AKA"),
        AKA_PRIME(7, "AKA'");

        companion object {
            fun fromValue(value: Int): Phase2Method? = entries.find { it.value == value }
        }
    }
}
