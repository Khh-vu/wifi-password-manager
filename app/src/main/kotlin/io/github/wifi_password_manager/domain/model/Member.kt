package io.github.wifi_password_manager.domain.model

import androidx.compose.runtime.Immutable

@Immutable data class Member(val name: String, val signature: String, val value: String? = null)
