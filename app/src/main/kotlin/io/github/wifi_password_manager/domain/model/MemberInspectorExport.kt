package io.github.wifi_password_manager.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class MemberInspectorExport(
    val deviceInfo: DeviceInfo = DeviceInfo(),
    val methods: List<String>,
    val instanceFields: List<String>,
    val staticFields: List<String>,
)
