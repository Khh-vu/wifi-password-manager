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
