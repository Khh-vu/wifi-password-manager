package io.github.wifi_password_manager.receivers

import io.github.wifi_password_manager.domain.model.Settings
import java.security.MessageDigest

const val EXTRA_AUTH = "auth"

fun Settings.checkReceiverAccess(token: String?) {
    check(allowInsecureReceiver) { "Insecure receiver is disabled in settings" }
    if (!requireReceiverToken) return
    check(
        receiverToken.isNotEmpty() &&
            MessageDigest.isEqual(token.orEmpty().toByteArray(), receiverToken.toByteArray()),
    ) {
        "Invalid token"
    }
}
