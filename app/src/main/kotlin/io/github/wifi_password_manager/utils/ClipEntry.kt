package io.github.wifi_password_manager.utils

import android.content.ClipData
import android.content.ClipDescription
import android.os.Build
import android.os.PersistableBundle
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.toClipEntry

fun plainTextClipEntry(label: String, text: String, isSensitive: Boolean): ClipEntry {
    val clipData = ClipData.newPlainText(label, text)
    if (isSensitive) {
        clipData.description.extras =
            PersistableBundle().apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                } else {
                    putBoolean("android.content.extra.IS_SENSITIVE", true)
                }
            }
    }
    return clipData.toClipEntry()
}
