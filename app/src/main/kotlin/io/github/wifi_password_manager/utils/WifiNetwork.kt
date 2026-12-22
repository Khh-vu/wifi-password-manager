package io.github.wifi_password_manager.utils

import android.os.Build
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.domain.model.WifiNetwork.SecurityType

val WifiNetwork.selectionKey: Triple<String, String, Boolean>
    get() = Triple(ssid, password, isEap)

fun List<WifiNetwork>.groupBySsidAndPassword(): List<WifiNetwork> = groupBy {
    it.selectionKey
}
    .values
    .map { rows ->
        rows
            .first()
            .copy(
                securityType = rows.flatMap { it.securityType }.toSet(),
                existInSystem = rows.any { it.existInSystem },
                note = rows.firstNotNullOfOrNull { it.note },
                createdAt = rows.mapNotNull { it.createdAt }.minOrNull(),
                updatedAt = rows.mapNotNull { it.updatedAt }.maxOrNull(),
                lastConnectedAt = rows.mapNotNull { it.lastConnectedAt }.maxOrNull(),
            )
    }
    .sortedWith(
        compareBy(String.CASE_INSENSITIVE_ORDER, WifiNetwork::ssid).thenByDescending {
            it.existInSystem
        },
    )

fun List<WifiNetwork>.withoutEap(): List<WifiNetwork> = mapNotNull { network ->
    (network.securityType - SecurityType.EAP)
        .takeIf { it.isNotEmpty() }
        ?.let { network.copy(securityType = it) }
}

fun List<WifiNetwork>.mergeDuplicates(): List<WifiNetwork> = groupBy {
    it.ssid to it.password
}
    .values
    .map { rows ->
        rows
            .first()
            .copy(
                securityType = rows.flatMap { it.securityType }.toSet(),
                note =
                    rows
                        .mapNotNull { it.note?.trim() }
                        .filter { it.isNotBlank() }
                        .distinct()
                        .joinToString("\n")
                        .ifEmpty { null },
            )
    }

fun WifiNetwork.isSameNetwork(other: WifiNetwork): Boolean =
    ssid == other.ssid &&
        password == other.password &&
        securityType.any(other.securityType::contains)

fun Map<String, List<WifiNetwork>>.replacedBy(network: WifiNetwork): List<WifiNetwork> =
    get(network.ssid).orEmpty().filter { it.securityType.any(network.securityType::contains) }

data class AvailableActions(val forget: Boolean, val connect: Boolean, val share: Boolean) {
    val any: Boolean
        get() = forget || connect || share
}

fun WifiNetwork.availableActions(isCacheMode: Boolean) =
    AvailableActions(
        forget = !isCacheMode || !existInSystem,
        connect = !isCacheMode && (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R || !isWapiOnly),
        share = !isEap && !isWapiOnly,
    )
