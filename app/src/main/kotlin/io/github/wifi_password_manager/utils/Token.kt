package io.github.wifi_password_manager.utils

import android.util.Base64
import java.security.SecureRandom

object Token {
    fun generateToken(byteSize: Int = 32): String {
        val bytes = ByteArray(byteSize).also(SecureRandom()::nextBytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }
}
