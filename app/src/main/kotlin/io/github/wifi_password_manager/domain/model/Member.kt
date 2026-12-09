package io.github.wifi_password_manager.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class Member(val name: String, val signature: String) {
    companion object {
        val MOCK
            get() =
                List(20) {
                    Member(name = "member$it", signature = "signature$it")
                }
    }
}
