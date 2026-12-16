package io.github.wifi_password_manager.ui.screen.network.detail.components

import android.content.ClipData
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.ui.UiConfig
import kotlinx.coroutines.launch

@Composable
fun CopyableItem(label: String, value: String?) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    val trailingContent =
        @Composable {
            Text(
                text = value ?: stringResource(R.string.unknown),
                fontFamily = FontFamily.Monospace.takeIf { value != null },
            )
        }

    if (value == null) {
        ListItem(
            trailingContent = trailingContent,
            shapes = UiConfig.listItemShapes(),
            colors = UiConfig.listItemColors(),
        ) {
            Text(text = label)
        }
    } else {
        ListItem(
            onClick = {},
            onLongClick = {
                scope.launch {
                    clipboard.setClipEntry(ClipData.newPlainText(label, value).toClipEntry())
                }
            },
            trailingContent = trailingContent,
            shapes = UiConfig.listItemShapes(),
            colors = UiConfig.listItemColors(),
        ) {
            Text(text = label)
        }
    }
}
